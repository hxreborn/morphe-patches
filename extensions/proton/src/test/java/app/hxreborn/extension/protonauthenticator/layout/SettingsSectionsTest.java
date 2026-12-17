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
package app.hxreborn.extension.protonauthenticator.layout;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class SettingsSectionsTest {

    private static final List<String> ROWS = Arrays.asList("Tell a friend", "Rate");

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void unpatchedBuildIgnoresAStoredHideSetting() {
        // given
        PatchSettings.setEnabled(SettingsSections.SPREAD_THE_WORD, true);

        // when
        final List<?> rows = SettingsSections.spreadTheWordRows(ROWS);

        // then
        assertSame(ROWS, rows);
        assertFalse(SettingsSections.isDiscoverProtonHidden());
        assertFalse(SettingsSections.isPassBannerHidden());
    }

    @Test
    @Config(shadows = Patched.class)
    public void patchedBuildShowsEverySectionUntilHidden() {
        // when
        final List<?> rows = SettingsSections.spreadTheWordRows(ROWS);

        // then
        assertSame(ROWS, rows);
        assertFalse(SettingsSections.isDiscoverProtonHidden());
        assertFalse(SettingsSections.isPassBannerHidden());
    }

    @Test
    @Config(shadows = Patched.class)
    public void hidingSpreadTheWordEmptiesItsRows() {
        // given
        PatchSettings.setEnabled(SettingsSections.SPREAD_THE_WORD, true);

        // when
        final List<?> rows = SettingsSections.spreadTheWordRows(ROWS);

        // then
        assertTrue(rows.isEmpty());
        assertFalse(SettingsSections.isDiscoverProtonHidden());
    }

    @Implements(SettingsSections.class)
    public static final class Patched {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

}
