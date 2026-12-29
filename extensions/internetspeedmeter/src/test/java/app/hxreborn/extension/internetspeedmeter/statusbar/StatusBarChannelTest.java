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
package app.hxreborn.extension.internetspeedmeter.statusbar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import android.app.NotificationChannel;
import android.app.NotificationManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class StatusBarChannelTest {

    private static final String CHANNEL_ID = "show_lockscreen_status_bar";

    private NotificationManager manager;

    @Before
    public void setUp() {
        manager = RuntimeEnvironment.getApplication().getSystemService(NotificationManager.class);
    }

    @Test
    public void createsChannelAboveSilentImportance() {
        StatusBarChannel.replaceSilentChannels(manager, silentChannel(CHANNEL_ID));

        assertEquals(NotificationManager.IMPORTANCE_DEFAULT,
                manager.getNotificationChannel(CHANNEL_ID).getImportance());
    }

    @Test
    public void createsChannelWithoutSoundOrVibration() {
        StatusBarChannel.replaceSilentChannels(manager, silentChannel(CHANNEL_ID));

        NotificationChannel channel = manager.getNotificationChannel(CHANNEL_ID);
        assertNull(channel.getSound());
        assertFalse(channel.shouldVibrate());
    }

    @Test
    public void deletesSilentChannels() {
        // given
        manager.createNotificationChannel(silentChannel("show_lockscreen_v2"));
        manager.createNotificationChannel(silentChannel("hide_lockscreen_v2"));

        // when
        StatusBarChannel.replaceSilentChannels(manager, silentChannel(CHANNEL_ID));

        // then
        assertNull(manager.getNotificationChannel("show_lockscreen_v2"));
        assertNull(manager.getNotificationChannel("hide_lockscreen_v2"));
    }

    private static NotificationChannel silentChannel(String id) {
        return new NotificationChannel(id, "Speed", NotificationManager.IMPORTANCE_LOW);
    }

}
