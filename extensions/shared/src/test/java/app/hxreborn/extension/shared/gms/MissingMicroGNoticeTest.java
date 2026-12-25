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
package app.hxreborn.extension.shared.gms;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.accounts.AccountManager;
import android.accounts.AuthenticatorDescription;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Build;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class MissingMicroGNoticeTest {

    private final Activity activity = Robolectric.buildActivity(Activity.class).create().get();

    private final MissingMicroGNotice notice = new MissingMicroGNotice();

    private static void installAuthenticator(String accountType) {
        Shadows.shadowOf(AccountManager.get(RuntimeEnvironment.getApplication()))
            .addAuthenticator(new AuthenticatorDescription(accountType, "com.example.microg", 0, 0, 0, 0));
    }

    private static AlertDialog shownDialog() {
        return (AlertDialog) ShadowAlertDialog.getLatestDialog();
    }

    private static void press(int button) {
        shownDialog().getButton(button).performClick();
        ShadowLooper.idleMainLooper();
    }

    @Test
    public void opensTheDownloadPageWhenOnlyTheOtherIsInstalled() {
        installAuthenticator("<other-account-type>");

        this.notice.onActivityResumed(this.activity);
        press(DialogInterface.BUTTON_POSITIVE);

        Intent opened = Shadows.shadowOf(this.activity).getNextStartedActivity();
        assertEquals("<download-url>", opened.getDataString());
    }

    @Test
    public void staysAwayAfterNotNow() {
        installAuthenticator("<other-account-type>");
        this.notice.onActivityResumed(this.activity);
        AlertDialog first = shownDialog();
        press(DialogInterface.BUTTON_NEGATIVE);
        this.notice.onActivityPaused(this.activity);

        this.notice.onActivityResumed(this.activity);

        assertSame(first, shownDialog());
    }

    @Test
    public void movesTheDialogToTheNextScreen() {
        installAuthenticator("<other-account-type>");
        this.notice.onActivityResumed(this.activity);
        AlertDialog first = shownDialog();
        Activity next = Robolectric.buildActivity(Activity.class).create().get();

        this.notice.onActivityPaused(this.activity);
        this.notice.onActivityResumed(next);

        assertFalse(first.isShowing());
        assertSame(next, shownDialog().getOwnerActivity());
    }

    @Test
    public void staysAwayWhenTheNeededMicroGIsInstalled() {
        installAuthenticator("<account-type>");
        installAuthenticator("<other-account-type>");

        this.notice.onActivityResumed(this.activity);

        assertNull(ShadowAlertDialog.getLatestDialog());
    }

    @Test
    public void staysAwayWithoutAnyMicroG() {
        this.notice.onActivityResumed(this.activity);

        assertNull(ShadowAlertDialog.getLatestDialog());
    }

    @Test
    @Config(qualifiers = "notnight")
    public void colorsTheHeadlineDarkInTheLightTheme() {
        assertHeadlineColor(0xFF1D1B20, android.R.color.system_on_surface_light);
    }

    @Test
    @Config(qualifiers = "night")
    public void colorsTheHeadlineLightInTheDarkTheme() {
        assertHeadlineColor(0xFFE6E0E9, android.R.color.system_on_surface_dark);
    }

    private void assertHeadlineColor(int baseline, int wallpaperColorId) {
        installAuthenticator("<other-account-type>");

        this.notice.onActivityResumed(this.activity);

        int headlineId = Resources.getSystem().getIdentifier("alertTitle", "id", "android");
        TextView headline = shownDialog().findViewById(headlineId);
        int expected = (Build.VERSION.SDK_INT >= 34) ? this.activity.getColor(wallpaperColorId) : baseline;
        assertEquals(expected, headline.getCurrentTextColor());
        assertNull(shownDialog().getButton(DialogInterface.BUTTON_POSITIVE).getTransformationMethod());
    }

}
