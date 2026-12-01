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
package app.hxreborn.extension.showly;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import app.hxreborn.extension.shared.glass.FloatingNavigationView;
import app.hxreborn.extension.shared.glass.GlassPreview;
import app.hxreborn.extension.shared.glass.TabRowFactory;

final class NavigationBarPreview implements TabRowFactory {

    private static int selectedTab = -1;

    static void captureSelectedTab(View view) {
        selectedTab = FloatingNavigationView.selectedTab(view.getRootView());
    }

    static GlassPreview create(Activity activity, SettingsStyle style) {
        int barHeight = activity.getResources().getDimensionPixelSize(bottomMenuHeight());
        return new GlassPreview(activity, selectedTab, new NavigationBarPreview(), barHeight, style.cardSurface);
    }

    @Override
    public View createRow(Context context) {
        FrameLayout row = new FrameLayout(context);
        row.setBackground(context.getDrawable(bottomMenuBackground()));
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LayoutInflater.from(context).inflate(FloatingNavigationBar.glassMenuLayoutId(), row, true);
        return row;
    }

    private static int bottomMenuBackground() {
        return 0;
    }

    private static int bottomMenuHeight() {
        return 0;
    }

}
