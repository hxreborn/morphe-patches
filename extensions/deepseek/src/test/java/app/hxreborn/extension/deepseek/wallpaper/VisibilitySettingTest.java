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
package app.hxreborn.extension.deepseek.wallpaper;

import android.content.Context;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class VisibilitySettingTest {

    private final VisibilitySetting setting = new VisibilitySetting();

    @After
    public void resetPreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @Test
    public void startAtThirtyPercent() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals("30%", this.setting.label(this.setting.read(RuntimeEnvironment.getApplication())));
        Assert.assertEquals(this.setting.defaultValue(), this.setting.read(RuntimeEnvironment.getApplication()));
    }

    @Test
    public void labelTheRangeFromTenToOneHundredPercent() {
        Assert.assertEquals("10%", this.setting.label(0));
        Assert.assertEquals("100%", this.setting.label(this.setting.max()));
    }

    @Test
    public void declareEveryContextOverloadItsMenuCalls() throws NoSuchMethodException {
        Assert.assertEquals(VisibilitySetting.class,
                VisibilitySetting.class.getDeclaredMethod("label", Context.class, int.class).getDeclaringClass());
        Assert.assertEquals(VisibilitySetting.class,
                VisibilitySetting.class.getDeclaredMethod("title", Context.class).getDeclaringClass());
        Assert.assertEquals(VisibilitySetting.class,
                VisibilitySetting.class.getDeclaredMethod("description", Context.class).getDeclaringClass());
    }

    @Test
    public void saveTheLabelledVisibility() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        this.setting.write(RuntimeEnvironment.getApplication(), 60);

        Assert.assertEquals(70, ChatWallpaper.visibility());
        Assert.assertEquals(60, this.setting.read(RuntimeEnvironment.getApplication()));
    }

    @Test
    public void clampASavedVisibilityBelowTheMinimum() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setInteger(PatchSettings.CHAT_WALLPAPER_VISIBILITY, 2);

        Assert.assertEquals(ChatWallpaper.VISIBILITY_MIN, ChatWallpaper.visibility());
        Assert.assertEquals(0, this.setting.read(RuntimeEnvironment.getApplication()));
    }

    @Test
    public void clampASavedVisibilityAboveTheMaximum() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setInteger(PatchSettings.CHAT_WALLPAPER_VISIBILITY, 400);

        Assert.assertEquals(ChatWallpaper.VISIBILITY_MAX, ChatWallpaper.visibility());
    }

    @Test
    public void clampProgressOutsideTheSlider() {
        Assert.assertEquals(ChatWallpaper.VISIBILITY_MIN, VisibilitySetting.visibility(-5));
        Assert.assertEquals(ChatWallpaper.VISIBILITY_MAX, VisibilitySetting.visibility(500));
    }

}
