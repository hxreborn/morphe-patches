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

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;
import android.os.Build;

import app.hxreborn.extension.shared.dimensions.Dimensions;

final class TabLens {

    private static final int REFRACTION_HEIGHT_DP = 10;

    private static final int REFRACTION_AMOUNT_DP = 3;

    private static final int INNER_SHADOW_DP = 8;

    private static final float INNER_SHADOW_ALPHA = 0.15f;

    private static final float RIM_WIDTH_DP = 1f;

    private static final int DARK_RIM_STROKE = 0x40FFFFFF;

    private static final int LIGHT_RIM_STROKE = 0x24000000;

    private static final int RIM_GLINT = 0x52FFFFFF;

    private static final int DARK_FALLBACK_RIM_STROKE = 0x59FFFFFF;

    private static final int LIGHT_FALLBACK_RIM_STROKE = 0x33000000;

    private static final float RIM_LIGHT_X = 0.97f;

    private static final float RIM_LIGHT_Y = -0.26f;

    private static final float SEAM_OVERLAP_PX = 1f;

    private final LensLayer layer;

    private final GlassRim rim;

    private final float innerShadowRadius;

    private final int fallbackAlpha;

    private final Paint fallbackRim = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path shape = new Path();

    private final RectF inner = new RectF();

    private boolean recording;

    private int clipSave;

    TabLens(Context context, boolean dark) {
        final float rimWidth = Dimensions.dpExact(context, RIM_WIDTH_DP);
        this.innerShadowRadius = Dimensions.dpExact(context, INNER_SHADOW_DP);
        this.fallbackRim.setStyle(Paint.Style.STROKE);
        this.fallbackRim.setStrokeWidth(rimWidth);
        final int fallbackStroke = dark ? DARK_FALLBACK_RIM_STROKE : LIGHT_FALLBACK_RIM_STROKE;
        this.fallbackRim.setColor(fallbackStroke);
        this.fallbackAlpha = Color.alpha(fallbackStroke);
        if (GlassShaders.isSupported()) {
            this.layer = LensLayer.create(Dimensions.dpExact(context, REFRACTION_HEIGHT_DP),
                    Dimensions.dpExact(context, REFRACTION_AMOUNT_DP));
            this.rim = GlassRim.create(context, rimWidth, dark ? DARK_RIM_STROKE : LIGHT_RIM_STROKE, RIM_GLINT,
                    RIM_LIGHT_X, RIM_LIGHT_Y);
        } else {
            this.layer = null;
            this.rim = null;
        }
    }

    void clipOut(Canvas canvas, RectF bounds) {
        this.inner.set(bounds);
        this.inner.inset(SEAM_OVERLAP_PX, SEAM_OVERLAP_PX);
        setShape(this.inner);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            canvas.clipOutPath(this.shape);
        } else {
            canvas.clipPath(this.shape, Region.Op.DIFFERENCE);
        }
    }

    Canvas beginContent(Canvas canvas, RectF bounds) {
        this.recording = this.layer != null && canvas.isHardwareAccelerated();
        if (this.recording) {
            return this.layer.beginContent(bounds);
        }
        this.clipSave = canvas.save();
        setShape(bounds);
        canvas.clipPath(this.shape);
        return canvas;
    }

    void endContent(Canvas canvas, RectF bounds, float press) {
        if (!this.recording) {
            canvas.restoreToCount(this.clipSave);
            this.fallbackRim.setAlpha(Math.round(this.fallbackAlpha * press));
            final float radius = bounds.height() / 2f;
            canvas.drawRoundRect(bounds, radius, radius, this.fallbackRim);
            return;
        }
        this.layer.endContent();
        this.layer.draw(canvas, bounds, press);
        if (this.rim != null) {
            this.rim.setInnerShadow(INNER_SHADOW_ALPHA * press, this.innerShadowRadius * press);
            this.rim.draw(canvas, bounds, bounds.height() / 2f, press);
        }
    }

    private void setShape(RectF bounds) {
        final float radius = bounds.height() / 2f;
        this.shape.rewind();
        this.shape.addRoundRect(bounds, radius, radius, Path.Direction.CW);
    }

}
