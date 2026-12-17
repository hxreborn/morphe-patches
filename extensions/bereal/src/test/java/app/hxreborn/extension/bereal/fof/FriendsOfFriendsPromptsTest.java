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
package app.hxreborn.extension.bereal.fof;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.hxreborn.extension.bereal.PatchSettings;
import app.morphe.extension.shared.Utils;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
@SuppressWarnings("ConstantValue")
public final class FriendsOfFriendsPromptsTest {

    @Before
    public void useApplicationContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @After
    public void restoreDefaults() {
        PatchSettings.REMOVE_FRIENDS_OF_FRIENDS_PROMPTS.resetToDefault();
    }

    @Test
    public void keepsTheFooterWhenNotRemoved() {
        assertTrue(FriendsOfFriendsPrompts.keepUnlessRemoved(true, false));
    }

    @Test
    public void dropsTheFooterWhenRemoved() {
        assertFalse(FriendsOfFriendsPrompts.keepUnlessRemoved(true, true));
    }

    @Test
    public void keepsAnAbsentFooterAbsent() {
        assertFalse(FriendsOfFriendsPrompts.keepUnlessRemoved(false, false));
    }

    @Test
    public void dropsTheShownFooterWhileTheSwitchIsOn() {
        // given
        PatchSettings.REMOVE_FRIENDS_OF_FRIENDS_PROMPTS.save(true);

        // when
        final boolean shown = FriendsOfFriendsPrompts.showFooter(true);

        // then
        assertFalse(shown);
    }

    @Test
    public void showsTheFooterWhileTheSwitchIsOff() {
        // given
        PatchSettings.REMOVE_FRIENDS_OF_FRIENDS_PROMPTS.save(false);

        // when
        final boolean shown = FriendsOfFriendsPrompts.showFooter(true);

        // then
        assertTrue(shown);
    }

}
