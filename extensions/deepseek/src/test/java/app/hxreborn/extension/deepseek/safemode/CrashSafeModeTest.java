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
package app.hxreborn.extension.deepseek.safemode;

import android.app.ApplicationExitInfo;

import org.junit.Assert;
import org.junit.Test;

public final class CrashSafeModeTest {

    private static final long NOW = 1_800_000_000_000L;

    private static final long ONE_MINUTE_MS = 60000L;

    @Test
    public void pauseAfterACrashInsideTheWindow() {
        Assert.assertTrue(CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_CRASH, NOW - ONE_MINUTE_MS, NOW));
    }

    @Test
    public void pauseAfterANativeCrashInsideTheWindow() {
        Assert.assertTrue(CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_CRASH_NATIVE, NOW - ONE_MINUTE_MS, NOW));
    }

    @Test
    public void pauseAfterANotRespondingExitInsideTheWindow() {
        Assert.assertTrue(CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_ANR, NOW - ONE_MINUTE_MS, NOW));
    }

    @Test
    public void keepPatchesAfterASelfExit() {
        Assert.assertFalse(CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_EXIT_SELF, NOW - ONE_MINUTE_MS, NOW));
    }

    @Test
    public void keepPatchesAfterAUserRequestedStop() {
        Assert.assertFalse(
                CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_USER_REQUESTED, NOW - ONE_MINUTE_MS, NOW));
    }

    @Test
    public void keepPatchesAfterALowMemoryKill() {
        Assert.assertFalse(CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_LOW_MEMORY, NOW - ONE_MINUTE_MS, NOW));
    }

    @Test
    public void pauseWhenTheExitIsExactlyAtTheWindowEdge() {
        Assert.assertTrue(
                CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_CRASH, NOW - CrashSafeMode.WINDOW_MS, NOW));
    }

    @Test
    public void keepPatchesOneMillisecondPastTheWindow() {
        Assert.assertFalse(
                CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_CRASH, NOW - CrashSafeMode.WINDOW_MS - 1, NOW));
    }

    @Test
    public void pauseWhenTheExitIsRightNow() {
        Assert.assertTrue(CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_CRASH, NOW, NOW));
    }

    @Test
    public void keepPatchesWhenTheExitTimestampIsInTheFuture() {
        Assert.assertFalse(CrashSafeMode.shouldPause(ApplicationExitInfo.REASON_CRASH, NOW + 1, NOW));
    }

}
