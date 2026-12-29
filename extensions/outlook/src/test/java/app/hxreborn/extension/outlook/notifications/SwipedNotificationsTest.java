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
package app.hxreborn.extension.outlook.notifications;

import java.util.List;

import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.outlook.settings.PatchSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class SwipedNotificationsTest {

    private static final String SWITCH = "keep_notifications_dismissed";

    private static final int ACCOUNT = 32768;

    private static final int OTHER_ACCOUNT = 32769;

    private SharedPreferences preferences;

    @Before
    public void openPreferences() {
        this.preferences = PatchSettings.preferences(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearPreferences() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void onlyTheSwipedMailCountsAsSwiped() {
        // when
        SwipedNotifications.remember(ACCOUNT, "mail-a");

        // then
        assertTrue(SwipedNotifications.isSwiped(ACCOUNT, "mail-a"));
        assertFalse(SwipedNotifications.isSwiped(ACCOUNT, "mail-b"));
    }

    @Test
    public void theSameMessageIdInAnotherAccountIsNotSwiped() {
        // when
        SwipedNotifications.remember(ACCOUNT, "mail-a");

        // then
        assertFalse(SwipedNotifications.isSwiped(OTHER_ACCOUNT, "mail-a"));
    }

    @Test
    public void disabledSwitchNeitherRemembersNorHides() {
        // given
        SwipedNotifications.remember(ACCOUNT, "mail-a");
        this.preferences.edit().putBoolean(SWITCH, false).commit();

        // when
        SwipedNotifications.remember(ACCOUNT, "mail-b");

        // then
        assertFalse(SwipedNotifications.isSwiped(ACCOUNT, "mail-a"));
        assertEquals(List.of("32768:mail-a"), SwipedNotifications.rememberedIds());
    }

    @Test
    public void fullListForgetsTheOldestSwipe() {
        // given
        for (int index = 0; index < SwipedNotifications.MAX_REMEMBERED; index++) {
            SwipedNotifications.remember(ACCOUNT, "mail-" + index);
        }
        SwipedNotifications.remember(ACCOUNT, "mail-0");

        // when
        SwipedNotifications.remember(ACCOUNT, "newest");

        // then
        assertEquals(SwipedNotifications.MAX_REMEMBERED, SwipedNotifications.rememberedIds().size());
        assertTrue(SwipedNotifications.isSwiped(ACCOUNT, "mail-0"));
        assertFalse(SwipedNotifications.isSwiped(ACCOUNT, "mail-1"));
        assertTrue(SwipedNotifications.isSwiped(ACCOUNT, "newest"));
    }

}
