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
            return true;
        }
        boolean enabled = PatchSettings.isEnabled(context, key);
        SAVED_STATES.put(key, enabled);
        return enabled;
    }

}
