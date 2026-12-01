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
package app.hxreborn.extension.proton.floatingbar;

import android.content.SharedPreferences;
import android.util.Log;

final class LegacyBlurStrength {

    private static final String STRENGTH_KEY = "floating_navigation_bar_blur_strength";

    private static final String BLUR_KEY = "floating_navigation_bar_blur";

    private static final String GLASS_KEY = "floating_navigation_bar_glass";

    private static final int DEFAULT_STRENGTH_DP = 7;

    private static final String LOG_TAG = "hxProton";

    private LegacyBlurStrength() {
    }

    static void migrate(SharedPreferences preferences, String radiusKey, int maxRadius) {
        if (preferences.contains(radiusKey) || !(preferences.contains(STRENGTH_KEY)
                || preferences.contains(BLUR_KEY) || preferences.contains(GLASS_KEY))) {
            return;
        }
        preferences.edit().putInt(radiusKey, strength(preferences, maxRadius)).apply();
    }

    private static int strength(SharedPreferences preferences, int maxRadius) {
        int fallback = preferences.getBoolean(BLUR_KEY, false) ? DEFAULT_STRENGTH_DP : 0;
        int strength = fallback;
        try {
            strength = Integer.parseInt(preferences.getString(STRENGTH_KEY, String.valueOf(fallback)));
        } catch (NumberFormatException | ClassCastException ex) {
            Log.w(LOG_TAG, "Legacy navigation blur strength is invalid, using the old fallback", ex);
        }
        strength = Math.max(0, Math.min(maxRadius, strength));
        return (strength == 0 && preferences.getBoolean(GLASS_KEY, false)) ? DEFAULT_STRENGTH_DP : strength;
    }

}
