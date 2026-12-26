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

import java.util.List;

import android.os.Bundle;
import android.view.View;
import android.widget.ScrollView;

public final class PageRoutes {

    private static final String OPENER_PREFIX = "hx_menu_open_";

    private static final String PAGE_PREFIX = "hx_menu_page_";

    private static final String ROUTES_KEY = "hx_menu_routes";

    private static final String SCROLLS_KEY = "hx_menu_route_scrolls";

    private PageRoutes() {
    }

    public static void opener(View row, String route) {
        row.setTag(OPENER_PREFIX + route);
    }

    public static void page(View page, String route) {
        page.setTag(PAGE_PREFIX + route);
    }

    static void save(Bundle state, List<View> pages) {
        String[] routes = new String[pages.size()];
        int[] scrolls = new int[pages.size()];
        for (int index = 0; index < pages.size(); index++) {
            View page = pages.get(index);
            Object tag = page.getTag();
            if (tag instanceof String route && route.startsWith(PAGE_PREFIX)) {
                routes[index] = route.substring(PAGE_PREFIX.length());
                scrolls[index] = LargeTitlePage.scrollOf(page).getScrollY();
            }
        }
        state.putStringArray(ROUTES_KEY, routes);
        state.putIntArray(SCROLLS_KEY, scrolls);
    }

    static void open(Bundle state, View content) {
        String[] routes = state.getStringArray(ROUTES_KEY);
        int[] scrolls = state.getIntArray(SCROLLS_KEY);
        if (routes == null) {
            return;
        }
        for (int index = 0; index < routes.length; index++) {
            View opener = content.findViewWithTag(OPENER_PREFIX + routes[index]);
            if (opener == null) {
                return;
            }
            opener.performClick();
            View page = content.findViewWithTag(PAGE_PREFIX + routes[index]);
            if (page == null) {
                return;
            }
            ScrollView scroll = LargeTitlePage.scrollOf(page);
            int scrollY = (scrolls != null) ? scrolls[index] : 0;
            AfterLayout.run(scroll, () -> scroll.scrollTo(0, scrollY));
        }
    }

}
