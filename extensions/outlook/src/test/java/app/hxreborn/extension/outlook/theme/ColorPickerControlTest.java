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
package app.hxreborn.extension.outlook.theme;

import android.content.Context;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ColorPickerControlTest {

    private static final float HUE = 120f;

    private static final float SATURATION = 0.5f;

    private static final float BRIGHTNESS = 0.5f;

    private static final float DELTA = 0.01f;

    private int changes;

    @Test
    public void scrollForwardBrightensAndReportsTheChange() {
        // given
        HsvColor color = color(BRIGHTNESS);
        BrightnessSlider slider = slider(color);

        // when
        boolean handled = slider.performAccessibilityAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, null);

        // then
        assertTrue(handled);
        assertTrue(slider.isFocusable());
        assertEquals(0.55f, color.value(), DELTA);
        assertEquals(1, this.changes);
    }

    @Test
    public void scrollForwardAtFullBrightnessIsRefused() {
        // given
        BrightnessSlider slider = slider(color(1f));

        // when
        boolean handled = slider.performAccessibilityAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, null);

        // then
        assertFalse(handled);
        assertEquals(0, this.changes);
    }

    @Test
    public void arrowKeysTurnTheHueAndChangeTheSaturation() {
        // given
        HsvColor color = color(BRIGHTNESS);
        Context context = RuntimeEnvironment.getApplication();
        HueSaturationWheel wheel = new HueSaturationWheel(context, color, new PickerThumb(1, 1), () -> this.changes++);

        // when
        wheel.onKeyDown(KeyEvent.KEYCODE_DPAD_RIGHT, new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT));
        wheel.onKeyDown(KeyEvent.KEYCODE_DPAD_UP, new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP));

        // then
        assertEquals(135f, color.hue(), DELTA);
        assertEquals(0.6f, color.saturation(), DELTA);
        assertEquals(2, this.changes);
    }

    private BrightnessSlider slider(HsvColor color) {
        return new BrightnessSlider(RuntimeEnvironment.getApplication(), color, new PickerThumb(1, 1),
                () -> this.changes++);
    }

    private static HsvColor color(float brightness) {
        HsvColor color = new HsvColor();
        color.setHueAndSaturation(HUE, SATURATION);
        color.setValue(brightness);
        return color;
    }

}
