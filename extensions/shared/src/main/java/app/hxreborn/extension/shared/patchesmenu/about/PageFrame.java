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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuMotion;

final class PageFrame {

    private PageFrame() {
    }

    static View create(AboutHost host, String title, View action, LinearLayout content) {
        return create(host, title, action, content, null);
    }

    static View createForChristmas(AboutHost host, String title, LinearLayout content) {
        View page = create(host, title, null, content, new SantaHatDrawable());
        page.setBackground(new SnowDrawable(host.style(), MenuMotion.isEnabled(host.activity())));
        return page;
    }

    private static View create(AboutHost host, String title, View action, LinearLayout content, Drawable ornament) {
        if (!host.usesLargeTopAppBar()) {
            return frame(host, host.style().appBar(title, host.menu()::closePage, action), scrollOf(host, content));
        }
        LargeTopAppBar appBar = host.style().largeTopAppBar(title, host.menu()::closePage, action);
        if (ornament != null) {
            appBar.setTitleOrnament(ornament);
        }
        ScrollView scroll = scrollOf(host, appBar.wrapWithLargeTitle(content));
        appBar.collapseOnScroll(scroll);
        return frame(host, appBar.pinnedRow(), scroll);
    }

    private static ScrollView scrollOf(AboutHost host, View content) {
        ScrollView scroll = new ScrollView(host.activity());
        host.style().fadeScrollEdges(scroll);
        host.style().showScrollbar(scroll);
        scroll.addView(content,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private static View frame(AboutHost host, LinearLayout appBar, ScrollView scroll) {
        LinearLayout page = MenuLayout.createColumn(host.activity());
        page.setBackgroundColor(host.style().screenBackground);
        page.setOnApplyWindowInsetsListener(PageFrame::applySystemBarInsets);
        page.addView(appBar);
        MenuLayout.addWeightedContent(page, scroll);
        return page;
    }

    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
