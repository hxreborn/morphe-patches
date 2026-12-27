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
package app.hxreborn.extension.deepseek.localapi.service;

import android.Manifest;
import android.app.Activity;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 33)
public final class NotificationAccessTest {

    private static final int PIE = 28;

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    @Test
    public void asksWhenNotificationsAreBlocked() {
        NotificationAccess.request(this.activity);

        Assert.assertArrayEquals(new String[] { Manifest.permission.POST_NOTIFICATIONS },
                Shadows.shadowOf(this.activity).getLastRequestedPermission().requestedPermissions);
    }

    @Test
    public void asksNothingWhenNotificationsAreAllowed() {
        Shadows.shadowOf(this.activity.getApplication()).grantPermissions(Manifest.permission.POST_NOTIFICATIONS);

        NotificationAccess.request(this.activity);

        Assert.assertNull(Shadows.shadowOf(this.activity).getLastRequestedPermission());
    }

    @Test
    @Config(sdk = PIE)
    public void asksNothingBeforeAndroid13() {
        NotificationAccess.request(this.activity);

        Assert.assertNull(Shadows.shadowOf(this.activity).getLastRequestedPermission());
    }

}
