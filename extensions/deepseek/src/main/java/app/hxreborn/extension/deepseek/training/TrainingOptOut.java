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
package app.hxreborn.extension.deepseek.training;

import android.os.SystemClock;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class TrainingOptOut {

    private static final long REQUEST_INTERVAL_MS = 30_000L;

    private static final OptOutThrottle THROTTLE = new OptOutThrottle(REQUEST_INTERVAL_MS);

    private TrainingOptOut() {
    }

    public static boolean shouldRequestOptOut(Boolean current) {
        if (!PatchSettings.keepChatsOutOfTraining() || !Boolean.TRUE.equals(current)) {
            return false;
        }
        if (!THROTTLE.tryAcquire(SystemClock.elapsedRealtime())) {
            return false;
        }
        Log.i(PatchSettings.LOG_TAG, "Requested the training opt-out");
        return true;
    }

    public static boolean allowToggle(boolean requested) {
        return !(PatchSettings.keepChatsOutOfTraining() && requested);
    }

    public static boolean requestValue(boolean stock) {
        return stock && !PatchSettings.keepChatsOutOfTraining();
    }

}
