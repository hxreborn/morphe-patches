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
package app.hxreborn.extension.protonmail.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.view.View;
import hx.testing.ViewTexts;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.MenuViews;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonmail.accountswipe.AccountSwipeRows;
import app.hxreborn.extension.protonmail.accountswipe.AvatarSwitchStyleDialog;

@RunWith(RobolectricTestRunner.class)
@SuppressWarnings("deprecation")
@Config(manifest = Config.NONE, sdk = 30, shadows = { PatchedBuild.Applied.class, PatchedBuild.MailBinding.class,
        AccountsPageTest.SwipePatchedMail.class })
public final class AccountsPageTest {

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void accountRowsShowOnlyOnTheAccountsPage() {
        final Activity activity = MenuViews.activity();
        assertFalse(ViewTexts.texts(activity).contains(AvatarSwitchStyleDialog.TITLE));

        clickRow(activity, AccountsPage.TITLE);

        assertTrue(ViewTexts.texts(activity).contains(AvatarSwitchStyleDialog.TITLE));
    }

    @Test
    public void accountsPageOpensAgainAfterItCloses() {
        final Activity activity = MenuViews.activity();
        clickRow(activity, AccountsPage.TITLE);
        activity.onBackPressed();
        ShadowLooper.idleMainLooper();
        assertFalse(ViewTexts.texts(activity).contains(AvatarSwitchStyleDialog.TITLE));

        clickRow(activity, AccountsPage.TITLE);

        assertTrue(ViewTexts.texts(activity).contains(AvatarSwitchStyleDialog.TITLE));
    }

    private static void clickRow(Activity activity, String title) {
        final ArrayList<View> found = new ArrayList<>();
        activity.findViewById(android.R.id.content).findViewsWithText(found, title, View.FIND_VIEWS_WITH_TEXT);
        View row = found.get(0);
        while (!row.hasOnClickListeners()) {
            row = (View) row.getParent();
        }
        row.performClick();
    }

    @Implements(MailSettings.class)
    @SuppressWarnings("unused")
    public static final class SwipePatchedMail {

        @Implementation
        public static boolean swipeToSwitchAccounts() {
            return true;
        }

        @Implementation
        public static String swipeToSwitchAccountsName() {
            return "Swipe to switch accounts";
        }

        @Implementation
        public static void addSwipeToSwitchAccountsRows(SettingsScreen screen, List<View> rows, Runnable refresh) {
            AccountSwipeRows.add(screen, rows, refresh);
        }

    }

}
