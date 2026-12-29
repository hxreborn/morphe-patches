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
package app.hxreborn.extension.kick.quality;

import java.util.List;
import java.util.TreeSet;

import android.content.SharedPreferences;

import app.hxreborn.extension.kick.PatchSettings;

final class ChosenQuality {

    static final int AUTOMATIC = 0;

    private final SharedPreferences preferences;

    private boolean automatic = true;

    private boolean ignoreNextSave;

    ChosenQuality(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    boolean isAutomatic() {
        return this.automatic;
    }

    int restore(List<Integer> available) {
        int chosen = this.preferences.getInt(PatchSettings.VIDEO_QUALITY, AUTOMATIC);
        int restored = (chosen != AUTOMATIC) ? closest(available, chosen) : AUTOMATIC;
        this.automatic = restored == AUTOMATIC;
        this.ignoreNextSave = !this.automatic;
        return restored;
    }

    void save(int quality, boolean remember) {
        if (quality == AUTOMATIC) {
            this.automatic = true;
            this.ignoreNextSave = true;
            if (remember) {
                this.preferences.edit().remove(PatchSettings.VIDEO_QUALITY).apply();
            }
            return;
        }
        if (this.ignoreNextSave) {
            this.ignoreNextSave = false;
            return;
        }
        this.automatic = false;
        if (remember) {
            this.preferences.edit().putInt(PatchSettings.VIDEO_QUALITY, quality).apply();
        }
    }

    private static int closest(List<Integer> available, int chosen) {
        TreeSet<Integer> qualities = new TreeSet<>(available);
        Integer lower = qualities.floor(chosen);
        Integer closest = (lower != null && lower > AUTOMATIC) ? lower : qualities.higher(chosen);
        return (closest != null) ? closest : AUTOMATIC;
    }

}
