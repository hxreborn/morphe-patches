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
package app.hxreborn.extension.deepseek.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class PatchesRowIcon {

    public static final PatchesRowIcon INSTANCE = new PatchesRowIcon();

    private static final String ICON_RESOURCE = "hx_deepseek_ic_patches";

    private static volatile int resolved;

    private static volatile boolean missing;

    private PatchesRowIcon() {
    }

    @SuppressLint("DiscouragedApi")
    public static int resourceId(int hostFallback) {
        int cached = resolved;
        if (cached != 0) {
            return cached;
        }
        if (missing) {
            return hostFallback;
        }
        Context context = PatchSettings.applicationContext();
        if (context == null) {
            Log.w(PatchSettings.LOG_TAG, "Application context is not set, using the host icon");
            return hostFallback;
        }
        int id = context.getResources().getIdentifier(ICON_RESOURCE, "drawable", context.getPackageName());
        if (id == 0) {
            missing = true;
            Log.w(PatchSettings.LOG_TAG, "Patches row icon is missing, using the host icon");
            return hostFallback;
        }
        resolved = id;
        return id;
    }

}
