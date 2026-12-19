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

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class CheckoutCurrency {

    private static final String CHECKOUT_CURRENCY = "USD";

    private static final String CURRENCY_FIELD = "\"_currency\":\"";

    private static final List<String> CHECKOUT_API_PREFIXES = List.of("mtop.aliexpress.checkout.",
            "mtop.global.payment.");

    private CheckoutCurrency() {
    }

    public static String rewriteRequestData(CheckoutRequest request, String data) {
        if (data == null || !isCheckoutApi(request.patch_getApiName())
                || !PatchSettings.isEnabled(AppliedPatches.PAY_IN_USD_AT_CHECKOUT)) {
            return data;
        }
        return withCheckoutCurrency(data);
    }

    private static String withCheckoutCurrency(String data) {
        int field = data.indexOf(CURRENCY_FIELD);
        if (field < 0) {
            return data;
        }
        int start = field + CURRENCY_FIELD.length();
        int end = start + CHECKOUT_CURRENCY.length();
        if (end >= data.length() || data.charAt(end) != '"' || !isCurrencyCode(data, start, end)) {
            return data;
        }
        return data.substring(0, start) + CHECKOUT_CURRENCY + data.substring(end);
    }

    private static boolean isCheckoutApi(String apiName) {
        if (apiName == null) {
            return false;
        }
        for (String prefix : CHECKOUT_API_PREFIXES) {
            if (apiName.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCurrencyCode(String data, int start, int end) {
        for (int index = start; index < end; index++) {
            char letter = data.charAt(index);
            if (letter < 'A' || letter > 'Z') {
                return false;
            }
        }
        return true;
    }

}
