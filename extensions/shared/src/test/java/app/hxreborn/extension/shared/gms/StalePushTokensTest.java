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

    private static final String TOKEN_KEY = "|T|1234567890|*";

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
        tokens().edit().putString(TOKEN_KEY, "cached").commit();
    }

    private void startApp() {
        new StalePushTokens(this.context).clearUnlessIssuedByCurrentInstall();
    }

    @Test
    public void dropsTheTokenCachedBeforeTheFirstCheck() {
        cacheToken();
        installMicroG(10);

        startApp();

        assertFalse(tokens().contains(TOKEN_KEY));
    }

    @Test
    public void dropsTheTokenThatAnEarlierReleaseRecordedAsCurrent() {
        cacheToken();
        installMicroG(10);
        this.context.getSharedPreferences("hxreborn_microg", Context.MODE_PRIVATE)
            .edit()
            .putLong("<microg-package>", 10)
            .commit();

        startApp();

        assertFalse(tokens().contains(TOKEN_KEY));
    }

    @Test
    public void keepsPendingTopicSubscriptions() {
        tokens().edit().putString("topic_operation_queue", "S!news").commit();
        installMicroG(10);

        startApp();

        assertEquals("S!news", tokens().getString("topic_operation_queue", null));
    }

    @Test
    public void keepsTheTokenOfTheSameInstall() {
        installMicroG(10);
        startApp();
        cacheToken();

        startApp();

        assertEquals("cached", tokens().getString(TOKEN_KEY, null));
    }

    @Test
    public void dropsTheTokenAfterMicroGWasInstalledAgain() {
        installMicroG(10);
        startApp();
        cacheToken();
        installMicroG(20);

        startApp();

        assertFalse(tokens().contains(TOKEN_KEY));
    }

    @Test
    public void keepsTheTokenWhileMicroGIsMissing() {
        cacheToken();

        startApp();

        assertEquals("cached", tokens().getString(TOKEN_KEY, null));
    }

    @Test
    public void dropsTheTokenOnceMissingMicroGIsInstalled() {
        cacheToken();
        startApp();
        installMicroG(10);

        startApp();

        assertFalse(tokens().contains(TOKEN_KEY));
    }

}
