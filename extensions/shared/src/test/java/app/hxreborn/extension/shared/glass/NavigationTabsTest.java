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
package app.hxreborn.extension.shared.glass;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class NavigationTabsTest {

    private static final int ICON_ID = 0x01020006;

    private static final int LABEL_ID = 0x01020014;

    private static final int HOST_TOP_MARGIN_PX = 10;

    private static final int CHECKED_TOP_MARGIN_PX = 20;

    private static final String[] TITLES = { "Watchlist", "Chart" };

    private static final float LARGE_FONT_SCALE = 2f;

    private static final int LABEL_TEXT_SP = 12;

    private static final int TAB_WIDTH_PX = 200;

    private static final int TAB_HEIGHT_PX = 132;

    private static final int ICON_HEIGHT_PX = 36;

    private static final int LABEL_HEIGHT_SP = 16;

    @Test
    public void hiddenLabelKeepsTabName() {
        LinearLayout row = tabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        tabs.refresh(row);
        tabs.showLabels(LabelsMode.NONE);
        Assert.assertEquals(TITLES[1], String.valueOf(row.getChildAt(1).getContentDescription()));
    }

    @Test
    public void unselectedTabsKeepHostOpacity() {
        LinearLayout row = tabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        tabs.refresh(row);
        tabs.showLabels(LabelsMode.ALWAYS);
        Assert.assertEquals(1f, row.getChildAt(1).getAlpha(), 0f);
    }

    @Test
    public void labelShownAgainByHostIsHiddenAgain() {
        LinearLayout row = tabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        tabs.refresh(row);
        tabs.showLabels(LabelsMode.NONE);
        View label = row.getChildAt(0).findViewById(LABEL_ID);
        label.setVisibility(View.VISIBLE);
        tabs.refresh(row);
        tabs.showLabels(LabelsMode.NONE);
        Assert.assertEquals(View.GONE, label.getVisibility());
    }

    @Test
    public void shownLabelsKeepHostIconMargin() {
        LinearLayout row = tabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        tabs.refresh(row);
        tabs.showLabels(LabelsMode.ALWAYS);
        View icon = row.getChildAt(1).findViewById(ICON_ID);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) icon.getLayoutParams();
        params.topMargin = CHECKED_TOP_MARGIN_PX;
        icon.setLayoutParams(params);
        tabs.refresh(row);
        tabs.showLabels(LabelsMode.ALWAYS);
        Assert.assertEquals(CHECKED_TOP_MARGIN_PX, ((FrameLayout.LayoutParams) icon.getLayoutParams()).topMargin);
    }

    @Test
    public void shownLabelsRestoreCenteredIcon() {
        LinearLayout row = tabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        tabs.refresh(row);
        tabs.showLabels(LabelsMode.NONE);
        tabs.refresh(row);
        tabs.showLabels(LabelsMode.ALWAYS);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) row.getChildAt(0)
            .findViewById(ICON_ID)
            .getLayoutParams();
        Assert.assertEquals(HOST_TOP_MARGIN_PX, params.topMargin);
        Assert.assertEquals(Gravity.TOP, params.gravity);
    }

    @Test
    public void fixedHeightLabelShrinksWithText() {
        RuntimeEnvironment.setFontScale(LARGE_FONT_SCALE);
        LinearLayout row = fixedLabelTabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        TextView label = row.getChildAt(0).findViewById(LABEL_ID);
        float textSize = label.getTextSize();
        int labelHeight = label.getLayoutParams().height;
        tabs.refresh(row);
        tabs.showLabels(LabelsMode.ALWAYS);
        Assert.assertTrue(label.getTextSize() < textSize);
        Assert.assertEquals(labelHeight * label.getTextSize() / textSize, label.getLayoutParams().height, 1f);
    }

    private static LinearLayout fixedLabelTabRow() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout row = new LinearLayout(context);
        int labelHeight = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, LABEL_HEIGHT_SP,
                context.getResources().getDisplayMetrics()));
        for (String title : TITLES) {
            FrameLayout tab = new FrameLayout(context);
            View icon = new View(context);
            icon.setId(ICON_ID);
            tab.addView(icon, new FrameLayout.LayoutParams(TAB_WIDTH_PX, ICON_HEIGHT_PX, Gravity.TOP));
            TextView label = new TextView(context);
            label.setId(LABEL_ID);
            label.setText(title);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_TEXT_SP);
            tab.addView(label, new FrameLayout.LayoutParams(TAB_WIDTH_PX, labelHeight, Gravity.BOTTOM));
            tab.setOnClickListener((view) -> {
            });
            row.addView(tab, new LinearLayout.LayoutParams(TAB_WIDTH_PX, TAB_HEIGHT_PX));
        }
        row.measure(View.MeasureSpec.makeMeasureSpec(TAB_WIDTH_PX * TITLES.length, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(TAB_HEIGHT_PX, View.MeasureSpec.EXACTLY));
        row.layout(0, 0, TAB_WIDTH_PX * TITLES.length, TAB_HEIGHT_PX);
        return row;
    }

    private static LinearLayout tabRow() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout row = new LinearLayout(context);
        for (String title : TITLES) {
            FrameLayout tab = new FrameLayout(context);
            View icon = new View(context);
            icon.setId(ICON_ID);
            FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(1, 1, Gravity.TOP);
            iconParams.topMargin = HOST_TOP_MARGIN_PX;
            tab.addView(icon, iconParams);
            TextView label = new TextView(context);
            label.setId(LABEL_ID);
            label.setText(title);
            tab.addView(label);
            tab.setOnClickListener((view) -> {
            });
            row.addView(tab);
        }
        row.getChildAt(0).setSelected(true);
        return row;
    }

}
