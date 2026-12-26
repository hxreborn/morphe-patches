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
package app.hxreborn.extension.bereal.camera;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.os.Looper;
import android.view.View;

import app.hxreborn.extension.bereal.PatchSettings;
import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.morphe.extension.shared.Utils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class OnTimeToggleTest {

    private static final String VIEW_TAG = "hxreborn_on_time_toggle";

    private static final int TOUCH_TARGET_DP = 48;

    private final Object cameraViewModel = new Object();

    private final Object cameraRoute = new Object();

    @Before
    public void enableSetting() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        PatchSettings.REMOVE_LATE_FLAG.save(true);
    }

    @After
    public void restoreDefaults() {
        PatchSettings.REMOVE_LATE_FLAG.save(false);
    }

    @Test
    public void keepsTheToggleOnTheCameraScreenWhenAnotherScreenOpensOnTop() {
        // given
        final Activity camera = Robolectric.buildActivity(Activity.class).setup().get();
        final Activity dialog = Robolectric.buildActivity(Activity.class).setup().get();
        OnTimeToggle.cameraOpened(this.cameraViewModel, camera, this.cameraRoute);
        shadowOf(Looper.getMainLooper()).idle();

        // when
        OnTimeToggle.cameraOpened(this.cameraViewModel, dialog, null);
        shadowOf(Looper.getMainLooper()).idle();

        // then
        assertNotNull(camera.findViewById(android.R.id.content).findViewWithTag(VIEW_TAG));
        assertNull(dialog.findViewById(android.R.id.content).findViewWithTag(VIEW_TAG));
    }

    @Test
    public void givesTheToggleAFullTouchTarget() {
        // given
        final Activity camera = Robolectric.buildActivity(Activity.class).setup().get();

        // when
        OnTimeToggle.cameraOpened(this.cameraViewModel, camera, this.cameraRoute);
        shadowOf(Looper.getMainLooper()).idle();

        // then
        final View toggle = camera.findViewById(android.R.id.content).findViewWithTag(VIEW_TAG);
        assertEquals(Dimensions.dp(camera, TOUCH_TARGET_DP), toggle.getLayoutParams().height);
    }

    @Test
    public void opensNoToggleForACallWithoutTheCameraRoute() {
        // given
        final Activity dialog = Robolectric.buildActivity(Activity.class).setup().get();

        // when
        OnTimeToggle.cameraOpened(this.cameraViewModel, dialog, null);
        shadowOf(Looper.getMainLooper()).idle();

        // then
        assertNull(dialog.findViewById(android.R.id.content).findViewWithTag(VIEW_TAG));
    }

}
