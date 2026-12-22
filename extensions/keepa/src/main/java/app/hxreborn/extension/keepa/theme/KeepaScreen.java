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
package app.hxreborn.extension.keepa.theme;

import android.annotation.SuppressLint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsPanelBase;

public final class KeepaScreen extends PatchesSettingsPanelBase {

    private static final int STATUS_BAR_FALLBACK_DP = 24;

    private final KeepaViews views;

    private final View header;

    private final ScrollView scroll;

    private final View bottomButton;

    public KeepaScreen(KeepaViews views, View header, ScrollView scroll, View bottomButton) {
        super(views.activity);
        this.views = views;
        this.header = header;
        this.scroll = scroll;
        this.bottomButton = bottomButton;
    }

    @Override
    public View createContent() {
        this.scroll.setFillViewport(true);
        final LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, this.views.dp(KeepaViews.BUTTON_HEIGHT_DP));
        final int gutter = this.views.dp(KeepaViews.GUTTER_DP);
        buttonParams.setMargins(gutter, gutter, gutter, gutter);
        this.bottomButton.setLayoutParams(buttonParams);

        final LinearLayout screen = createColumn();
        screen.addView(this.header);
        addWeightedContent(screen, this.scroll);
        screen.addView(this.bottomButton);
        screen.setBackgroundColor(ScreenBackground.color(activity()));
        screen.setPadding(0, systemBarHeight("status_bar_height", STATUS_BAR_FALLBACK_DP), 0,
                systemBarHeight("navigation_bar_height", 0));
        return screen;
    }

    @SuppressLint("DiscouragedApi")
    private int systemBarHeight(String name, int fallbackDp) {
        final int id = activity().getResources().getIdentifier(name, "dimen", "android");
        return (id > 0) ? activity().getResources().getDimensionPixelSize(id) : this.views.dp(fallbackDp);
    }

}
