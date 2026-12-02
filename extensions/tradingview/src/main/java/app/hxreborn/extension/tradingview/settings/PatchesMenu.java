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

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;
import android.view.MenuItem;

import app.hxreborn.extension.tradingview.PatchSettings;

@SuppressWarnings("unused")
public final class PatchesMenu {

    static final String SETTINGS_ROW_TITLE = "hxreborn patches";

    private PatchesMenu() {
    }

    static int settingsItemId() {
        return 0;
    }

    public static boolean openIfSelected(MenuItem item, Context context) {
        if (item.getItemId() != settingsItemId()) {
            return false;
        }
        Context host = context;
        while (host instanceof ContextWrapper && !(host instanceof Activity)) {
            host = ((ContextWrapper) host).getBaseContext();
        }
        if (!(host instanceof Activity)) {
            Log.w(PatchSettings.LOG_TAG, "Settings row is not attached to an activity");
            return true;
        }
        new PatchesSettingsDialog((Activity) host).show();
        return true;
    }

}
