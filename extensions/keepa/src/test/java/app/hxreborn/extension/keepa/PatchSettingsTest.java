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
package app.hxreborn.extension.keepa;

import android.content.Context;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class PatchSettingsTest {

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults(this.context);
    }

    @Test
    public void everySwitchDefaultsToOn() {
        assertTrue(PatchSettings.isEnabled(this.context, PatchSettings.AMOLED_THEME));
        assertTrue(PatchSettings.isEnabled(this.context, PatchSettings.OFFER_COUNTS));
        assertTrue(PatchSettings.isEnabled(this.context, PatchSettings.PRICE_INCREASE));
    }

    @Test
    public void savedSwitchReadsBack() {
        // when
        PatchSettings.setEnabled(this.context, PatchSettings.OFFER_COUNTS, false);

        // then
        assertFalse(PatchSettings.isEnabled(this.context, PatchSettings.OFFER_COUNTS));
        assertTrue(PatchSettings.isEnabled(this.context, PatchSettings.PRICE_INCREASE));
    }

    @Test
    public void resetTurnsSavedSwitchesBackOn() {
        // given
        PatchSettings.setEnabled(this.context, PatchSettings.AMOLED_THEME, false);

        // when
        assertTrue(PatchSettings.resetToDefaults(this.context));

        // then
        assertTrue(PatchSettings.isEnabled(this.context, PatchSettings.AMOLED_THEME));
    }

}
