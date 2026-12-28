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
package app.hxreborn.extension.readera.files;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

public final class OpenWithEntries {

    public static final String SETTING = "open_only_books";

    static final String BOOKS = "org.readera.read.OpenBooks";

    static final String ALL_FILES = "org.readera.read.OpenAllFiles";

    private OpenWithEntries() {
    }

    public static boolean onlyBooks(Context context) {
        return context.getPackageManager()
            .getComponentEnabledSetting(
                    new ComponentName(context, ALL_FILES)) != PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
    }

    public static boolean setOnlyBooks(Context context, boolean onlyBooks) {
        setState(context, onlyBooks ? BOOKS : ALL_FILES, PackageManager.COMPONENT_ENABLED_STATE_ENABLED);
        setState(context, onlyBooks ? ALL_FILES : BOOKS, PackageManager.COMPONENT_ENABLED_STATE_DISABLED);
        return onlyBooks(context) == onlyBooks;
    }

    private static void setState(Context context, String entry, int state) {
        context.getPackageManager()
            .setComponentEnabledSetting(new ComponentName(context, entry), state, PackageManager.DONT_KILL_APP);
    }

}
