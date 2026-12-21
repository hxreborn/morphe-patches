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
package app.hxreborn.extension.viber.chatbackup;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

public enum AutoBackupResult {

    SAVED("saved", "hx_viber_auto_backup_saved", "Saved"),

    FOLDER_ACCESS_LOST("folder_access_lost", "hx_viber_auto_backup_access_lost", "Folder access lost"),

    FAILED("failed", "hx_viber_auto_backup_failed", "Failed");

    private final String key;

    private final String resourceName;

    private final String english;

    AutoBackupResult(String key, String resourceName, String english) {
        this.key = key;
        this.resourceName = resourceName;
        this.english = english;
    }

    public String key() {
        return this.key;
    }

    public String label(Context context) {
        return MenuStrings.text(context, this.resourceName, this.english);
    }

    public static AutoBackupResult of(String key) {
        for (AutoBackupResult result : values()) {
            if (result.key.equals(key)) {
                return result;
            }
        }
        return null;
    }

}
