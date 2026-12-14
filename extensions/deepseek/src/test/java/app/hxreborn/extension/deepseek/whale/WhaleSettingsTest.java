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
package app.hxreborn.extension.deepseek.whale;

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
public final class WhaleSettingsTest {

    @After
    public void resetPreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @Test
    public void saveAndReadBackTheChosenSpeed() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(WhaleSpeed.save(WhaleSpeed.FAST));

        Assert.assertEquals(WhaleSpeed.FAST, WhaleSpeed.saved());
    }

    @Test
    public void readMediumWhenNoSpeedWasSaved() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals(WhaleSpeed.MEDIUM, WhaleSpeed.saved());
    }

    @Test
    public void keepTheLogoStillWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.spinHomeWhale());
    }

}
