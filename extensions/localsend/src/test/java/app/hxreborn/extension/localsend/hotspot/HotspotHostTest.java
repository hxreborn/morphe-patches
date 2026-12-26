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
package app.hxreborn.extension.localsend.hotspot;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.Handler;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowWifiManager;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30, shadows = HotspotHostTest.CountingWifiManager.class)
public class HotspotHostTest {

    private static int requests;

    @Test
    public void secondStartIsIgnoredWhileARequestIsPending() {
        Context context = RuntimeEnvironment.getApplication();
        requests = 0;

        HotspotHost.start(context);
        HotspotHost.start(context);
        Assert.assertEquals(1, requests);

        HotspotHost.onFailed(WifiManager.LocalOnlyHotspotCallback.ERROR_GENERIC);
        HotspotHost.start(context);
        Assert.assertEquals(2, requests);
        HotspotHost.onStopped();
    }

    @Implements(WifiManager.class)
    public static class CountingWifiManager extends ShadowWifiManager {

        @Implementation
        @SuppressWarnings("unused")
        protected void startLocalOnlyHotspot(WifiManager.LocalOnlyHotspotCallback callback, Handler handler) {
            requests++;
        }

    }

}
