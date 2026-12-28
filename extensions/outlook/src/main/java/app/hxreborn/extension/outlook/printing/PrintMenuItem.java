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
package app.hxreborn.extension.outlook.printing;

import android.view.Menu;
import android.view.MenuItem;

import app.hxreborn.extension.outlook.settings.PatchSettings;

@SuppressWarnings("unused")
public final class PrintMenuItem {

    private static final int CATEGORY_BEFORE_ALL_OTHERS = 5 << 16;

    private PrintMenuItem() {
    }

    public static void moveToTop(Menu menu) {
        if (PatchSettings.improveEmailPrinting()) {
            moveToTop(menu, itemId());
        }
    }

    static void moveToTop(Menu menu, int itemId) {
        MenuItem print = menu.findItem(itemId);
        if (print == null) {
            return;
        }
        menu.removeItem(itemId);
        menu.add(print.getGroupId(), itemId, CATEGORY_BEFORE_ALL_OTHERS, print.getTitle()).setIcon(print.getIcon());
    }

    private static int itemId() {
        return 0;
    }

}
