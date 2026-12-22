/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.aliexpress.checkout;

import java.util.List;

import android.content.Context;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.settings.FakeHostStyle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, shadows = FakeHostStyle.class)
@SuppressWarnings({ "deprecation", "resource" })
public class CheckoutCurrencyTest {

    private static final String RENDER_ORDER = "mtop.aliexpress.checkout.renderOrder";

    private static final String CART_RENDER = "mtop.aliexpress.trade.fusion.render";

    private static final String EUR_BODY = "{\"_lang\":\"en_ES\",\"_currency\":\"EUR\",\"wua\":\"abc\"}";

    private static final String USD_BODY = "{\"_lang\":\"en_ES\",\"_currency\":\"USD\",\"wua\":\"abc\"}";

    @Before
    public void initializePreferences() {
        Context application = RuntimeEnvironment.getApplication();
        application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
        PatchSettings.initialize(application);
    }

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    private static String rewrite(String apiName, String body) {
        PatchSettings.setCheckoutCurrency("USD");
        return CheckoutCurrency.rewriteRequestData(() -> apiName, body);
    }

    @Test
    public void rewriteCheckoutRequestCurrency() {
        Assert.assertEquals(USD_BODY, rewrite(RENDER_ORDER, EUR_BODY));
        Assert.assertEquals(USD_BODY, rewrite("mtop.aliexpress.checkout.createOrder", EUR_BODY));
        Assert.assertEquals(USD_BODY, rewrite("mtop.global.payment.ae.initAuthentication", EUR_BODY));
    }

    @Test
    public void keepCartAndOtherRequestsInTheAppCurrency() {
        Assert.assertEquals(EUR_BODY, rewrite(CART_RENDER, EUR_BODY));
        Assert.assertEquals(EUR_BODY, rewrite(null, EUR_BODY));
    }

    @Test
    public void leaveBodiesWithoutAWellFormedCurrencyUntouched() {
        String[] bodies = { "{}", "{\"_currency\":\"\"}", "{\"_currency\":\"eur\"}", "{\"_currency\":\"EURO\"}",
                "{\"_currency\":\"EU", "{\"_currency\":null}" };
        for (String body : bodies) {
            Assert.assertEquals(body, rewrite(RENDER_ORDER, body));
        }
        Assert.assertNull(rewrite(RENDER_ORDER, null));
    }

    @Test
    public void rewriteOnlyTheRequestCurrencyNotQuotedCopies() {
        String body = "{\"_currency\":\"EUR\",\"paymentComponentData\":\"{\\\"_currency\\\":\\\"EUR\\\"}\"}";

        String rewritten = rewrite(RENDER_ORDER, body);

        Assert.assertEquals(body.replaceFirst("\"_currency\":\"EUR\"", "\"_currency\":\"USD\""), rewritten);
    }

    @Test
    public void ignoreCopiesOfTheCurrencyQuotedInsideAnotherValue() {
        String body = "{\"paymentComponentData\":\"{\\\"_currency\\\":\\\"EUR\\\"}\"}";

        Assert.assertEquals(body, rewrite(RENDER_ORDER, body));
    }

    @Test
    public void keepTheAppCurrencyUntilOneIsPicked() {
        Assert.assertEquals(EUR_BODY, CheckoutCurrency.rewriteRequestData(() -> RENDER_ORDER, EUR_BODY));

        PatchSettings.setCheckoutCurrency("USD");
        Assert.assertEquals(USD_BODY, CheckoutCurrency.rewriteRequestData(() -> RENDER_ORDER, EUR_BODY));

        PatchSettings.setCheckoutCurrency(PatchSettings.APP_CURRENCY);
        Assert.assertEquals(EUR_BODY, CheckoutCurrency.rewriteRequestData(() -> RENDER_ORDER, EUR_BODY));
    }

    @Test
    public void sendEveryOfferedCurrency() {
        for (String currency : List.of("EUR", "GBP", "JPY", "PLN", "SEK", "USD")) {
            PatchSettings.setCheckoutCurrency(currency);

            Assert.assertEquals(USD_BODY.replace("USD", currency),
                    CheckoutCurrency.rewriteRequestData(() -> RENDER_ORDER, USD_BODY));
        }
    }

    @Test
    public void ignoreAStoredCurrencyThatIsNotOffered() {
        PatchSettings.setCheckoutCurrency("AUD");

        Assert.assertEquals(EUR_BODY, CheckoutCurrency.rewriteRequestData(() -> RENDER_ORDER, EUR_BODY));
    }

    @Test
    public void keepPayingInUsdAfterUpdatingFromTheUsdSwitch() {
        savePayInUsdSwitch(true);

        Assert.assertEquals("USD", PatchSettings.checkoutCurrency());
        Assert.assertEquals(USD_BODY, CheckoutCurrency.rewriteRequestData(() -> RENDER_ORDER, EUR_BODY));
    }

    @Test
    public void keepTheAppCurrencyAfterUpdatingWithTheUsdSwitchOff() {
        savePayInUsdSwitch(false);

        Assert.assertEquals(PatchSettings.APP_CURRENCY, PatchSettings.checkoutCurrency());
    }

    @Test
    public void replaceTheUsdSwitchWithALaterPick() {
        savePayInUsdSwitch(true);

        PatchSettings.setCheckoutCurrency("GBP");
        Assert.assertEquals("GBP", PatchSettings.checkoutCurrency());

        PatchSettings.setCheckoutCurrency(PatchSettings.APP_CURRENCY);
        Assert.assertEquals(PatchSettings.APP_CURRENCY, PatchSettings.checkoutCurrency());
    }

    @Test
    public void resetReturnsToTheAppCurrency() {
        savePayInUsdSwitch(true);
        PatchSettings.setCheckoutCurrency("GBP");

        PatchSettings.resetToDefaults();

        Assert.assertEquals(PatchSettings.APP_CURRENCY, PatchSettings.checkoutCurrency());
    }

    private static void savePayInUsdSwitch(boolean enabled) {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("Pay in USD at checkout", enabled)
            .commit();
    }

}
