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
package app.hxreborn.extension.pepper.navigation;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.hxreborn.extension.shared.glass.FloatingNavigationView;
import app.hxreborn.extension.shared.glass.GlassPreview;
import app.hxreborn.extension.shared.glass.TabRowFactory;

final class NavigationBarPreview implements TabRowFactory {

    static GlassPreview create(Activity activity) {
        int selectedTab = FloatingNavigationView.selectedTab(activity.getWindow().getDecorView());
        int barHeight = activity.getResources().getDimensionPixelSize(barHeightId());
        return new GlassPreview(activity, selectedTab, new NavigationBarPreview(), barHeight);
    }

    @Override
    public View createRow(Context context) {
        FrameLayout row = new FrameLayout(context);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        View navigation = LayoutInflater.from(context).inflate(previewLayoutId(), row, false);
        row.setBackground(navigation.getBackground());
        navigation.setBackground(null);
        row.addView(navigation,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return row;
    }

    private static int previewLayoutId() {
        return 0;
    }

    private static int barHeightId() {
        return 0;
    }

}
