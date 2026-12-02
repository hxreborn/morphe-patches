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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.Arrays;
import java.util.Collections;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 }, manifest = Config.NONE)
public final class SettingsRowsTest {

    private static final String TITLE = "Applied feature";

    private static final String DESCRIPTION = "Explains the selected feature. Includes its full caveat on another line. Needs no shortened text.";

    private static final float EXPANDED_ROTATION = 180f;

    private static final int CHEVRON_ICON = android.R.drawable.arrow_down_float;

    private static final int TEXT_COLOR = android.R.color.black;

    @Test
    public void expandDescriptionWithAccessibleState() {
        LinearLayout row = expandableRow(DESCRIPTION);
        TextView details = (TextView) labels(row).getChildAt(1);
        Assert.assertEquals(TITLE, ((TextView) labels(row).getChildAt(0)).getText().toString());
        ImageView chevron = chevron(row);
        Assert.assertEquals(View.GONE, details.getVisibility());
        Assert.assertEquals(0f, chevron.getRotation(), 0f);
        Assert.assertEquals(TITLE + ". Collapsed.", row.getContentDescription());

        row.performClick();

        Assert.assertEquals(View.VISIBLE, details.getVisibility());
        Assert.assertEquals(DESCRIPTION, details.getText().toString());
        Assert.assertNull(details.getEllipsize());
        Assert.assertEquals(EXPANDED_ROTATION, chevron.getRotation(), 0f);
        Assert.assertEquals(TITLE + ". Expanded. " + DESCRIPTION, row.getContentDescription());
    }

    @Test
    public void collapseDescriptionWithAccessibleState() {
        LinearLayout row = expandableRow(DESCRIPTION);
        row.performClick();

        row.performClick();

        Assert.assertEquals(View.GONE, labels(row).getChildAt(1).getVisibility());
        Assert.assertEquals(0f, chevron(row).getRotation(), 0f);
        Assert.assertEquals(TITLE + ". Collapsed.", row.getContentDescription());
    }

    @Test
    public void omitExpansionWhenDescriptionIsMissing() {
        for (String description : new String[] { null, "" }) {
            LinearLayout row = expandableRow(description);
            Assert.assertFalse(row.isClickable());
            Assert.assertFalse(row.performClick());
            Assert.assertEquals(View.GONE, chevron(row).getVisibility());
            Assert.assertEquals(TITLE, row.getContentDescription());
        }
    }

    @Test
    public void addAboutSectionGroupsTheAboutRowsInOneCard() {
        SettingsRows rows = rows();
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout column = new LinearLayout(context);
        View first = new View(context);
        View second = new View(context);

        rows.addAboutSection(column, Arrays.asList(first, second));

        Assert.assertEquals(1, column.getChildCount());
        LinearLayout card = (LinearLayout) column.getChildAt(0);
        Assert.assertSame(first, card.getChildAt(0));
        Assert.assertSame(second, card.getChildAt(1));
        Assert.assertTrue(((LinearLayout.LayoutParams) card.getLayoutParams()).topMargin > 0);
    }

    @Test
    public void addAboutSectionAddsNothingWithoutAboutRows() {
        LinearLayout column = new LinearLayout(RuntimeEnvironment.getApplication());

        rows().addAboutSection(column, Collections.emptyList());

        Assert.assertEquals(0, column.getChildCount());
    }

    private static LinearLayout expandableRow(String description) {
        SettingsRows rows = rows();
        LinearLayout card = rows.card();
        rows.expandableRow(card, TITLE, description, CHEVRON_ICON);
        return (LinearLayout) card.getChildAt(0);
    }

    private static SettingsRows rows() {
        Context context = RuntimeEnvironment.getApplication();
        SettingsStyle style = new SettingsStyle(context, false, TEXT_COLOR, TEXT_COLOR, TEXT_COLOR, TEXT_COLOR,
                TEXT_COLOR) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
        return new SettingsRows(context, style) {
        };
    }

    private static LinearLayout labels(LinearLayout row) {
        return (LinearLayout) row.getChildAt(row.getChildCount() - 2);
    }

    private static ImageView chevron(LinearLayout row) {
        return (ImageView) row.getChildAt(row.getChildCount() - 1);
    }

}