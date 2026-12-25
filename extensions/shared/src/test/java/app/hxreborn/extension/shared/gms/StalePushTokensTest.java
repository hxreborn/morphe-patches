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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class StalePushTokensTest {

    private final Context context = RuntimeEnvironment.getApplication();

    private void installMicroG(long firstInstallTime) {
        PackageInfo info = new PackageInfo();
        info.packageName = "<microg-package>";
        info.firstInstallTime = firstInstallTime;
        Shadows.shadowOf(this.context.getPackageManager()).installPackage(info);
    }

    private SharedPreferences tokens() {
        return this.context.getSharedPreferences("<push-token-store>", Context.MODE_PRIVATE);
    }

    private void cacheToken() {
        tokens().edit().putString("token", "cached").commit();
    }

    @Test
    public void keepsTheTokenWhenTheInstallIsFirstSeen() {
        cacheToken();
        installMicroG(10);

        new StalePushTokens(this.context).clearAfterReinstall();

        assertEquals("cached", tokens().getString("token", null));
    }

    @Test
    public void keepsTheTokenOfTheSameInstall() {
        installMicroG(10);
        new StalePushTokens(this.context).clearAfterReinstall();
        cacheToken();

        new StalePushTokens(this.context).clearAfterReinstall();

        assertEquals("cached", tokens().getString("token", null));
    }

    @Test
    public void dropsTheTokenAfterMicroGWasInstalledAgain() {
        installMicroG(10);
        new StalePushTokens(this.context).clearAfterReinstall();
        cacheToken();
        installMicroG(20);

        new StalePushTokens(this.context).clearAfterReinstall();

        assertFalse(tokens().contains("token"));
    }

    @Test
    public void keepsTheTokenWhileMicroGIsMissing() {
        cacheToken();

        new StalePushTokens(this.context).clearAfterReinstall();

        assertEquals("cached", tokens().getString("token", null));
    }

}
