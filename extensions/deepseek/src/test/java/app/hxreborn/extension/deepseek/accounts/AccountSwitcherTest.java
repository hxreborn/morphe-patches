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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class AccountSwitcherTest {

    private static final String FIRST = session("first", "token-1");

    private static final String SECOND = session("second", "token-2");

    private static final String UNREADABLE = "{\"uid\":\"second\",\"access\":\"token-2\"}";

    private static final String WALLPAPER = "hx_chat_wallpaper.jpg";

    private static final String AVATAR = "hx_deepseek/assistant_avatar_1.png";

    private static final String PROMPT_HISTORY = "key_prompt_template_click_history_default:image";

    private final TestSessionCipher cipher = new TestSessionCipher();

    private Context context;

    private SharedPreferences hostStore;

    @Before
    public void signInFirst() {
        this.context = RuntimeEnvironment.getApplication();
        this.hostStore = this.context.getSharedPreferences("host", Context.MODE_PRIVATE);
        PatchSettings.initialize(this.context);
        this.hostStore.edit().putString(AccountSwitcher.SESSION_KEY, FIRST).commit();
        switcher().openNextAccount();
    }

    @Test
    public void unusedSwitcherStoresNothing() {
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, "mine");

        Assert.assertFalse(saveHostSession(session("first", "token-1b")));
        switcher().openNextAccount();

        Assert.assertEquals("mine", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));
        Assert.assertEquals("", PatchSettings.text(PatchSettings.PERSONAL_SETTINGS_OWNER));
        Assert.assertTrue(switcher().others().isEmpty());
        Assert.assertEquals(this.context.getFilesDir(), PatchSettings.personalFiles(this.context));
    }

    @Test
    public void hostSignOutKeepsPersonalSettingsWithTheirAccount() {
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, "mine");

        saveHostSession(null);
        Assert.assertTrue(saveHostSession(SECOND));
        Assert.assertEquals("", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));

        saveHostSession(null);
        saveHostSession(FIRST);
        Assert.assertEquals("mine", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));
        Assert.assertTrue(switcher().others().isEmpty());
    }

    @Test
    public void addingAnAccountKeepsTheCurrentOneSaved() {
        addSecond();

        List<SavedAccount> others = switcher().others();
        Assert.assertEquals("second", switcher().current().id);
        Assert.assertEquals(1, others.size());
        Assert.assertEquals("first", others.get(0).id);
    }

    @Test
    public void newAccountStartsWithoutPersonalSettings() {
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, "mine");
        PatchSettings.setInteger(PatchSettings.CHAT_WALLPAPER_FIT, 2);
        this.hostStore.edit().putString(PROMPT_HISTORY, "4,2").commit();

        addSecond();

        Assert.assertEquals("", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));
        Assert.assertEquals(0, PatchSettings.integer(PatchSettings.CHAT_WALLPAPER_FIT, 0));
        Assert.assertNull(this.hostStore.getString(PROMPT_HISTORY, null));
    }

    @Test
    public void switchingBothWaysRestoresEachAccount() throws IOException {
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, "first instructions");
        PatchSettings.setEnabled(PatchSettings.AMOLED_THEME, false);
        this.hostStore.edit().putString(PROMPT_HISTORY, "4,2").commit();
        File firstFiles = PatchSettings.personalFiles(this.context);
        addSecond();
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, "second instructions");
        File secondFiles = PatchSettings.personalFiles(this.context);
        write(new File(secondFiles, "picture"));

        switchTo("first");

        Assert.assertEquals(FIRST, this.hostStore.getString(AccountSwitcher.SESSION_KEY, null));
        Assert.assertEquals("first instructions", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));
        Assert.assertEquals("4,2", this.hostStore.getString(PROMPT_HISTORY, null));
        Assert.assertEquals(firstFiles, PatchSettings.personalFiles(this.context));

        switchTo("second");

        Assert.assertEquals(SECOND, this.hostStore.getString(AccountSwitcher.SESSION_KEY, null));
        Assert.assertEquals("second instructions", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));
        Assert.assertEquals(secondFiles, PatchSettings.personalFiles(this.context));
        Assert.assertFalse(PatchSettings.isEnabled(PatchSettings.AMOLED_THEME));
    }

    @Test
    public void failedSaveChangesNothing() {
        this.cipher.fails = true;

        Assert.assertFalse(switcher().prepareSignIn());

        this.cipher.fails = false;
        switcher().openNextAccount();
        Assert.assertEquals(FIRST, this.hostStore.getString(AccountSwitcher.SESSION_KEY, null));
        Assert.assertTrue(switcher().others().isEmpty());
    }

    @Test
    public void unreadableTargetKeepsThePreviousAccount() {
        addSecond();
        Assert.assertTrue(switcher().prepareSwitch(switcher().others().get(0)));
        this.cipher.fails = true;

        switcher().openNextAccount();

        Assert.assertEquals(SECOND, this.hostStore.getString(AccountSwitcher.SESSION_KEY, null));
        this.cipher.fails = false;
        switcher().openNextAccount();
        Assert.assertEquals("second", switcher().current().id);
    }

    @Test
    public void expiredSessionLeavesTheOtherAccountSaved() {
        addSecond();
        switchTo("first");

        saveHostSession(null);

        List<SavedAccount> others = switcher().others();
        Assert.assertEquals(1, others.size());
        Assert.assertEquals("second", others.get(0).id);
    }

    @Test
    public void signingInToAnotherAccountRestartsOnlyWhenPersonalSettingsChange() {
        addSecond();
        saveHostSession(null);
        Assert.assertFalse(saveHostSession(session("third", "token-3")));

        PatchSettings.setText(PatchSettings.CUSTOM_GREETING, "hello");
        Assert.assertFalse(saveHostSession(null));
        Assert.assertEquals("", PatchSettings.text(PatchSettings.CUSTOM_GREETING));
        Assert.assertTrue(saveHostSession(SECOND));
    }

    @Test
    public void refreshedTokenIsSavedOnTheNextSwitch() {
        addSecond();
        String refreshed = session("second", "token-2b");
        saveHostSession(refreshed);

        switchTo("first");
        switchTo("second");

        Assert.assertEquals(refreshed, this.hostStore.getString(AccountSwitcher.SESSION_KEY, null));
    }

    @Test
    public void removingAnAccountKeepsTheCurrentSession() {
        addSecond();

        Assert.assertTrue(switcher().remove(switcher().others().get(0)));

        Assert.assertTrue(switcher().others().isEmpty());
        Assert.assertEquals(SECOND, this.hostStore.getString(AccountSwitcher.SESSION_KEY, null));
    }

    @Test
    public void unreadableSessionRefusesTheSwitch() {
        addSecond();
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, "second instructions");
        this.hostStore.edit().putString(AccountSwitcher.SESSION_KEY, UNREADABLE).commit();

        Assert.assertFalse(switcher().prepareSwitch(switcher().others().get(0)));
        Assert.assertFalse(switcher().prepareSignIn());
        switcher().openNextAccount();

        Assert.assertEquals(UNREADABLE, this.hostStore.getString(AccountSwitcher.SESSION_KEY, null));
        Assert.assertEquals(1, switcher().others().size());
    }

    @Test
    public void unreadableSessionKeepsThePersonalSettings() {
        addSecond();
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, "second instructions");

        Assert.assertFalse(saveHostSession(UNREADABLE));
        Assert.assertEquals("second instructions", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));
        switcher().openNextAccount();
        Assert.assertEquals("second instructions", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));

        Assert.assertFalse(saveHostSession(SECOND));
        Assert.assertEquals("second instructions", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));
    }

    @Test
    public void removingTheFirstAccountDeletesOnlyItsPersonalFiles() throws IOException {
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, "first instructions");
        savePictures();
        File hostFile = new File(this.context.getFilesDir(), "host");
        write(hostFile);
        addSecond();
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, "second instructions");
        savePictures();

        Assert.assertTrue(switcher().remove(switcher().others().get(0)));

        assertPictures(this.context.getFilesDir(), false);
        assertPictures(PatchSettings.personalFiles(this.context), true);
        Assert.assertTrue(hostFile.exists());
        Assert.assertEquals("second instructions", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));
        saveHostSession(FIRST);
        Assert.assertEquals("", PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS));
    }

    @Test
    public void removingALaterAccountDeletesItsFolder() throws IOException {
        savePictures();
        addSecond();
        savePictures();
        File secondFiles = PatchSettings.personalFiles(this.context);
        switchTo("first");

        Assert.assertTrue(switcher().remove(switcher().others().get(0)));

        Assert.assertFalse(secondFiles.exists());
        assertPictures(this.context.getFilesDir(), true);
    }

    @Test
    public void sessionEndedByTheServerKeepsThePictures() throws IOException {
        addSecond();
        savePictures();
        File secondFiles = PatchSettings.personalFiles(this.context);

        saveHostSession(null);

        assertPictures(secondFiles, true);
    }

    @Test
    public void resetKeepsTheOwnerOfThePersonalSettings() {
        addSecond();
        File files = PatchSettings.personalFiles(this.context);

        Assert.assertTrue(PatchSettings.resetToDefaults());

        Assert.assertEquals(files, PatchSettings.personalFiles(this.context));
        Assert.assertEquals("second", PatchSettings.text(PatchSettings.PERSONAL_SETTINGS_OWNER));
    }

    private void savePictures() throws IOException {
        write(new File(PatchSettings.personalFiles(this.context), WALLPAPER));
        write(new File(PatchSettings.personalFiles(this.context), AVATAR));
    }

    private static void write(File file) throws IOException {
        Assert.assertTrue(file.getParentFile().isDirectory() || file.getParentFile().mkdirs());
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(1);
        }
    }

    private static void assertPictures(File folder, boolean exist) {
        Assert.assertEquals(exist, new File(folder, WALLPAPER).exists());
        Assert.assertEquals(exist, new File(folder, AVATAR).exists());
    }

    private void addSecond() {
        Assert.assertTrue(switcher().prepareSignIn());
        switcher().openNextAccount();
        Assert.assertNull(switcher().current());
        saveHostSession(SECOND);
    }

    private void switchTo(String id) {
        for (SavedAccount account : switcher().others()) {
            if (account.id.equals(id)) {
                Assert.assertTrue(switcher().prepareSwitch(account));
                switcher().openNextAccount();
                return;
            }
        }
        Assert.fail("Account is not saved: " + id);
    }

    private boolean saveHostSession(String session) {
        this.hostStore.edit().putString(AccountSwitcher.SESSION_KEY, session).commit();
        return switcher().followSession(session);
    }

    private AccountSwitcher switcher() {
        return new AccountSwitcher(this.context, this.hostStore, this.cipher);
    }

    private static String session(String id, String token) {
        return "{\"id\":\"" + id + "\",\"token\":\"" + token + "\",\"email\":\"" + id + "@example.com\"}";
    }

}
