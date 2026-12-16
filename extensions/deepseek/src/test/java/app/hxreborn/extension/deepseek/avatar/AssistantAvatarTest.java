/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.deepseek.avatar;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class AssistantAvatarTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        AssistantAvatar.forgetModel();
    }

    @After
    public void resetPreferences() throws ReflectiveOperationException {
        Field paused = PatchSettings.class.getDeclaredField("paused");
        paused.setAccessible(true);
        paused.setBoolean(null, false);
        PatchSettings.resetToDefaults();
    }

    @Test
    public void startWithTheAvatarOff() {
        Assert.assertEquals(AvatarMode.OFF, AssistantAvatar.mode());
    }

    @Test
    public void passTheStockFlagThroughWhenOff() {
        Assert.assertTrue(AssistantAvatar.applyMode(AvatarMode.OFF, true));
        Assert.assertFalse(AssistantAvatar.applyMode(AvatarMode.OFF, false));
    }

    @Test
    public void clearTheStockFlagForTheWhaleAndForAPicture() {
        Assert.assertFalse(AssistantAvatar.applyMode(AvatarMode.WHALE, true));
        Assert.assertFalse(AssistantAvatar.applyMode(AvatarMode.CUSTOM, true));
    }

    @Test
    public void readTheSavedModeThroughTheHook() {
        AssistantAvatar.saveMode(AvatarMode.WHALE);

        Assert.assertFalse(AssistantAvatar.applyMode(true));
    }

    @Test
    public void fallBackToOffForAnUnknownSavedMode() {
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_MODE, "sparkles");

        Assert.assertEquals(AvatarMode.OFF, AssistantAvatar.mode());
        Assert.assertTrue(AssistantAvatar.applyMode(true));
    }

    @Test
    public void restoreTheOffModeAfterReset() {
        AssistantAvatar.saveMode(AvatarMode.CUSTOM);
        PatchSettings.resetToDefaults();

        Assert.assertEquals(AvatarMode.OFF, AssistantAvatar.mode());
    }

    @Test
    public void giveNoModelForAMissingFile() {
        Assert.assertNull(AssistantAvatar.model(new File(this.folder.getRoot(), "missing.png")));
        Assert.assertNull(AssistantAvatar.model(null));
    }

    @Test
    public void giveAFileUrlForAnExistingFile() throws IOException {
        File picture = this.folder.newFile("assistant_avatar_1.png");

        Assert.assertEquals("file://" + picture.getAbsolutePath(), AssistantAvatar.model(picture));
    }

    @Test
    public void giveNoImageModelUnlessTheModeIsCustom() {
        AssistantAvatar.saveMode(AvatarMode.WHALE);

        Assert.assertNull(AssistantAvatar.imageModel());
    }

    @Test
    public void giveNoImageModelWhenTheCustomPictureIsMissing() {
        AssistantAvatar.saveMode(AvatarMode.CUSTOM);

        Assert.assertNull(AssistantAvatar.imageModel());
    }

    @Test
    public void keepTheResolvedImageModelUntilForgotten() {
        Assert.assertNull(AssistantAvatar.imageModel());
        AssistantAvatar.saveMode(AvatarMode.CUSTOM);
        Assert.assertNull(AssistantAvatar.imageModel());
        AssistantAvatar.forgetModel();

        Assert.assertNull(AssistantAvatar.imageModel());
    }

    @Test
    public void changeTheSignatureWhenTheModeChanges() {
        String off = AssistantAvatar.signature();
        AssistantAvatar.saveMode(AvatarMode.WHALE);

        Assert.assertNotEquals(off, AssistantAvatar.signature());
    }

    @Test
    public void changeTheSignatureWhenThePictureChanges() {
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, "assistant_avatar_1.png");
        String first = AssistantAvatar.signature();
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, "assistant_avatar_2.png");

        Assert.assertNotEquals(first, AssistantAvatar.signature());
    }

    @Test
    public void keepTheStockFlagWhilePatchesArePaused() {
        AssistantAvatar.saveMode(AvatarMode.WHALE);
        PatchSettings.pause();

        Assert.assertTrue(AssistantAvatar.applyMode(true));
        Assert.assertNull(AssistantAvatar.imageModel());
    }

    @Test
    public void readEveryModeBackFromItsKey() {
        for (AvatarMode mode : AvatarMode.values()) {
            Assert.assertEquals(mode, AvatarMode.fromKey(mode.key()));
        }
    }

    @Test
    public void showAnAvatarOnlyOutsideTheOffMode() {
        Assert.assertFalse(AvatarMode.OFF.showsAvatar());
        Assert.assertTrue(AvatarMode.WHALE.showsAvatar());
        Assert.assertTrue(AvatarMode.CUSTOM.showsAvatar());
    }

}
