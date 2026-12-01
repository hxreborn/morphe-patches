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

    @Test
    public void hiddenLabelKeepsTabName() {
        LinearLayout row = tabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        tabs.showSelection(LabelsMode.NONE, tabs.refresh(row));
        Assert.assertEquals(TITLES[1], String.valueOf(row.getChildAt(1).getContentDescription()));
    }

    @Test
    public void labelShownAgainByHostIsHiddenAgain() {
        LinearLayout row = tabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        tabs.showSelection(LabelsMode.NONE, tabs.refresh(row));
        View label = row.getChildAt(0).findViewById(LABEL_ID);
        label.setVisibility(View.VISIBLE);
        tabs.showSelection(LabelsMode.NONE, tabs.refresh(row));
        Assert.assertEquals(View.GONE, label.getVisibility());
    }

    @Test
    public void shownLabelsKeepHostIconMargin() {
        LinearLayout row = tabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        tabs.showSelection(LabelsMode.ALWAYS, tabs.refresh(row));
        View icon = row.getChildAt(1).findViewById(ICON_ID);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) icon.getLayoutParams();
        params.topMargin = CHECKED_TOP_MARGIN_PX;
        icon.setLayoutParams(params);
        tabs.showSelection(LabelsMode.ALWAYS, tabs.refresh(row));
        Assert.assertEquals(CHECKED_TOP_MARGIN_PX, ((FrameLayout.LayoutParams) icon.getLayoutParams()).topMargin);
    }

    @Test
    public void shownLabelsRestoreCenteredIcon() {
        LinearLayout row = tabRow();
        NavigationTabs tabs = new NavigationTabs(ICON_ID, LABEL_ID);
        tabs.showSelection(LabelsMode.NONE, tabs.refresh(row));
        tabs.showSelection(LabelsMode.ALWAYS, tabs.refresh(row));
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) row.getChildAt(0)
            .findViewById(ICON_ID)
            .getLayoutParams();
        Assert.assertEquals(HOST_TOP_MARGIN_PX, params.topMargin);
        Assert.assertEquals(Gravity.TOP, params.gravity);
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
