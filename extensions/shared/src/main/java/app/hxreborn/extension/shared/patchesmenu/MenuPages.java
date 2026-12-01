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
package app.hxreborn.extension.shared.patchesmenu;

import android.view.View;
import android.view.ViewGroup;

final class MenuPages {

    private ViewGroup container;

    private View screen;

    void open(ViewGroup container, View page) {
        if (this.screen == null) {
            View screen = container.getChildAt(0);
            if (screen == null) {
                throw new IllegalStateException("Patches menu has no screen to replace with a page");
            }
            this.container = container;
            this.screen = screen;
        }
        this.container.removeAllViews();
        this.container.addView(page,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        this.container.requestApplyInsets();
    }

    boolean close() {
        if (this.screen == null) {
            return false;
        }
        this.container.removeAllViews();
        this.container.addView(this.screen);
        this.screen = null;
        this.container.requestApplyInsets();
        return true;
    }

}
