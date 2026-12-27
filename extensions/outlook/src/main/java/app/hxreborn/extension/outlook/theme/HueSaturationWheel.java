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

import java.util.Locale;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityNodeInfo;

@SuppressLint("ViewConstructor")
final class HueSaturationWheel extends ColorPickerControl {

    private static final int[] HUES_CLOCKWISE = { Color.RED, Color.MAGENTA, Color.BLUE, Color.CYAN, Color.GREEN,
            Color.YELLOW, Color.RED };

    private static final float MIN_RADIUS = 1f;

    private static final float HUE_STEP_DEGREES = 15f;

    private static final float SATURATION_STEP = 0.1f;

    private static final int PERCENT = 100;

    private static final String DESCRIPTION_FORMAT = "Color wheel, hue %1$d degrees, saturation %2$d percent";

    private final HsvColor color;

    private final PickerThumb thumb;

    private final Paint wheelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float centerX;

    private float centerY;

    private float radius;

    HueSaturationWheel(Context context, HsvColor color, PickerThumb thumb, Runnable onChange) {
        super(context, onChange);
        this.color = color;
        this.thumb = thumb;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setContentDescription(valueDescription());
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        this.centerX = width / 2f;
        this.centerY = height / 2f;
        this.radius = Math.max(MIN_RADIUS, Math.min(width, height) / 2f - this.thumb.radius());
        Shader hues = new SweepGradient(this.centerX, this.centerY, HUES_CLOCKWISE, null);
        Shader whiteCenter = new RadialGradient(this.centerX, this.centerY, this.radius, Color.WHITE, Color.TRANSPARENT,
                Shader.TileMode.CLAMP);
        this.wheelPaint.setShader(new ComposeShader(hues, whiteCenter, PorterDuff.Mode.SRC_OVER));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawCircle(this.centerX, this.centerY, this.radius, this.wheelPaint);
        double angle = Math.toRadians(this.color.hue());
        float distance = this.color.saturation() * this.radius;
        this.thumb.draw(canvas, this.centerX + (float) Math.cos(angle) * distance,
                this.centerY - (float) Math.sin(angle) * distance);
    }

    @Override
    void pickAt(float x, float y) {
        float dx = x - this.centerX;
        float dy = this.centerY - y;
        this.color.setHueAndSaturation((float) Math.toDegrees(Math.atan2(dy, dx)),
                (float) Math.hypot(dx, dy) / this.radius);
    }

    @Override
    boolean step(int direction) {
        turnHue(direction);
        return true;
    }

    @Override
    boolean stepWithKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
                turnHue(-1);
                return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                turnHue(1);
                return true;
            case KeyEvent.KEYCODE_DPAD_UP:
                return saturate(SATURATION_STEP);
            case KeyEvent.KEYCODE_DPAD_DOWN:
                return saturate(-SATURATION_STEP);
            default:
                return false;
        }
    }

    @Override
    String valueDescription() {
        return String.format(Locale.ROOT, DESCRIPTION_FORMAT, Math.round(this.color.hue()),
                Math.round(this.color.saturation() * PERCENT));
    }

    private void turnHue(int direction) {
        this.color.setHueAndSaturation(this.color.hue() + direction * HUE_STEP_DEGREES, this.color.saturation());
    }

    private boolean saturate(float change) {
        float before = this.color.saturation();
        this.color.setHueAndSaturation(this.color.hue(), before + change);
        return this.color.saturation() != before;
    }

}
