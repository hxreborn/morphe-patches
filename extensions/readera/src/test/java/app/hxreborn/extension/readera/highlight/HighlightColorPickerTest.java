/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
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
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.readera.highlight;

import android.app.Activity;
import android.graphics.ColorFilter;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class HighlightColorPickerTest {

    private static final int BLUE = 4;

    @Test
    public void namesTheCollapsedButtonAfterTheCurrentColor() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout quoteGroup = new FrameLayout(activity);
        FrameLayout dictionaryGroup = new FrameLayout(activity);
        dictionaryGroup.addView(new View(activity));
        HighlightColorPicker picker = HighlightColorPicker.forQuotes(activity, quoteGroup, dictionaryGroup,
                new BlueHost());

        picker.show();

        ViewGroup root = (ViewGroup) quoteGroup.getChildAt(0);
        Assert.assertEquals("Highlight color, Blue", root.getChildAt(0).getContentDescription().toString());
    }

    private static final class BlueHost implements HighlightColorHost {

        @Override
        public int getHighlightColor() {
            return BLUE;
        }

        @Override
        public void setHighlightColor(int color) {
        }

        @Override
        public ColorFilter getHighlightColorFilter(int color) {
            return null;
        }

    }

}
