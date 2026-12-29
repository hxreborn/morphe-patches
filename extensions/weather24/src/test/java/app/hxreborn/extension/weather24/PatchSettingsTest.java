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
package app.hxreborn.extension.weather24;

import android.content.Context;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class PatchSettingsTest {

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void clearSettings() {
        PatchSettings.resetToDefaults(this.context);
    }

    @Test
    public void everySwitchStartsOn() {
        Assert.assertTrue(PatchSettings.isEnabled(PatchSettings.HIDE_FORECAST_VIDEOS));
        Assert.assertTrue(PatchSettings.isEnabled(PatchSettings.HIDE_SKI_AREAS));
        Assert.assertTrue(PatchSettings.isEnabled(PatchSettings.REMEMBER_FORECAST_LIST));
    }

    @Test
    public void hostHooksReadTheSavedSwitch() {
        PatchSettings.setEnabled(this.context, PatchSettings.HIDE_SKI_AREAS, false);

        Assert.assertFalse(PatchSettings.isEnabled(PatchSettings.HIDE_SKI_AREAS));
        Assert.assertTrue(PatchSettings.isEnabled(PatchSettings.HIDE_FORECAST_VIDEOS));
    }

    @Test
    public void resetTurnsEverySwitchBackOn() {
        PatchSettings.setEnabled(this.context, PatchSettings.HIDE_SKI_AREAS, false);

        PatchSettings.resetToDefaults(this.context);

        Assert.assertTrue(PatchSettings.isEnabled(PatchSettings.HIDE_SKI_AREAS));
    }

}
