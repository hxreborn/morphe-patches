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
package app.hxreborn.extension.bereal.location;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class MapPickerViewTest {

    private static final int SIZE_PX = 400;

    private static final float TAP_PX = 100f;

    @Test
    public void choosesASingleTapOnlyAfterADoubleTapIsRuledOut() {
        // given
        final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        final FrameLayout parent = new FrameLayout(activity);
        final MapPickerView map = new MapPickerView(activity);
        final List<Double> chosen = new ArrayList<>();
        parent.addView(map);
        map.layout(0, 0, SIZE_PX, SIZE_PX);
        map.setListener((latitude, longitude) -> chosen.add(latitude));

        // when
        final long downTime = SystemClock.uptimeMillis();
        map.onTouchEvent(MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, TAP_PX, TAP_PX, 0));
        map.onTouchEvent(MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_UP, TAP_PX, TAP_PX, 0));
        final int chosenOnLift = chosen.size();
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));

        // then
        assertEquals(0, chosenOnLift);
        assertEquals(1, chosen.size());
    }

}
