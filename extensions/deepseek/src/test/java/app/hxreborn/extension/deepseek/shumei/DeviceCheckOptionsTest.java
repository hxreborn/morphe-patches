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
package app.hxreborn.extension.deepseek.shumei;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowVMRuntime;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = DeviceCheckOptionsTest.AppliedDisableRootChecks.class)
public final class DeviceCheckOptionsTest {

    private static final int APP_KEY_COUNT = 3;

    private static final Set<String> APP_KEYS = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList("bssid", "ssid", "sensor")));

    @Before
    public void initializePreferences() {
        ShadowVMRuntime.setIs64Bit(true);
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        Assert.assertTrue(PatchSettings.disableRootChecks());
    }

    @After
    public void resetPreferences() {
        ShadowVMRuntime.setIs64Bit(true);
        PatchSettings.resetToDefaults();
    }

    @Test
    public void addOnlyTheMagiskMountsToTheAppKeysOnA64BitProcess() {
        Set<String> keys = DeviceCheckOptions.withSuAndMagiskChecksNotCollected(APP_KEYS);

        Assert.assertTrue(keys.containsAll(APP_KEYS));
        Assert.assertTrue(keys.contains("a135"));
        Assert.assertFalse(keys.contains("b15"));
        Assert.assertEquals(APP_KEYS.size() + 1, keys.size());
    }

    @Test
    public void addMagiskMountsAndSuPathsToTheAppKeysOnA32BitProcess() {
        ShadowVMRuntime.setIs64Bit(false);

        Set<String> keys = DeviceCheckOptions.withSuAndMagiskChecksNotCollected(APP_KEYS);

        Assert.assertTrue(keys.containsAll(APP_KEYS));
        Assert.assertTrue(keys.contains("a135"));
        Assert.assertTrue(keys.contains("b15"));
        Assert.assertEquals(APP_KEYS.size() + 2, keys.size());
    }

    @Test
    public void keepTheAppKeysUnmodified() {
        DeviceCheckOptions.withSuAndMagiskChecksNotCollected(APP_KEYS);

        Assert.assertEquals(APP_KEY_COUNT, APP_KEYS.size());
    }

    @Test
    public void disableRootChecksWhenTheAppHasNoKeys() {
        Set<String> keys = DeviceCheckOptions.withSuAndMagiskChecksNotCollected(null);

        Assert.assertEquals(Collections.singleton("a135"), keys);
    }

    @Test
    public void returnTheAppKeysWhenTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.DISABLE_ROOT_CHECKS, false);

        Assert.assertSame(APP_KEYS, DeviceCheckOptions.withSuAndMagiskChecksNotCollected(APP_KEYS));
    }

    @Test
    public void readAPropertyThatDoesNotExistInsteadOfDebuggable() {
        Assert.assertEquals("xo.debuggable", DeviceCheckOptions.withDebuggablePropertyNotCollected("ro.debuggable"));
    }

    @Test
    public void readDebuggableWhenTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.DISABLE_ROOT_CHECKS, false);

        Assert.assertEquals("ro.debuggable", DeviceCheckOptions.withDebuggablePropertyNotCollected("ro.debuggable"));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedDisableRootChecks {

        @Implementation
        protected static boolean disableRootChecks() {
            return true;
        }

    }

}
