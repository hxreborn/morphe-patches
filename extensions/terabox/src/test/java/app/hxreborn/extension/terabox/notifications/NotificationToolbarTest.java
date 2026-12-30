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
package app.hxreborn.extension.terabox.notifications;

import android.app.Application;
import android.app.Notification;
import android.content.Context;
import app.morphe.extension.shared.Utils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.settings.AppliedPatches;
import app.hxreborn.extension.terabox.settings.EveryPatchApplied;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = EveryPatchApplied.class)
public final class NotificationToolbarTest {

    private Application application;

    @Before
    public void setContext() {
        this.application = RuntimeEnvironment.getApplication();
        Utils.setContext(this.application);
    }

    @After
    public void clearPreferences() {
        this.application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    @Config(sdk = { 31, 36 })
    public void removesToolbarWhereServiceNeedsNoNotification() {
        Assert.assertTrue(NotificationToolbar.isRemoved());
    }

    @Test
    @Config(sdk = { 23, 30 })
    public void keepsNotificationWhereServiceNeedsOne() {
        Assert.assertFalse(NotificationToolbar.isRemoved());
    }

    @Test
    @Config(sdk = { 23, 30 })
    public void keepsPlainNotificationOngoing() {
        Notification notification = NotificationToolbar.plainNotification(this.application);
        Assert.assertNotEquals(0, notification.flags & Notification.FLAG_ONGOING_EVENT);
    }

    @Test
    @Config(sdk = { 26, 30 })
    public void replacesToolbarWithPlainNotificationOnHostChannel() {
        Notification notification = NotificationToolbar.plainNotification(this.application);
        Assert.assertEquals("100001", notification.getChannelId());
        Assert.assertNull(notification.contentView);
        Assert.assertNull(notification.bigContentView);
    }

    @Test
    @Config(sdk = { 23, 36 })
    public void keepsToolbarWhenSwitchIsOff() {
        PatchSettings.setEnabled(AppliedPatches.HIDE_REMINDERS, false);
        Assert.assertFalse(NotificationToolbar.isRemoved());
        Assert.assertNull(NotificationToolbar.plainNotification(this.application));
    }

}
