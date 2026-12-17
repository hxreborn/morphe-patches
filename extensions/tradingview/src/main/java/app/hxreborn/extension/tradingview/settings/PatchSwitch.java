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
package app.hxreborn.extension.tradingview.settings;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import android.content.Context;

import app.hxreborn.extension.tradingview.PatchSettings;

@SuppressWarnings("unused")
public final class PatchSwitch {

    private static final Map<String, Boolean> SAVED_STATES = new ConcurrentHashMap<>();

    private PatchSwitch() {
    }

    public static boolean isOn(String key) {
        Boolean saved = SAVED_STATES.get(key);
        if (saved != null) {
            return saved;
        }
        Context context = PatchSettings.application();
        if (context == null) {
            return PatchSettings.isEnabledByDefault(key);
        }
        boolean enabled = PatchSettings.isEnabled(context, key);
        SAVED_STATES.put(key, enabled);
        return enabled;
    }

}
