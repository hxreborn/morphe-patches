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
import android.widget.LinearLayout;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 }, manifest = Config.NONE)
public final class SettingsRowsTest {

    private static final int TEXT_COLOR = android.R.color.black;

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

}
