/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.iiec.signature;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Looper;
import android.provider.Settings;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowAlertDialog;

@RunWith(RobolectricTestRunner.class)
public final class RepositoryPluginAccessTest {

    private Activity activity;

    @Before
    public void startActivity() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        declareRequestedPermissions(Manifest.permission.REQUEST_INSTALL_PACKAGES);
    }

    private void declareRequestedPermissions(String... permissions) {
        shadowOf(this.activity.getPackageManager())
            .getInternalMutablePackageInfo(this.activity.getPackageName()).requestedPermissions = permissions;
    }

    private void allowInstalls(boolean allowed) {
        shadowOf(this.activity.getPackageManager()).setCanRequestPackageInstalls(allowed);
    }

    @Test
    public void keepsPluginLaunchWhenInstallsAreAllowed() {
        // given
        allowInstalls(true);

        // when
        final boolean handled = RepositoryPluginAccess.requestAccess(this.activity);

        // then
        assertFalse(handled);
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
    }

    @Test
    public void keepsPluginLaunchWhenManifestLacksInstallPermission() {
        // given
        declareRequestedPermissions();
        allowInstalls(false);

        // when
        final boolean handled = RepositoryPluginAccess.requestAccess(this.activity);

        // then
        assertFalse(handled);
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
    }

    @Test
    public void asksForAccessWhenInstallsAreBlocked() {
        // given
        allowInstalls(false);

        // when
        final boolean handled = RepositoryPluginAccess.requestAccess(this.activity);

        // then
        assertTrue(handled);
        assertTrue(ShadowAlertDialog.getLatestAlertDialog().isShowing());
    }

    @Test
    public void opensUnknownAppSourcesSettingsForThisPackage() {
        // given
        allowInstalls(false);
        RepositoryPluginAccess.requestAccess(this.activity);
        final AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();

        // when
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        shadowOf(Looper.getMainLooper()).idle();

        // then
        final Intent started = shadowOf(this.activity).getNextStartedActivity();
        assertEquals(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, started.getAction());
        assertEquals("package:" + this.activity.getPackageName(), started.getDataString());
    }

}
