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
package app.hxreborn.extension.gammascan.quicksettings;

import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.service.quicksettings.Tile;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowPackageManager;

@RunWith(RobolectricTestRunner.class)
public class ScannerTileServiceTest {

    private final Application application = RuntimeEnvironment.getApplication();

    private final ComponentName scanner = new ComponentName(this.application, "host.ScannerActivity");

    @Before
    public void installScanner() throws Exception {
        IntentFilter launcher = new IntentFilter(Intent.ACTION_MAIN);
        launcher.addCategory(Intent.CATEGORY_LAUNCHER);
        ShadowPackageManager packages = Shadows.shadowOf(this.application.getPackageManager());
        packages.addActivityIfNotPresent(this.scanner);
        packages.addIntentFilterForActivity(this.scanner, launcher);
    }

    @Test
    public void showsTheTileAsInactive() {
        ScannerTileService service = Robolectric.setupService(ScannerTileService.class);
        service.getQsTile().setState(Tile.STATE_ACTIVE);

        service.onStartListening();

        Assert.assertEquals(Tile.STATE_INACTIVE, service.getQsTile().getState());
    }

    @Test
    @Config(sdk = 33)
    public void replacesTheOpenTaskWithTheScanner() {
        Robolectric.setupService(ScannerTileService.class).onClick();

        Intent started = Shadows.shadowOf(this.application).getNextStartedActivity();
        Assert.assertEquals(this.scanner, started.getComponent());
        Assert.assertEquals(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK, started.getFlags());
    }

}
