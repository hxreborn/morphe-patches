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
package app.hxreborn.extension.shared;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

@TargetApi(Build.VERSION_CODES.S)
public final class GlassBackdrop {

    private final Path outline = new Path();

    private final int[] sourcePosition = new int[2];

    private final int[] barPosition = new int[2];

    private final RenderNode blur = new RenderNode("navigation blur");

    public GlassBackdrop(float radius) {
        setRadius(radius);
    }

    public void setRadius(float radius) {
        this.blur.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
    }

    public void draw(Canvas canvas, View source, View bar) {
        final int width = bar.getWidth();
        final int height = bar.getHeight();
        source.getLocationOnScreen(this.sourcePosition);
        bar.getLocationOnScreen(this.barPosition);
        this.blur.setPosition(0, 0, width, height);
        final RecordingCanvas recording = this.blur.beginRecording(width, height);
        try {
            recording.translate(this.sourcePosition[0] - this.barPosition[0],
                    this.sourcePosition[1] - this.barPosition[1]);
            source.draw(recording);
        } finally {
            this.blur.endRecording();
        }
        this.outline.reset();
        this.outline.addRoundRect(0, 0, width, height, height / 2f, height / 2f, Path.Direction.CW);
        final int save = canvas.save();
        canvas.clipPath(this.outline);
        canvas.drawRenderNode(this.blur);
        canvas.restoreToCount(save);
    }

}
