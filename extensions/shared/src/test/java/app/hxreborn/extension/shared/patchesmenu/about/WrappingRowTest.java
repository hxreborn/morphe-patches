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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class WrappingRowTest {

    private static final int GAP_PX = 10;

    private static final int CHILD_PX = 100;

    private static int orientationAt(int widthPx) {
        Activity activity = AboutFixtures.activity();
        WrappingRow row = new WrappingRow(activity, GAP_PX);
        for (int index = 0; index < 2; index++) {
            View child = new View(activity);
            child.setMinimumWidth(CHILD_PX);
            row.add(child);
        }
        row.measure(View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        return row.getOrientation();
    }

    @Test
    public void childrenThatFitStaySideBySide() {
        Assertions.assertThat(orientationAt(2 * CHILD_PX + GAP_PX)).isEqualTo(LinearLayout.HORIZONTAL);
    }

    @Test
    public void childrenThatDoNotFitAreStacked() {
        Assertions.assertThat(orientationAt(2 * CHILD_PX + GAP_PX - 1)).isEqualTo(LinearLayout.VERTICAL);
    }

}
