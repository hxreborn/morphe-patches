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
package app.hxreborn.extension.aliexpress.navigation;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.glass.GlassPreview;
import app.hxreborn.extension.shared.glass.TabRowFactory;

final class NavigationBarPreview implements TabRowFactory {

    private static final int FALLBACK_ICON_SIZE_DP = 24;

    private static final int ICON_TOP_MARGIN_DP = 8;

    private static final int LABEL_BOTTOM_MARGIN_DP = 6;

    private static volatile PreviewTabs tabs = PreviewTabs.EMPTY;

    private final PreviewTabs shown;

    private NavigationBarPreview(PreviewTabs shown) {
        this.shown = shown;
    }

    private static int iconId() {
        return 0;
    }

    private static int labelId() {
        return 0;
    }

    private static int titleId() {
        return 0;
    }

    private static int barHeightId() {
        return 0;
    }

    static void capture(View bar) {
        final List<Drawable.ConstantState> icons = new ArrayList<>();
        final List<CharSequence> titles = new ArrayList<>();
        final List<View> items = new ArrayList<>();
        collectTabs(bar, items);
        int selected = -1;
        int activeColor = 0;
        int inactiveColor = 0;
        int iconSize = 0;
        float labelSize = 0f;
        for (View item : items) {
            if (!(item.findViewById(iconId()) instanceof ImageView icon)
                    || !(item.findViewById(titleId()) instanceof TextView title) || icon.getDrawable() == null) {
                continue;
            }
            if (item.isSelected()) {
                selected = icons.size();
                activeColor = title.getCurrentTextColor();
            } else {
                inactiveColor = title.getCurrentTextColor();
            }
            iconSize = icon.getWidth();
            labelSize = title.getTextSize();
            icons.add(icon.getDrawable().getConstantState());
            titles.add(title.getText());
        }
        tabs = new PreviewTabs(icons, titles, selected, activeColor, inactiveColor, iconSize, labelSize);
    }

    private static void collectTabs(View view, List<View> items) {
        if (view.getVisibility() != View.VISIBLE) {
            return;
        }
        if (view.hasOnClickListeners() && view.findViewById(iconId()) != null) {
            items.add(view);
            return;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                collectTabs(group.getChildAt(index), items);
            }
        }
    }

    static GlassPreview create(Activity activity) {
        final PreviewTabs shown = tabs;
        final int barHeight = activity.getResources().getDimensionPixelSize(barHeightId());
        return new GlassPreview(activity, shown.selected, new NavigationBarPreview(shown), barHeight);
    }

    @Override
    public View createRow(Context context) {
        final LinearLayout row = new LinearLayout(context);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        final List<View> items = new ArrayList<>();
        final int iconSize = (this.shown.iconSize > 0) ? this.shown.iconSize
                : Dimensions.dp(context, FALLBACK_ICON_SIZE_DP);
        for (int index = 0; index < this.shown.icons.size(); index++) {
            final View item = createItem(context, index, iconSize);
            item.setOnClickListener((clicked) -> select(items, clicked));
            items.add(item);
            row.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        final int selected = this.shown.selected;
        select(items, (selected >= 0 && selected < items.size()) ? items.get(selected) : null);
        return row;
    }

    private View createItem(Context context, int index, int iconSize) {
        final FrameLayout item = new FrameLayout(context);
        final ImageView icon = new ImageView(context);
        icon.setId(iconId());
        final Drawable.ConstantState iconState = this.shown.icons.get(index);
        if (iconState != null) {
            icon.setImageDrawable(iconState.newDrawable(context.getResources()).mutate());
        }
        final FrameLayout slot = new FrameLayout(context);
        slot.addView(icon, new FrameLayout.LayoutParams(iconSize, iconSize));
        final FrameLayout.LayoutParams slotParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        slotParams.topMargin = Dimensions.dp(context, ICON_TOP_MARGIN_DP);
        item.addView(slot, slotParams);
        final TextView title = new TextView(context);
        title.setId(labelId());
        title.setText(this.shown.titles.get(index));
        title.setSingleLine(true);
        if (this.shown.labelSize > 0f) {
            title.setTextSize(TypedValue.COMPLEX_UNIT_PX, this.shown.labelSize);
        }
        final FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        titleParams.bottomMargin = Dimensions.dp(context, LABEL_BOTTOM_MARGIN_DP);
        item.addView(title, titleParams);
        return item;
    }

    private void select(List<View> items, View selected) {
        for (View item : items) {
            final boolean active = item == selected;
            final int color = active ? this.shown.activeColor : this.shown.inactiveColor;
            item.setSelected(active);
            if (item.findViewById(iconId()) instanceof ImageView icon) {
                icon.setColorFilter(color, PorterDuff.Mode.SRC_IN);
            }
            if (item.findViewById(labelId()) instanceof TextView title) {
                title.setTextColor(color);
            }
        }
    }

}
