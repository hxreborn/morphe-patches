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
package app.hxreborn.extension.outlook.actionbar;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("resource")
public final class TopActionBarTest {

    private LinearLayout column;

    private FrameLayout content;

    private View bottomBar;

    private View topBar;

    @Before
    public void openEmail() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.column = new LinearLayout(activity);
        this.column.addView(new View(activity));
        this.content = new FrameLayout(activity);
        this.bottomBar = new View(activity);
        this.topBar = new View(activity);
        this.content.addView(this.bottomBar);
        this.column.addView(this.content);
        activity.setContentView(this.column);
    }

    @Test
    public void topBarSitsRightAboveTheEmail() {
        TopActionBar.addAbove(this.column, this.content, this.topBar);

        assertEquals(1, this.column.indexOfChild(this.topBar));
        assertSame(this.content, this.column.getChildAt(2));
    }

    @Test
    public void topBarHidesAndReturnsWithTheBottomBar() {
        // given
        TopActionBar.addAbove(this.column, this.content, this.topBar);
        TopActionBar.followVisibility(this.content, this.bottomBar, this.topBar);

        // when
        this.bottomBar.setVisibility(View.GONE);
        ShadowLooper.idleMainLooper();

        // then
        assertEquals(View.GONE, this.topBar.getVisibility());

        // when
        this.bottomBar.setVisibility(View.VISIBLE);
        ShadowLooper.idleMainLooper();

        // then
        assertEquals(View.VISIBLE, this.topBar.getVisibility());
    }

}
