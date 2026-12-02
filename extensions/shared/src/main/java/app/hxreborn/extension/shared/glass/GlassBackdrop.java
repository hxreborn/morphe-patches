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
package app.hxreborn.extension.shared.glass;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

@TargetApi(Build.VERSION_CODES.S)
public final class GlassBackdrop {

    private final int[] sourcePosition = new int[2];

    private final int[] barPosition = new int[2];

    private final RenderNode blur = new RenderNode("navigation blur");

    private RenderEffect effect;

    private RenderEffect alternateEffect;

    public GlassBackdrop(float radius) {
        setRadius(radius);
    }

    public static boolean isSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    public static boolean canBlur(View source) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE || !(source instanceof ViewGroup group)
                || !holdsSurface(group);
    }

    public void setRadius(float radius) {
        this.effect = blurEffect(radius);
        this.alternateEffect = reusesFilteredSnapshot() ? blurEffect(radius) : null;
        this.blur.setRenderEffect(this.effect);
    }

    public void draw(Canvas canvas, View source, View bar, int backdropColor) {
        final int width = bar.getWidth();
        final int height = bar.getHeight();
        source.getLocationOnScreen(this.sourcePosition);
        bar.getLocationOnScreen(this.barPosition);
        this.blur.setPosition(0, 0, width, height);
        final RecordingCanvas recording = this.blur.beginRecording(width, height);
        try {
            final float scale = scaleOf(bar);
            recording.drawColor(backdropColor);
            recording.translate((this.sourcePosition[0] - this.barPosition[0]) / scale,
                    (this.sourcePosition[1] - this.barPosition[1]) / scale);
            source.draw(recording);
        } finally {
            this.blur.endRecording();
        }
        if (reusesFilteredSnapshot()) {
            swapEffect();
        }
        canvas.drawRenderNode(this.blur);
    }

    private static RenderEffect blurEffect(float radius) {
        return RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP);
    }

    private static boolean holdsSurface(ViewGroup group) {
        for (int index = 0; index < group.getChildCount(); index++) {
            final View child = group.getChildAt(index);
            if (child instanceof SurfaceView || child instanceof TextureView
                    || (child instanceof ViewGroup childGroup && holdsSurface(childGroup))) {
                return true;
            }
        }
        return false;
    }

    private static boolean reusesFilteredSnapshot() {
        return Build.VERSION.SDK_INT == Build.VERSION_CODES.S;
    }

    private void swapEffect() {
        final RenderEffect next = this.alternateEffect;
        this.alternateEffect = this.effect;
        this.effect = next;
        this.blur.setRenderEffect(next);
    }

    private static float scaleOf(View view) {
        float scale = 1f;
        View current = view;
        while (current != null) {
            scale *= current.getScaleX();
            current = (current.getParent() instanceof View parent) ? parent : null;
        }
        return scale;
    }

}
