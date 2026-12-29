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
package hx.platform;

import android.content.Context;

public final class PatchSwitches {

    public static final String PREFERENCES_NAME = "hx_moviebox_patches";

    public static final String HIDE_MIDNIGHT_TAB = "hide_midnight_tab";

    public static final String SAVE_DOWNLOADS = "save_downloads";

    public static final String FASTER_DOWNLOADS = "faster_downloads";

    private PatchSwitches() {
    }

    public static boolean isEnabled(Context context, String key) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE).getBoolean(key, true);
    }

}
