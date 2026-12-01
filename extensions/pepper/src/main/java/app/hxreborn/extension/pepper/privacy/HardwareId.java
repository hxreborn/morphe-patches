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
package app.hxreborn.extension.pepper.privacy;

import java.util.UUID;

import android.content.Context;
import android.content.SharedPreferences;

@SuppressWarnings("unused")
public final class HardwareId {

    private static final String PREFERENCES_NAME = "morphe_pepper";

    private static final String PREFERENCE_KEY = "mock_hwid";

    private static String hardwareId;

    private HardwareId() {
    }

    public static synchronized void initialize(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        String storedValue = preferences.getString(PREFERENCE_KEY, null);
        if (storedValue != null) {
            hardwareId = storedValue;
            return;
        }
        if (hardwareId == null) {
            hardwareId = generate();
        }
        preferences.edit().putString(PREFERENCE_KEY, hardwareId).apply();
    }

    public static synchronized String getOrCreate() {
        if (hardwareId == null) {
            hardwareId = generate();
        }
        return hardwareId;
    }

    private static String generate() {
        return UUID.randomUUID().toString().replace("-", "");
    }

}
