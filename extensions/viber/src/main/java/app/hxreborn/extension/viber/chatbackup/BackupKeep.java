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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

public final class BackupKeep {

    public static final int UNLIMITED = 0;

    public static final int DEFAULT = 5;

    private static final List<Integer> CHOICES = Collections
        .unmodifiableList(Arrays.asList(UNLIMITED, 3, DEFAULT, 10, 30));

    private BackupKeep() {
    }

    public static List<Integer> choices() {
        return CHOICES;
    }

    public static String label(Context context, int keep) {
        if (keep == UNLIMITED) {
            return MenuStrings.text(context, "hx_viber_auto_backup_unlimited", "Unlimited");
        }
        return Integer.toString(keep);
    }

}
