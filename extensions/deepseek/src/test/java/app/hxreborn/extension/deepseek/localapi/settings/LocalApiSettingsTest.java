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
package app.hxreborn.extension.deepseek.localapi.settings;

import android.content.Context;

import org.junit.After;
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
public final class LocalApiSettingsTest {

    private static final int CHANGED_PORT = 9000;

    private final LocalApiSettings settings = new LocalApiSettings();

    @Before
    public void initializeSettings() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void startsSwitchedOff() {
        Assert.assertFalse(this.settings.isSwitchedOn());
    }

    @Test
    public void usesTheDefaultPortUntilOneIsSaved() {
        Assert.assertEquals(LocalApiSettings.DEFAULT_PORT, this.settings.port());
    }

    @Test
    public void createsAKeyWhenSwitchedOn() {
        Assert.assertTrue(this.settings.saveSwitch(true));

        Assert.assertFalse(this.settings.currentKey().isEmpty());
    }

    @Test
    public void keepsTheKeyWhenSwitchedOnAgain() {
        this.settings.saveSwitch(true);
        String key = this.settings.currentKey();

        this.settings.saveSwitch(false);
        this.settings.saveSwitch(true);

        Assert.assertEquals(key, this.settings.currentKey());
    }

    @Test
    public void keepsTheKeyAfterResettingToDefaults() {
        this.settings.saveSwitch(true);
        String key = this.settings.currentKey();

        PatchSettings.resetToDefaults();

        Assert.assertEquals(key, this.settings.currentKey());
    }

    @Test
    public void turnsOffAfterResettingToDefaults() {
        this.settings.saveSwitch(true);

        PatchSettings.resetToDefaults();

        Assert.assertFalse(this.settings.isSwitchedOn());
    }

    @Test
    public void returnsToTheDefaultPortAfterResettingToDefaults() {
        this.settings.savePort(CHANGED_PORT);

        PatchSettings.resetToDefaults();

        Assert.assertEquals(LocalApiSettings.DEFAULT_PORT, this.settings.port());
    }

}
