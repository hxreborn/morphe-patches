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
package app.hxreborn.extension.aliexpress.navigation;

import java.util.List;

import android.graphics.drawable.Drawable;

final class PreviewTabs {

    static final PreviewTabs EMPTY = new PreviewTabs(List.of(), List.of(), -1, 0, 0, 0, 0f);

    final List<Drawable.ConstantState> icons;

    final List<CharSequence> titles;

    final int selected;

    final int activeColor;

    final int inactiveColor;

    final int iconSize;

    final float labelSize;

    PreviewTabs(List<Drawable.ConstantState> icons, List<CharSequence> titles, int selected, int activeColor,
            int inactiveColor, int iconSize, float labelSize) {
        this.icons = icons;
        this.titles = titles;
        this.selected = selected;
        this.activeColor = activeColor;
        this.inactiveColor = inactiveColor;
        this.iconSize = iconSize;
        this.labelSize = labelSize;
    }

}
