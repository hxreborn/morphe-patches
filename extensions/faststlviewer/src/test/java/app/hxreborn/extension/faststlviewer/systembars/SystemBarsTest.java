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
package app.hxreborn.extension.faststlviewer.systembars;

import android.app.Activity;
import android.graphics.Insets;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
public class SystemBarsTest {

    private static final int STATUS_BAR_PX = 98;

    private static final int NAVIGATION_BAR_PX = 168;

    private Activity activity;

    @Before
    public void createActivity() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.activity.setContentView(new View(this.activity));
    }

    @Test
    public void keepsTheBarsByDefault() {
        Assert.assertTrue(SystemBars.keepVisible(this.activity));
        Assert.assertFalse(SystemBars.isFullScreen(this.activity));
    }

    @Test
    public void leavesTheBarsToTheAppInFullScreen() {
        Assert.assertTrue(SystemBars.toggleFullScreen(this.activity));

        Assert.assertFalse(SystemBars.keepVisible(this.activity));
    }

    @Test
    public void keepsTheBarsAgainAfterFullScreen() {
        SystemBars.toggleFullScreen(this.activity);
        SystemBars.toggleFullScreen(this.activity);

        Assert.assertTrue(SystemBars.keepVisible(this.activity));
    }

    @Test
    public void placesTheContentBelowTheStatusBar() {
        SystemBars.keepVisible(this.activity);

        dispatchBars(STATUS_BAR_PX);

        Assert.assertEquals(STATUS_BAR_PX, contentTopMargin());
    }

    @Test
    public void fillsTheScreenOnceTheStatusBarIsHidden() {
        SystemBars.keepVisible(this.activity);
        dispatchBars(STATUS_BAR_PX);

        dispatchBars(0);

        Assert.assertEquals(0, contentTopMargin());
    }

    @Test
    public void handsOnlyTheNavigationBarToTheControls() {
        SystemBars.keepVisible(this.activity);

        WindowInsets remaining = dispatchBars(STATUS_BAR_PX);

        Assert.assertEquals(Insets.of(0, 0, 0, NAVIGATION_BAR_PX), remaining.getInsets(WindowInsets.Type.systemBars()));
    }

    @Test
    @Config(sdk = 28)
    @SuppressWarnings("deprecation")
    public void clearsTheHidingFlagsBeforeAndroidEleven() {
        View decorView = this.activity.getWindow().getDecorView();
        decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        SystemBars.keepVisible(this.activity);

        Assert.assertEquals(View.SYSTEM_UI_FLAG_LAYOUT_STABLE, decorView.getSystemUiVisibility());
    }

    private WindowInsets dispatchBars(int statusBarHeight) {
        WindowInsets insets = new WindowInsets.Builder()
            .setInsets(WindowInsets.Type.statusBars(), Insets.of(0, statusBarHeight, 0, 0))
            .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, NAVIGATION_BAR_PX))
            .build();
        return content().dispatchApplyWindowInsets(insets);
    }

    private int contentTopMargin() {
        return ((ViewGroup.MarginLayoutParams) content().getLayoutParams()).topMargin;
    }

    private View content() {
        return this.activity.findViewById(android.R.id.content);
    }

}
