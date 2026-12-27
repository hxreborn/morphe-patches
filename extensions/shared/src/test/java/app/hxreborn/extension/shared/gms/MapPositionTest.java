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
package app.hxreborn.extension.shared.gms;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
public final class MapPositionTest {

    private final Context context = RuntimeEnvironment.getApplication();

    @Before
    public void startApp() {
        Robolectric.setupContentProvider(MicroGStartupProvider.class);
    }

    private void installMicroG(String... permissions) {
        PackageInfo microG = new PackageInfo();
        microG.packageName = "<microg-package>";
        microG.requestedPermissions = permissions;
        microG.requestedPermissionsFlags = new int[permissions.length];
        Arrays.fill(microG.requestedPermissionsFlags, PackageInfo.REQUESTED_PERMISSION_GRANTED);
        Shadows.shadowOf(this.context.getPackageManager()).installPackage(microG);
    }

    @Test
    public void showsThePositionWhenMicroGMayAlwaysReadLocation() {
        installMicroG(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION);

        assertTrue(MapPosition.canShow(true));
        assertFalse(MapPosition.canShow(false));
    }

    @Test
    public void hidesThePositionWithoutLocationAccess() {
        installMicroG();

        assertFalse(MapPosition.canShow(true));
    }

    @Test
    public void hidesThePositionWhenMicroGReadsLocationOnlyInUse() {
        installMicroG(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION);

        assertFalse(MapPosition.canShow(true));
    }

    @Test
    @Config(sdk = Build.VERSION_CODES.P)
    public void needsNoBackgroundAccessBeforeAndroid10() {
        installMicroG(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION);

        assertTrue(MapPosition.canShow(true));
    }

}
