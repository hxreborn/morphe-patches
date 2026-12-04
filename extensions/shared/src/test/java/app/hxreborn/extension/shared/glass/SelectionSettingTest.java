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
package app.hxreborn.extension.shared.glass;

import java.util.HashSet;
import java.util.Set;

import android.app.Activity;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class SelectionSettingTest {

    @Test
    public void unpatchedPreferencesReadAsEnabled() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        for (SelectionSetting selection : SelectionSetting.values()) {
            Assert.assertTrue(selection.isEnabled(activity));
        }
    }

    @Test
    public void unpatchedBuildAllowsSwipingWithHaptics() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        Assert.assertTrue(SelectionSetting.SWIPE.isActive(activity));
        Assert.assertTrue(SelectionSetting.HAPTICS.isActive(activity));
    }

    @Test
    public void lensIsUnsupportedBelowAndroid13() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        Assert.assertFalse(SelectionSetting.LENS.isSupported());
        Assert.assertFalse(SelectionSetting.LENS.isActive(activity));
    }

    @Test
    public void lensDescriptionNamesAndroid13BelowIt() {
        Assert.assertEquals("Requires Android 13 or later.", SelectionSetting.LENS.description());
    }

    @Test
    @Config(sdk = { 33, 34 })
    public void lensDescriptionExplainsTheLensFromAndroid13() {
        Assert.assertEquals("Grows the selection into a magnifying lens while you press or switch tabs.",
                SelectionSetting.LENS.description());
    }

    @Test
    @Config(sdk = { 33, 34 })
    public void lensIsActiveFromAndroid13() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        Assert.assertTrue(SelectionSetting.LENS.isActive(activity));
    }

    @Test
    public void keysAreDistinctFromEveryBarSetting() {
        Set<String> keys = new HashSet<>();
        for (FloatingBarSetting setting : FloatingBarSetting.values()) {
            keys.add(setting.key());
        }
        keys.add(LabelsSetting.key());
        final int others = keys.size();
        for (SelectionSetting selection : SelectionSetting.values()) {
            keys.add(selection.key());
        }
        Assert.assertEquals(others + SelectionSetting.values().length, keys.size());
    }

}
