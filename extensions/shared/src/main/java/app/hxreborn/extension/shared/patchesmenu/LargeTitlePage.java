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

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;

public final class LargeTitlePage {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private LargeTitlePage() {
    }

    public static View create(PatchesMenuScreen menu, String title, LinearLayout content) {
        return create(menu.activity(), menu.style(), title, menu::closePage, content, null);
    }

    public static View create(Context context, SettingsStyle style, String title, Runnable close, LinearLayout content,
            View pinned) {
        int inset = style.dp(SettingsStyle.SCREEN_INSET_DP);
        content.setPadding(inset, 0, inset, style.dp(CONTENT_BOTTOM_PADDING_DP));
        LargeTopAppBar appBar = style.largeTopAppBar(title, close, null);
        ScrollView scroll = new ScrollView(context);
        style.fadeScrollEdges(scroll);
        scroll.addView(appBar.wrapWithLargeTitle(content),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (pinned != null) {
            appBar.pinBelow(pinned);
        }
        appBar.collapseOnScroll(scroll);
        LinearLayout page = MenuLayout.createColumn(context);
        page.setBackgroundColor(style.screenBackground);
        page.setOnApplyWindowInsetsListener(LargeTitlePage::applySystemBarInsets);
        page.addView(appBar.pinnedRow());
        MenuLayout.addWeightedContent(page, scroll);
        return page;
    }

    static ScrollView scrollOf(View page) {
        return (ScrollView) ((ViewGroup) page).getChildAt(1);
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
