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
package app.hxreborn.extension.protonvpn.pause;

import android.content.Context;
import android.content.SharedPreferences;

import app.hxreborn.extension.proton.PatchSettings;

final class PausePreferences {

    static final String DEFAULT_MINUTES_KEY = "vpn_pause_default_minutes";

    private static final String CUSTOM_MINUTES_KEY = "vpn_pause_custom_minutes";

    private final SharedPreferences preferences;

    PausePreferences(Context context) {
        this.preferences = context.getApplicationContext()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    int defaultMinutes() {
        final int minutes = this.preferences.getInt(DEFAULT_MINUTES_KEY, PauseDurations.DEFAULT_MINUTES);
        return (PauseDurations.isValid(minutes)) ? minutes : PauseDurations.DEFAULT_MINUTES;
    }

    int customMinutes() {
        final int minutes = this.preferences.getInt(CUSTOM_MINUTES_KEY, 0);
        return (PauseDurations.isValid(minutes)) ? minutes : 0;
    }

    void setDefaultMinutes(int minutes) {
        this.preferences.edit().putInt(DEFAULT_MINUTES_KEY, minutes).apply();
    }

    void setCustomMinutes(int minutes) {
        this.preferences.edit().putInt(CUSTOM_MINUTES_KEY, minutes).apply();
    }

}
