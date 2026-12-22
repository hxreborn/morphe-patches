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
package app.hxreborn.extension.keepa.settings;

import android.content.Context;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.keepa.PatchSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class SettingsBridgeTest {

    private static final int SWITCH_COUNT = 3;

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults(this.context);
    }

    @Test
    public void reportsSavedSwitchesAsJson() throws JSONException {
        // given
        PatchSettings.setEnabled(this.context, PatchSettings.OFFER_COUNTS, false);

        // when
        JSONObject switches = new JSONObject(SettingsBridge.switches(this.context));

        // then
        assertEquals(SWITCH_COUNT, switches.length());
        assertTrue(switches.getBoolean("amoled"));
        assertFalse(switches.getBoolean("offerCounts"));
        assertTrue(switches.getBoolean("priceIncrease"));
    }

}
