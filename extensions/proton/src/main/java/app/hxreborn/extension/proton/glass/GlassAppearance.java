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
package app.hxreborn.extension.proton.glass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import app.hxreborn.extension.proton.PatchesTheme;

public final class GlassAppearance {

    private static final int SHADOW_LAYERS = 3;

    private static final float SHADOW_STEP_DP = 1f;

    private static final float RIM_WIDTH_DP = 1.5f;

    private static final float BEVEL_WIDTH_DP = 1f;

    private static final float DARK_SHADOW_ALPHA = 0.10f;

    private static final float LIGHT_SHADOW_ALPHA = 0.05f;

    private static final float DARK_SHEEN_ALPHA = 0.10f;

    private static final float LIGHT_SHEEN_ALPHA = 0.35f;

    private static final float DARK_RIM_END_ALPHA = 0.50f;

    private static final float DARK_RIM_MIDDLE_ALPHA = 0.12f;

    private static final float LIGHT_RIM_END_ALPHA = 0.95f;

    private static final float LIGHT_RIM_MIDDLE_ALPHA = 0.50f;

    private static final float DARK_STROKE_TOP_ALPHA = 0.30f;

    private static final float DARK_STROKE_BOTTOM_ALPHA = 0.06f;

    private static final float LIGHT_STROKE_TOP_ALPHA = 0.95f;

    private static final float LIGHT_STROKE_BOTTOM_ALPHA = 0.07f;

    private static final float DARK_BEVEL_ALPHA = 0.35f;

    private static final float LIGHT_BEVEL_ALPHA = 0.08f;

    private static final float HALF = 0.5f;

    private static final float GLASS_TINT_ALPHA = 0.38f;

    private static final float BLUR_TINT_ALPHA = 0.55f;

    private static final int OPAQUE = 255;

    private static final int RGB_MASK = 0x00ffffff;

    private static final int ALPHA_SHIFT = 24;

    private final float density;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF bounds = new RectF();

    private final Path outline = new Path();

    public GlassAppearance(float density) {
        this.density = density;
    }

    Path outline(float width, float height, float radius) {
        this.outline.rewind();
        this.outline.addRoundRect(0f, 0f, width, height, radius, radius, Path.Direction.CW);
        return this.outline;
    }

    void drawShadow(Canvas canvas, float width, float height, float radius, boolean dark, float alpha) {
        final float step = SHADOW_STEP_DP * this.density;
        final int base = Math.round((dark ? DARK_SHADOW_ALPHA : LIGHT_SHADOW_ALPHA) * alpha * OPAQUE);
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.FILL);
        for (int layer = SHADOW_LAYERS; layer >= 1; layer--) {
            final float outset = layer * HALF * step;
            this.bounds.set(-outset, -outset + layer * step, width + outset, height + outset + layer * step);
            this.paint.setColor(Color.BLACK);
            this.paint.setAlpha(base / layer);
            final float corner = Math.min(radius + outset, this.bounds.height() * HALF);
            canvas.drawRoundRect(this.bounds, corner, corner, this.paint);
        }
    }

    public void drawGlass(Canvas canvas, float width, float height, float radius, int tint, boolean highlights,
            boolean translucent, float alpha) {
        final float tintAlpha = translucent ? (highlights ? GLASS_TINT_ALPHA : BLUR_TINT_ALPHA) : 1f;
        drawTint(canvas, width, height, radius, tint, tintAlpha * alpha);
        if (highlights && translucent) {
            drawHighlights(canvas, width, height, radius, PatchesTheme.isDark(tint), alpha);
        }
    }

    private void drawTint(Canvas canvas, float width, float height, float radius, int color, float alpha) {
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(color);
        this.paint.setAlpha(Math.round(Color.alpha(color) * alpha));
        canvas.drawRoundRect(0f, 0f, width, height, radius, radius, this.paint);
    }

    private void drawHighlights(Canvas canvas, float width, float height, float radius, boolean dark, float alpha) {
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(Color.WHITE);
        this.paint.setShader(new LinearGradient(0f, 0f, 0f, height,
                withAlpha(Color.WHITE, (dark ? DARK_SHEEN_ALPHA : LIGHT_SHEEN_ALPHA) * alpha), Color.TRANSPARENT,
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(0f, 0f, width, height, radius, radius, this.paint);

        final float rim = RIM_WIDTH_DP * this.density;
        final float bevel = BEVEL_WIDTH_DP * this.density;
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setShader(null);
        this.paint.setStrokeWidth(bevel);
        this.paint.setColor(withAlpha(Color.BLACK, (dark ? DARK_BEVEL_ALPHA : LIGHT_BEVEL_ALPHA) * alpha));
        final float bevelInset = rim + bevel * HALF;
        canvas.drawRoundRect(bevelInset, bevelInset, width - bevelInset, height - bevelInset,
                Math.max(0f, radius - bevelInset), Math.max(0f, radius - bevelInset), this.paint);

        this.paint.setStrokeWidth(rim);
        this.paint.setColor(Color.WHITE);
        final float rimInset = rim * HALF;
        final float rimRadius = Math.max(0f, radius - rimInset);
        final float end = Math.min(HALF, radius / width);
        final int rimEnd = withAlpha(Color.WHITE, (dark ? DARK_RIM_END_ALPHA : LIGHT_RIM_END_ALPHA) * alpha);
        final int rimMiddle = withAlpha(Color.WHITE, (dark ? DARK_RIM_MIDDLE_ALPHA : LIGHT_RIM_MIDDLE_ALPHA) * alpha);
        this.paint.setShader(new LinearGradient(0f, 0f, width, 0f, new int[] { rimEnd, rimMiddle, rimMiddle, rimEnd },
                new float[] { 0f, end, 1f - end, 1f }, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rimInset, rimInset, width - rimInset, height - rimInset, rimRadius, rimRadius, this.paint);
        final int strokeTop = withAlpha(Color.WHITE, (dark ? DARK_STROKE_TOP_ALPHA : LIGHT_STROKE_TOP_ALPHA) * alpha);
        final int strokeBottom = dark ? withAlpha(Color.WHITE, DARK_STROKE_BOTTOM_ALPHA * alpha)
                : withAlpha(Color.BLACK, LIGHT_STROKE_BOTTOM_ALPHA * alpha);
        this.paint.setShader(new LinearGradient(0f, 0f, 0f, height, strokeTop, strokeBottom, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rimInset, rimInset, width - rimInset, height - rimInset, rimRadius, rimRadius, this.paint);
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.FILL);
    }

    private static int withAlpha(int color, float alpha) {
        return (color & RGB_MASK) | (Math.round(Math.max(0f, Math.min(1f, alpha)) * OPAQUE) << ALPHA_SHIFT);
    }

}
