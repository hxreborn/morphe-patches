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
package app.hxreborn.extension.netanalyzer.tooloptions;

import java.util.ArrayList;
import java.util.List;

import android.graphics.Insets;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.netanalyzer.ui.HostScreenActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ToolOptionsActivityTest {

    private static final int SLIDER_WIDTH_PX = 400;

    private static final int SLIDER_HEIGHT_PX = 44;

    private static final int KEYBOARD_PX = 600;

    private static final int NAVIGATION_PX = 48;

    private ActivityController<ToolOptionsActivity> controller;

    @Before
    public void openScreen() {
        this.controller = Robolectric.buildActivity(ToolOptionsActivity.class).setup();
    }

    @After
    public void clearPreferences() {
        this.controller.close();
        ToolOptions.preferences(RuntimeEnvironment.getApplication()).edit().clear().commit();
    }

    @Test
    public void verticalSwipeOnASliderKeepsItsValue() {
        MaterialSlider slider = slider();
        int before = ToolOptions.preferences(slider.getContext()).getInt(ToolOptions.PING_DELAY, 0);

        touch(slider, MotionEvent.ACTION_DOWN, SLIDER_WIDTH_PX, 0);
        touch(slider, MotionEvent.ACTION_MOVE, SLIDER_WIDTH_PX, SLIDER_WIDTH_PX);
        touch(slider, MotionEvent.ACTION_CANCEL, SLIDER_WIDTH_PX, SLIDER_WIDTH_PX);

        Assert.assertEquals(before, ToolOptions.preferences(slider.getContext()).getInt(ToolOptions.PING_DELAY, 0));
    }

    @Test
    public void tapOnASliderAppliesOnRelease() {
        MaterialSlider slider = slider();

        touch(slider, MotionEvent.ACTION_DOWN, SLIDER_WIDTH_PX, 0);
        touch(slider, MotionEvent.ACTION_UP, SLIDER_WIDTH_PX, 0);

        Assert.assertEquals(120000, ToolOptions.preferences(slider.getContext()).getInt(ToolOptions.PING_DELAY, 0));
    }

    @Test
    public void accessibilityScrollMovesASlider() {
        MaterialSlider slider = slider();

        Assert.assertTrue(slider.performAccessibilityAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, null));

        Assert.assertEquals(2000, ToolOptions.preferences(slider.getContext()).getInt(ToolOptions.PING_DELAY, 0));
        Assert.assertEquals("Probe delay. 2.0 s", String.valueOf(slider.getContentDescription()));
    }

    @Test
    public void switchRowCarriesTheSwitchState() {
        View row = (View) text("Audible").getParent().getParent();
        AccessibilityNodeInfo info = row.createAccessibilityNodeInfo();

        Assert.assertTrue(info.isCheckable());
        Assert.assertFalse(info.isChecked());
    }

    @Test
    public void onlyTheChosenSegmentIsSelected() {
        Assert.assertTrue(text("ICMP").isSelected());
        Assert.assertFalse(text("UDP").isSelected());
    }

    @Test
    public void outOfRangeNumberShowsTheAllowedRange() {
        EditText field = views(EditText.class).get(0);

        field.setText("5000");
        Assert.assertEquals("0-1500", String.valueOf(field.getError()));

        field.setText("100");
        Assert.assertNull(field.getError());
    }

    @Test
    public void keyboardShrinksTheScreen() {
        LinearLayout root = new LinearLayout(this.controller.get());
        View content = new View(this.controller.get());
        root.addView(content);
        HostScreenActivity.padForSystemBars(root);

        root.dispatchApplyWindowInsets(new WindowInsets.Builder()
            .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, NAVIGATION_PX))
            .setInsets(WindowInsets.Type.ime(), Insets.of(0, 0, 0, KEYBOARD_PX))
            .build());

        Assert.assertEquals(KEYBOARD_PX, root.getPaddingBottom());
        Assert.assertEquals(0, content.getPaddingBottom());
    }

    private MaterialSlider slider() {
        MaterialSlider slider = views(MaterialSlider.class).get(0);
        slider.layout(0, 0, SLIDER_WIDTH_PX, SLIDER_HEIGHT_PX);
        return slider;
    }

    private static void touch(View view, int action, float x, float y) {
        long now = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(now, now, action, x, y, 0);
        view.onTouchEvent(event);
        event.recycle();
    }

    private TextView text(String value) {
        for (TextView view : views(TextView.class)) {
            if (value.contentEquals(view.getText())) {
                return view;
            }
        }
        throw new AssertionError("No text " + value);
    }

    private <T extends View> List<T> views(Class<T> type) {
        List<T> found = new ArrayList<>();
        collect(this.controller.get().getWindow().getDecorView(), type, found);
        return found;
    }

    private static <T extends View> void collect(View view, Class<T> type, List<T> found) {
        if (type.isInstance(view)) {
            found.add(type.cast(view));
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collect(group.getChildAt(i), type, found);
            }
        }
    }

}
