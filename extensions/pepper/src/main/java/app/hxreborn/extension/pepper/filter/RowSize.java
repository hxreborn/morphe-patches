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
package app.hxreborn.extension.pepper.filter;

import android.view.ViewGroup;

final class RowSize {

    private final int height;

    private final int[] margins;

    private RowSize(int height, int[] margins) {
        this.height = height;
        this.margins = margins;
    }

    static RowSize of(ViewGroup.LayoutParams params) {
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            return new RowSize(params.height,
                    new int[] { margins.leftMargin, margins.topMargin, margins.rightMargin, margins.bottomMargin });
        }
        return new RowSize(params.height, null);
    }

    static void collapse(ViewGroup.LayoutParams params) {
        params.height = 0;
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) params).setMargins(0, 0, 0, 0);
        }
    }

    void restore(ViewGroup.LayoutParams params) {
        params.height = this.height;
        if (this.margins != null && params instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) params).setMargins(this.margins[0], this.margins[1], this.margins[2],
                    this.margins[3]);
        }
    }

}
