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
package app.hxreborn.extension.deepseek.accounts;

import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import hx.testing.ViewTexts;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.settings.RecordingMenuScreen;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class AccountsPageTest {

    private static final String SESSION = "{\"id\":\"first\",\"token\":\"token-1\",\"email\":\"first@example.com\"}";

    private RecordingMenuScreen menu;

    private SharedPreferences hostStore;

    @Before
    public void createMenu() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        PatchSettings.initialize(activity);
        this.menu = new RecordingMenuScreen(activity);
        this.hostStore = activity.getSharedPreferences("host", Context.MODE_PRIVATE);
    }

    private List<String> openPage() {
        new AccountsPage(this.menu, new AccountSwitcher(this.menu.activity(), this.hostStore, new TestSessionCipher()))
            .open();
        return ViewTexts.texts(this.menu.page);
    }

    @Test
    public void savedAccountsAndNewAccountHaveSectionHeaders() {
        this.hostStore.edit().putString(AccountSwitcher.SESSION_KEY, SESSION).commit();

        List<String> texts = openPage();

        Assert.assertEquals(texts.indexOf("first@example.com") - 1, texts.indexOf("Saved accounts"));
        Assert.assertEquals(texts.indexOf("Add another account") - 1, texts.indexOf("New account"));
    }

    @Test
    public void noSectionHeaderIsShownWithoutAccounts() {
        List<String> texts = openPage();

        Assert.assertFalse(texts.contains("Saved accounts"));
        Assert.assertFalse(texts.contains("New account"));
    }

}
