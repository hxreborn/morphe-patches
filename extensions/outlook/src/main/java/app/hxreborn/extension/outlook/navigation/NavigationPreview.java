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
package app.hxreborn.extension.outlook.navigation;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.glass.GlassPreview;
import app.hxreborn.extension.shared.glass.TabRowFactory;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class NavigationPreview implements TabRowFactory {

    private static final int BAR_HEIGHT_DP = 64;

    private static final int ICON_DP = 24;

    private static final int LABEL_SP = 11;

    private static final int LABEL_TOP_MARGIN_DP = 2;

    private static final List<String> FALLBACK_TITLES = List.of("Mail", "Calendar", "Apps");

    private static final List<String> FALLBACK_ICONS = List.of("hx_outlook_ic_unread", "hx_outlook_ic_calendar",
            "hx_outlook_ic_apps");

    private static WeakReference<View> bottomBar = new WeakReference<>(null);

    private final List<PreviewTab> tabs;

    private final int selectedTab;

    private final SettingsStyle style;

    private NavigationPreview(List<PreviewTab> tabs, int selectedTab, SettingsStyle style) {
        this.tabs = tabs;
        this.selectedTab = selectedTab;
        this.style = style;
    }

    static void remember(View menu) {
        bottomBar = new WeakReference<>(menu);
    }

    public static GlassPreview create(Activity activity, SettingsStyle style) {
        List<PreviewTab> tabs = new ArrayList<>();
        int selected = collectLiveTabs(tabs);
        if (tabs.isEmpty()) {
            selected = 0;
            for (int index = 0; index < FALLBACK_TITLES.size(); index++) {
                tabs.add(new PreviewTab(FALLBACK_TITLES.get(index),
                        activity.getDrawable(style.iconResource(FALLBACK_ICONS.get(index)))));
            }
        }
        return new GlassPreview(activity, selected, new NavigationPreview(tabs, selected, style),
                Dimensions.dp(activity, BAR_HEIGHT_DP));
    }

    private static int iconId() {
        return 0;
    }

    private static int labelId() {
        return 0;
    }

    private static int collectLiveTabs(List<PreviewTab> tabs) {
        View menu = bottomBar.get();
        View row = (menu != null) ? menu.findViewById(FloatingNavigationBar.mainViewId()) : null;
        if (!(row instanceof ViewGroup group)) {
            return 0;
        }
        int selected = 0;
        for (int index = 0; index < group.getChildCount(); index++) {
            View item = group.getChildAt(index);
            if (item.getVisibility() != View.VISIBLE || !item.hasOnClickListeners()) {
                continue;
            }
            View label = item.findViewById(labelId());
            View icon = item.findViewById(iconId());
            if (label instanceof TextView text && icon instanceof ImageView image && image.getDrawable() != null) {
                if (item.isSelected()) {
                    selected = tabs.size();
                }
                tabs.add(new PreviewTab(text.getText(), copyOf(image.getDrawable(), item.getResources())));
            }
        }
        return selected;
    }

    private static Drawable copyOf(Drawable icon, Resources resources) {
        Drawable.ConstantState state = icon.getConstantState();
        return (state != null) ? state.newDrawable(resources) : icon;
    }

    @Override
    public View createRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setBackground(new ColorDrawable(this.style.cardSurface));
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        for (int index = 0; index < this.tabs.size(); index++) {
            View tab = createTab(context, this.tabs.get(index));
            tab.setSelected(index == this.selectedTab);
            tab.setOnClickListener((clicked) -> select(row, clicked));
            row.addView(tab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        return row;
    }

    private View createTab(Context context, PreviewTab tab) {
        LinearLayout item = new LinearLayout(context);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        ImageView icon = new ImageView(context);
        icon.setId(iconId());
        icon.setImageDrawable(tab.icon);
        icon.setImageTintList(ColorStateList.valueOf(this.style.primaryText));
        int size = Dimensions.dp(context, ICON_DP);
        item.addView(icon, new LinearLayout.LayoutParams(size, size));
        TextView label = new TextView(context);
        label.setId(labelId());
        label.setText(tab.title);
        label.setTextSize(LABEL_SP);
        label.setTextColor(this.style.primaryText);
        label.setSingleLine();
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.topMargin = Dimensions.dp(context, LABEL_TOP_MARGIN_DP);
        item.addView(label, labelParams);
        return item;
    }

    private static void select(ViewGroup row, View selected) {
        for (int index = 0; index < row.getChildCount(); index++) {
            View tab = row.getChildAt(index);
            tab.setSelected(tab == selected);
        }
    }

}
