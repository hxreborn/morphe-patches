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
package app.hxreborn.extension.protonvpn.pause;

import static org.junit.Assert.assertEquals;

import android.content.Context;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class PauseDefaultsTest {

    private Context context;

    private PauseDefaults defaults;

    @Before
    public void createDefaults() {
        this.context = PatchedBuild.useApplicationContext();
        this.defaults = new PauseDefaults(this.context);
    }

    @After
    public void clearPreferences() {
        this.context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void defaultsToFifteenMinutes() {
        assertEquals(PauseDurations.DEFAULT_MINUTES, this.defaults.defaultMinutes());
    }

    @Test
    public void keepsTheChosenDefaultAcrossInstances() {
        this.defaults.setDefaultMinutes(45);

        final int minutes = new PauseDefaults(this.context).defaultMinutes();

        assertEquals(45, minutes);
    }

    @Test
    public void ignoresAStoredDefaultOutsideTheAllowedRange() {
        this.defaults.setDefaultMinutes(PauseDurations.MAX_MINUTES + 1);

        final int minutes = this.defaults.defaultMinutes();

        assertEquals(PauseDurations.DEFAULT_MINUTES, minutes);
    }

    @Test
    public void remembersTheLastCustomMinutes() {
        assertEquals(0, this.defaults.customMinutes());

        this.defaults.setCustomMinutes(7);

        assertEquals(7, this.defaults.customMinutes());
    }

}
