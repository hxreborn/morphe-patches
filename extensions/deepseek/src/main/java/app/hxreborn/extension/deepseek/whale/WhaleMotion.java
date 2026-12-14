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
package app.hxreborn.extension.deepseek.whale;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class WhaleMotion {

    private static final int NOT_LATCHED = -1;

    private static volatile int latchedPeriodMillis = NOT_LATCHED;

    private WhaleMotion() {
    }

    public static int periodMillis() {
        if (latchedPeriodMillis != NOT_LATCHED) {
            return latchedPeriodMillis;
        }
        boolean ready = PatchSettings.applicationContext() != null;
        return latch(ready, ready && PatchSettings.spinHomeWhale(), PatchSettings.text(PatchSettings.WHALE_SPIN_SPEED));
    }

    static int latch(boolean ready, boolean active, String savedKey) {
        int latched = latchedPeriodMillis;
        if (latched != NOT_LATCHED) {
            return latched;
        }
        if (!ready) {
            return 0;
        }
        int period = WhaleSpeed.periodMillis(active, savedKey);
        latchedPeriodMillis = period;
        return period;
    }

    static void reset() {
        latchedPeriodMillis = NOT_LATCHED;
    }

}
