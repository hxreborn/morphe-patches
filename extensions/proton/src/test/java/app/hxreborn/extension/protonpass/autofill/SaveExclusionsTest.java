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
package app.hxreborn.extension.protonpass.autofill;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = SaveExclusionsTest.Patched.class)
public final class SaveExclusionsTest {

    private static final String BANK = "com.example.bank";

    private static final String SHOP = "com.example.shop";

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = Unpatched.class)
    public void ignoresStoredAppsWhenUnpatched() {
        SaveExclusions.setPackages(Collections.singleton(BANK));

        assertFalse(SaveExclusions.isExcluded(false, BANK));
    }

    @Test
    public void excludesNoAppByDefault() {
        assertFalse(SaveExclusions.isExcluded(false, BANK));
    }

    @Test
    public void excludesOnlyTheChosenApps() {
        SaveExclusions.setPackages(Set.of(BANK, SHOP));

        assertTrue(SaveExclusions.isExcluded(false, BANK));
        assertTrue(SaveExclusions.isExcluded(false, SHOP));
        assertFalse(SaveExclusions.isExcluded(false, "com.example"));
    }

    @Test
    public void keepsAppsExcludedByTheHost() {
        assertTrue(SaveExclusions.isExcluded(true, BANK));
    }

    @Test
    public void asksAgainAfterRemovingTheApp() {
        SaveExclusions.setPackages(Collections.singleton(BANK));

        SaveExclusions.setPackages(Collections.emptySet());

        assertFalse(SaveExclusions.isExcluded(false, BANK));
        assertEquals(Collections.emptySet(), SaveExclusions.packages());
    }

    @Test
    public void countsTheChosenApps() {
        assertEquals("None", SaveExclusions.summary(0));
        assertEquals("1 app", SaveExclusions.summary(1));
        assertEquals("2 apps", SaveExclusions.summary(2));
    }

    @Implements(SaveExclusions.class)
    public static final class Patched {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

    @Implements(SaveExclusions.class)
    public static final class Unpatched {

        @Implementation
        public static boolean isPatched() {
            return false;
        }

    }

}
