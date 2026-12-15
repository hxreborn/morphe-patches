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
package app.hxreborn.extension.deepseek.models;

import java.lang.reflect.Field;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = ModelPickerTest.AppliedShowExpertAndVisionModels.class)
public final class ModelPickerTest {

    @Before
    public void initializePreferences() throws ReflectiveOperationException {
        clearPause();
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        Assert.assertTrue(PatchSettings.showExpertAndVisionModels());
    }

    @After
    public void resetPreferences() throws ReflectiveOperationException {
        PatchSettings.resetToDefaults();
        clearPause();
    }

    private static void clearPause() throws ReflectiveOperationException {
        Field paused = PatchSettings.class.getDeclaredField("paused");
        paused.setAccessible(true);
        paused.setBoolean(null, false);
    }

    @Test
    public void expertBecomesSwitchableWhenTheSwitchIsOn() {
        Assert.assertTrue(ModelPicker.isSwitchable("expert", false));
    }

    @Test
    public void visionBecomesSwitchableWhenTheSwitchIsOn() {
        Assert.assertTrue(ModelPicker.isSwitchable("vision", false));
    }

    @Test
    public void otherModelsKeepTheirOwnValue() {
        Assert.assertFalse(ModelPicker.isSwitchable("default", false));
        Assert.assertFalse(ModelPicker.isSwitchable(null, false));
        Assert.assertTrue(ModelPicker.isSwitchable("default", true));
    }

    @Test
    public void switchableModelsStayListed() {
        Assert.assertTrue(ModelPicker.isSwitchable("expert", true));
    }

    @Test
    public void switchOffKeepsTheHostValue() {
        PatchSettings.setEnabled(PatchSettings.SHOW_EXPERT_AND_VISION_MODELS, false);

        Assert.assertFalse(ModelPicker.isSwitchable("expert", false));
        Assert.assertFalse(ModelPicker.isSwitchable("vision", false));
        Assert.assertTrue(ModelPicker.isSwitchable("expert", true));
    }

    @Test
    public void crashPauseKeepsTheHostValue() {
        PatchSettings.pause();

        Assert.assertFalse(ModelPicker.isSwitchable("expert", false));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedShowExpertAndVisionModels {

        @Implementation
        protected static boolean showExpertAndVisionModels() {
            return true;
        }

    }

}
