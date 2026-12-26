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
package app.hxreborn.extension.shared.patchesmenu;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

public final class MenuSection {

    final String title;

    final String iconName;

    final String summary;

    final LinearLayout card;

    private final View onlyRow;

    public MenuSection(String title, String iconName, String summary, LinearLayout card) {
        this.title = title;
        this.iconName = iconName;
        this.summary = summary;
        this.card = card;
        this.onlyRow = (card.getChildCount() == 1) ? card.getChildAt(0) : null;
    }

    int rowCount() {
        return (this.onlyRow != null) ? 1 : this.card.getChildCount();
    }

    View onlyRow() {
        return this.onlyRow;
    }

    static void detach(View view) {
        if (view.getParent() instanceof ViewGroup parent) {
            parent.removeView(view);
        }
    }

}
