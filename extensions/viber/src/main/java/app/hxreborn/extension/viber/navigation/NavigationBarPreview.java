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
package app.hxreborn.extension.viber.navigation;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.glass.GlassPreview;
import app.hxreborn.extension.shared.glass.TabRowFactory;

final class NavigationBarPreview implements TabRowFactory {

    private static volatile PreviewTabs tabs = PreviewTabs.EMPTY;

    private final PreviewTabs shown;

    private NavigationBarPreview(PreviewTabs shown) {
        this.shown = shown;
    }

    private static int iconId() {
        return 0;
    }

    private static int titleId() {
        return 0;
    }

    private static int barHeightId() {
        return 0;
    }

    private static int barBackgroundAttribute() {
        return 0;
    }

    static void capture(View bar) {
        if (!(bar instanceof ViewGroup row)) {
            return;
        }
        final List<Drawable.ConstantState> icons = new ArrayList<>();
        final List<CharSequence> titles = new ArrayList<>();
        int selected = -1;
        int activeColor = 0;
        int inactiveColor = 0;
        for (int index = 0; index < row.getChildCount(); index++) {
            final View item = row.getChildAt(index);
            if (item.getVisibility() != View.VISIBLE || !item.hasOnClickListeners()
                    || !(item.findViewById(iconId()) instanceof ImageView icon)
                    || !(item.findViewById(titleId()) instanceof TextView title) || icon.getDrawable() == null) {
                continue;
            }
            if (item.isSelected()) {
                selected = icons.size();
                activeColor = title.getCurrentTextColor();
            } else {
                inactiveColor = title.getCurrentTextColor();
            }
            icons.add(icon.getDrawable().getConstantState());
            titles.add(title.getText());
        }
        tabs = new PreviewTabs(icons, titles, selected, activeColor, inactiveColor);
    }

    static GlassPreview create(Activity activity) {
        final PreviewTabs shown = tabs;
        final int barHeight = activity.getResources().getDimensionPixelSize(barHeightId());
        return new GlassPreview(activity, shown.selected, new NavigationBarPreview(shown), barHeight);
    }

    @Override
    public View createRow(Context context) {
        final LinearLayout row = new LinearLayout(context);
        final TypedArray background = context.obtainStyledAttributes(new int[] { barBackgroundAttribute() });
        row.setBackground(background.getDrawable(0));
        background.recycle();
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        final List<View> items = new ArrayList<>();
        final LayoutInflater inflater = LayoutInflater.from(context);
        for (int index = 0; index < this.shown.icons.size(); index++) {
            final Drawable.ConstantState iconState = this.shown.icons.get(index);
            final View item = inflater.inflate(FloatingNavigationBar.glassItemLayoutId(), row, false);
            if (iconState != null && item.findViewById(iconId()) instanceof ImageView icon) {
                icon.setImageDrawable(iconState.newDrawable(context.getResources()).mutate());
            }
            if (item.findViewById(titleId()) instanceof TextView title) {
                title.setText(this.shown.titles.get(index));
            }
            item.setOnClickListener((clicked) -> select(items, clicked));
            items.add(item);
            row.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        return row;
    }

    private void select(List<View> items, View selected) {
        for (View item : items) {
            final boolean active = item == selected;
            item.setSelected(active);
            if (item.findViewById(iconId()) instanceof ImageView icon) {
                if (active) {
                    icon.clearColorFilter();
                } else {
                    icon.setColorFilter(this.shown.inactiveColor, PorterDuff.Mode.SRC_IN);
                }
            }
            if (item.findViewById(titleId()) instanceof TextView title) {
                title.setTextColor(active ? this.shown.activeColor : this.shown.inactiveColor);
            }
        }
    }

}
