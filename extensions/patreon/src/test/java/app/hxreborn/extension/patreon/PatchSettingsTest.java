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
package app.hxreborn.extension.patreon;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.patreon.feed.HomeFeedFilter;
import app.hxreborn.extension.patreon.navigation.HomeTab;
import app.hxreborn.extension.patreon.navigation.NavigationButtons;

@RunWith(RobolectricTestRunner.class)
public final class PatchSettingsTest {

    private SharedPreferences preferences;

    @Before
    public void clearPreferences() {
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
        this.preferences.edit().clear().commit();
    }

    @Test
    public void resetToDefaultsClearsStoredSwitchValues() {
        // given
        PatchSettings.setEnabled(HomeFeedFilter.HIDE_RECOMMENDED_CREATORS, false);
        PatchSettings.setEnabled(HomeTab.HIDE_HOME_TAB, false);
        for (String tab : NavigationButtons.TABS) {
            NavigationButtons.setHiddenByUser(tab, true);
        }

        // when
        PatchSettings.resetToDefaults();

        // then
        assertEquals(0, this.preferences.getAll().size());
        assertTrue(HomeFeedFilter.isEnabled());
        assertTrue(HomeTab.isHidden());
        for (String tab : NavigationButtons.TABS) {
            assertFalse(tab, NavigationButtons.isHiddenByUser(tab));
        }
    }

}
