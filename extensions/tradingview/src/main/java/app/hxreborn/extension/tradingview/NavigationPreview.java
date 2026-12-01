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
package app.hxreborn.extension.tradingview;

import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.glass.FloatingNavigationView;
import app.hxreborn.extension.shared.glass.GlassPreview;
import app.hxreborn.extension.shared.glass.TabRowFactory;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class NavigationPreview implements TabRowFactory {

    private final List<Boolean> visibility;

    private int selected;

    private NavigationPreview(List<Boolean> visibility) {
        this.visibility = visibility;
    }

    static GlassPreview create(Activity activity, SettingsStyle style) {
        int barHeight = activity.getResources().getDimensionPixelSize(FloatingNavigationBar.barHeightId());
        View decor = activity.getWindow().getDecorView();
        return new GlassPreview(activity, FloatingNavigationView.selectedTab(decor),
                new NavigationPreview(FloatingNavigationView.tabVisibility(decor)), barHeight, style.cardSurface);
    }

    @Override
    public View createRow(Context context) {
        Resources resources = context.getResources();
        String[] titles = resources.getStringArray(FloatingNavigationBar.tabTitlesId());
        LayoutInflater inflater = LayoutInflater.from(context);
        LinearLayout row = new LinearLayout(context);
        row.setBackground(context.getDrawable(FloatingNavigationBar.pillDrawableId()));
        row.addView(inflater.inflate(FloatingNavigationBar.tabSpaceLayoutId(), row, false));
        TypedArray icons = resources.obtainTypedArray(FloatingNavigationBar.tabIconsId());
        try {
            for (int index = 0; index < Math.min(titles.length, icons.length()); index++) {
                View tab = inflater.inflate(FloatingNavigationBar.tabLayoutId(), row, false);
                TextView label = tab.findViewById(android.R.id.text1);
                label.setText(titles[index]);
                ImageView icon = tab.findViewById(android.R.id.icon);
                icon.setImageDrawable(context.getDrawable(icons.getResourceId(index, 0)));
                icon.setImageTintList(label.getTextColors());
                tab.setSelected(index == this.selected);
                if (index < this.visibility.size() && !this.visibility.get(index)) {
                    tab.setVisibility(View.GONE);
                }
                int tabIndex = index;
                tab.setOnClickListener((view) -> select(row, tabIndex));
                row.addView(tab);
            }
        } finally {
            icons.recycle();
        }
        row.addView(inflater.inflate(FloatingNavigationBar.tabSpaceLayoutId(), row, false));
        return row;
    }

    private void select(ViewGroup row, int index) {
        this.selected = index;
        for (int child = 1; child < row.getChildCount() - 1; child++) {
            row.getChildAt(child).setSelected(child - 1 == index);
        }
    }

}
