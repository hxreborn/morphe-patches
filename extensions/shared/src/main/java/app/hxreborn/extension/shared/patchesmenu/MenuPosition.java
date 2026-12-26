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

import android.os.Bundle;

final class MenuPosition {

    private static final String SCROLL_KEY = "hx_menu_scroll";

    private static final String QUERY_KEY = "hx_menu_query";

    private static final String SECTION_KEY = "hx_menu_section";

    private static final String SECTION_SCROLL_KEY = "hx_menu_section_scroll";

    final int scrollY;

    final String query;

    final String section;

    final int sectionScrollY;

    MenuPosition(int scrollY, String query, String section, int sectionScrollY) {
        this.scrollY = scrollY;
        this.query = query;
        this.section = section;
        this.sectionScrollY = sectionScrollY;
    }

    static MenuPosition restore(Bundle state) {
        return new MenuPosition(state.getInt(SCROLL_KEY), state.getString(QUERY_KEY), state.getString(SECTION_KEY),
                state.getInt(SECTION_SCROLL_KEY));
    }

    void save(Bundle state) {
        state.putInt(SCROLL_KEY, this.scrollY);
        state.putString(QUERY_KEY, this.query);
        state.putString(SECTION_KEY, this.section);
        state.putInt(SECTION_SCROLL_KEY, this.sectionScrollY);
    }

}
