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
package app.hxreborn.extension.pepper.settings;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;

@SuppressWarnings("unused")
public final class PatchesMenu {

    public static final String PREFERENCE_KEY = "hx_pepper_patches";

    static final String TITLE = "hxreborn patches";

    private PatchesMenu() {
    }

    public static boolean openPreference(String key, Context context) {
        if (!PREFERENCE_KEY.equals(key)) {
            return false;
        }
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                Activity activity = (Activity) context;
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    new PatchesSettingsDialog(activity).show();
                    return true;
                }
                return false;
            }
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) {
                return false;
            }
            context = base;
        }
        return false;
    }

}
