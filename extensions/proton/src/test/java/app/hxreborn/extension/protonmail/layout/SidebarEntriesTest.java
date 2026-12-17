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
package app.hxreborn.extension.protonmail.layout;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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
public final class SidebarEntriesTest {

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void ignoresAStoredHideSettingWhenUnpatched() {
        // given
        PatchSettings.setEnabled(SidebarEntries.SUBSCRIPTION, true);
        PatchSettings.setEnabled(SidebarEntries.REPORT_A_PROBLEM, true);

        // when
        assertFalse(SidebarEntries.isSubscriptionHidden());
        assertFalse(SidebarEntries.isReportAProblemHidden());
    }

    @Test
    @Config(shadows = Patched.class)
    public void showsEveryEntryUntilHidden() {
        assertFalse(SidebarEntries.isSubscriptionHidden());
        assertFalse(SidebarEntries.isReportAProblemHidden());
    }

    @Test
    @Config(shadows = Patched.class)
    public void hidesSubscriptionWithoutHidingReportAProblem() {
        // given
        PatchSettings.setEnabled(SidebarEntries.SUBSCRIPTION, true);

        // when
        assertTrue(SidebarEntries.isSubscriptionHidden());
        assertFalse(SidebarEntries.isReportAProblemHidden());
    }

    @Test
    @Config(shadows = Patched.class)
    public void hidesReportAProblemWithoutHidingSubscription() {
        // given
        PatchSettings.setEnabled(SidebarEntries.REPORT_A_PROBLEM, true);

        // when
        assertTrue(SidebarEntries.isReportAProblemHidden());
        assertFalse(SidebarEntries.isSubscriptionHidden());
    }

    @Implements(SidebarEntries.class)
    public static final class Patched {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

}
