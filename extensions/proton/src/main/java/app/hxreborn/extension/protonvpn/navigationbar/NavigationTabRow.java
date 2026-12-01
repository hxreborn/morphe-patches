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
package app.hxreborn.extension.protonvpn.navigationbar;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.proton.PatchesTheme;
import app.hxreborn.extension.shared.Dimensions;
import app.hxreborn.extension.shared.glass.LabelsSetting;
import app.hxreborn.extension.shared.glass.TabRowFactory;

final class NavigationTabRow implements TabRowFactory {

    static final int ICON_ID = View.generateViewId();

    static final int LABEL_ID = View.generateViewId();

    private static final int BAR_HEIGHT_DP = 64;

    private static final int ITEM_VERTICAL_PADDING_DP = 8;

    private static final int ICON_DP = 24;

    private static final int LABEL_GAP_DP = 4;

    private static final int LABEL_SIDE_MARGIN_DP = 4;

    private static final int LABEL_SP = 12;

    private static final int DOT_DP = 7;

    private static final int DOT_BORDER_DP = 2;

    private static final int RESOURCES_PER_TAB = 3;

    private static final int SELECTED_ICON_OFFSET = 1;

    private static final int LABEL_OFFSET = 2;

    private static final int FALLBACK_ACCENT = 0xFF8A6EFF;

    private static final int FALLBACK_DOT = 0xFFF5385A;

    private final TabSelection selection;

    private BottomTabs tabs;

    private LinearLayout row;

    NavigationTabRow(BottomTabs tabs, TabSelection selection) {
        this.tabs = tabs;
        this.selection = selection;
    }

    @Override
    public View createRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        fill(row);
        return row;
    }

    void fill(LinearLayout row) {
        this.row = row;
        row.setBackground(new ColorDrawable(PatchesTheme.backgroundSecondary(row.getContext())));
        addItems();
    }

    void show(BottomTabs tabs) {
        if (tabs.equals(this.tabs)) {
            return;
        }
        final boolean sameTabs = tabs.tabs().equals(this.tabs.tabs());
        this.tabs = tabs;
        if (this.row == null) {
            return;
        }
        if (!sameTabs) {
            this.row.removeAllViews();
            addItems();
            return;
        }
        for (int index = 0; index < this.row.getChildCount(); index++) {
            bindItem(this.row.getChildAt(index), tabs.tabs().get(index));
        }
    }

    private void select(VpnTab tab) {
        if (this.selection != null) {
            this.selection.select(tab);
        } else {
            show(this.tabs.select(tab));
        }
    }

    int barHeight(Context context) {
        final int base = Dimensions.dp(context, BAR_HEIGHT_DP);
        final View label = (this.row == null) ? null : this.row.findViewById(LABEL_ID);
        if (label == null || !LabelsSetting.isShown(context)) {
            return base;
        }
        final int stack = Dimensions.dp(context, 2 * ITEM_VERTICAL_PADDING_DP + ICON_DP + LABEL_GAP_DP)
                + label.getMeasuredHeight();
        return Math.max(base, stack);
    }

    private void addItems() {
        for (VpnTab tab : this.tabs.tabs()) {
            View item = createItem(this.row.getContext(), tab);
            bindItem(item, tab);
            this.row.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
    }

    private View createItem(Context context, VpnTab tab) {
        FrameLayout item = new FrameLayout(context);
        int padding = Dimensions.dp(context, ITEM_VERTICAL_PADDING_DP);
        item.setPadding(0, padding, 0, padding);
        item.setOnClickListener((view) -> select(tab));

        TextView label = new TextView(context);
        label.setId(LABEL_ID);
        label.setText(context.getString(resource(tab, LABEL_OFFSET)));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SP);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER);
        label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int unspecified = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        label.measure(unspecified, unspecified);
        int iconStep = Dimensions.dp(context, ICON_DP) + Dimensions.dp(context, LABEL_GAP_DP);

        FrameLayout slot = new FrameLayout(context);
        ImageView icon = new ImageView(context);
        icon.setId(ICON_ID);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        slot.addView(icon,
                new FrameLayout.LayoutParams(Dimensions.dp(context, ICON_DP), Dimensions.dp(context, ICON_DP)));
        slot.addView(createDot(context), dotParams(context));
        FrameLayout.LayoutParams slotParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        slotParams.topMargin = -(label.getMeasuredHeight() + Dimensions.dp(context, LABEL_GAP_DP)) / 2;
        item.addView(slot, slotParams);

        FrameLayout.LayoutParams labelParams = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        labelParams.topMargin = iconStep / 2;
        labelParams.leftMargin = Dimensions.dp(context, LABEL_SIDE_MARGIN_DP);
        labelParams.rightMargin = Dimensions.dp(context, LABEL_SIDE_MARGIN_DP);
        item.addView(label, labelParams);
        item.setContentDescription(label.getText());
        return item;
    }

    private void bindItem(View item, VpnTab tab) {
        Context context = item.getContext();
        boolean selected = this.tabs.isSelected(tab);
        int color = selected ? PatchesTheme.resolveColorAttribute(context, accentAttribute(), FALLBACK_ACCENT)
                : PatchesTheme.textWeak(context);
        item.setSelected(selected);
        ImageView icon = item.findViewById(ICON_ID);
        Drawable drawable = context.getDrawable(resource(tab, selected ? SELECTED_ICON_OFFSET : 0));
        if (drawable != null) {
            drawable = drawable.mutate();
            drawable.setTint(color);
        }
        icon.setImageDrawable(drawable);
        ((TextView) item.findViewById(LABEL_ID)).setTextColor(color);
        ViewGroup slot = (ViewGroup) icon.getParent();
        slot.getChildAt(1).setVisibility(this.tabs.hasDot(tab) ? View.VISIBLE : View.GONE);
    }

    private static View createDot(Context context) {
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(PatchesTheme.resolveColorAttribute(context, dotAttribute(), FALLBACK_DOT));
        dot.setStroke(Dimensions.dp(context, DOT_BORDER_DP), PatchesTheme.backgroundSecondary(context));
        View view = new View(context);
        view.setBackground(dot);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    private static FrameLayout.LayoutParams dotParams(Context context) {
        int size = Dimensions.dp(context, DOT_DP + 2 * DOT_BORDER_DP);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.END);
        params.topMargin = -Dimensions.dp(context, DOT_BORDER_DP);
        params.rightMargin = -Dimensions.dp(context, DOT_BORDER_DP);
        return params;
    }

    private static int resource(VpnTab tab, int offset) {
        return resourceIds()[tab.ordinal() * RESOURCES_PER_TAB + offset];
    }

    private static int[] resourceIds() {
        return new int[0];
    }

    private static int accentAttribute() {
        return 0;
    }

    private static int dotAttribute() {
        return 0;
    }

}
