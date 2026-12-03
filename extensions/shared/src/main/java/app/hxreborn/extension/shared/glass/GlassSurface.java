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
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewOutlineProvider;

import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.nightmode.NightMode;

public final class GlassSurface extends ViewOutlineProvider {

    private static final int FALLBACK_TINT_ALPHA = 224;

    private static final int CORNER_RADIUS_DP = 50;

    private static final int SHADOW_RADIUS_DP = 10;

    private static final int DARK_SHADOW_COLOR = 0x33000000;

    private static final int LIGHT_SHADOW_COLOR = 0x14000000;

    private static final float EDGE_WIDTH_DP = 1f;

    private static final int DARK_EDGE_TOP = 0x40FFFFFF;

    private static final int DARK_EDGE_BOTTOM = 0x1FFFFFFF;

    private static final int LIGHT_EDGE_TOP = 0xB3FFFFFF;

    private static final int LIGHT_EDGE_BOTTOM = 0x14000000;

    private static final int DARK_INDICATOR_INK = 0x17FFFFFF;

    private static final int LIGHT_INDICATOR_INK = 0x17000000;

    private static final int OPAQUE_ALPHA = 0xFF000000;

    private final Context context;

    private final boolean dark;

    private final float maxRadius;

    private float edgeStrength = 1f;

    private final Path capsule = new Path();

    private final Path edge = new Path();

    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private GlassBackdrop backdrop;

    private Drawable tint;

    private int tintAlpha;

    private int backdropColor;

    private boolean blurRequested;

    private float blurRadius;

    private int width;

    private int height;

    public GlassSurface(Context context, int blurStrengthDp) {
        this.context = context;
        this.dark = NightMode.isActive(context);
        final float shadowRadius = Dimensions.dpExact(context, SHADOW_RADIUS_DP);
        final int shadowColor = this.dark ? DARK_SHADOW_COLOR : LIGHT_SHADOW_COLOR;
        this.shadowPaint.setColor(shadowColor);
        this.shadowPaint.setShadowLayer(shadowRadius, 0, 0, shadowColor);
        this.edgePaint.setStyle(Paint.Style.STROKE);
        this.edgePaint.setStrokeWidth(Dimensions.dpExact(context, EDGE_WIDTH_DP));
        this.maxRadius = Dimensions.dpExact(context, CORNER_RADIUS_DP);
        setBlurStrengthDp(blurStrengthDp);
    }

    public void setEdgeStrength(float edgeStrength) {
        this.edgeStrength = edgeStrength;
    }

    public void setBlurStrengthDp(int blurStrengthDp) {
        this.blurRequested = blurStrengthDp > 0;
        if (!GlassBackdrop.isSupported() || blurStrengthDp <= 0) {
            this.backdrop = null;
            return;
        }
        final float blurRadius = Dimensions.dpExact(this.context, blurStrengthDp);
        if (this.backdrop == null) {
            this.backdrop = new GlassBackdrop(blurRadius);
        } else if (blurRadius != this.blurRadius) {
            this.backdrop.setRadius(blurRadius);
        }
        this.blurRadius = blurRadius;
    }

    public void setTint(Drawable background) {
        this.tint = background.mutate();
        this.tint.setBounds(0, 0, this.width, this.height);
    }

    void resolveBackdropColor(View view) {
        this.backdropColor = windowColor(view) | OPAQUE_ALPHA;
    }

    boolean backdropNeedsRedraw(View source, View bar) {
        return this.backdrop != null && source != null && bar.isShown() && bar.getWindowVisibility() == View.VISIBLE
                && this.backdrop.needsRedraw(source, bar);
    }

    public void setTintAlpha(int tintAlpha) {
        this.tintAlpha = tintAlpha;
    }

    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
        final float radius = radius(height);
        this.capsule.reset();
        this.capsule.addRoundRect(0, 0, width, height, radius, radius, Path.Direction.CW);
        final float inset = this.edgePaint.getStrokeWidth() / 2f;
        this.edge.reset();
        this.edge.addRoundRect(inset, inset, width - inset, height - inset, radius - inset, radius - inset,
                Path.Direction.CW);
        this.edgePaint.setShader(
                new LinearGradient(0, inset, 0, height - inset, scaleAlpha(this.dark ? DARK_EDGE_TOP : LIGHT_EDGE_TOP),
                        scaleAlpha(this.dark ? DARK_EDGE_BOTTOM : LIGHT_EDGE_BOTTOM), Shader.TileMode.CLAMP));
        if (this.tint != null) {
            this.tint.setBounds(0, 0, width, height);
        }
    }

    boolean isDark() {
        return this.dark;
    }

    int indicatorInk() {
        return this.dark ? DARK_INDICATOR_INK : LIGHT_INDICATOR_INK;
    }

    @Override
    public void getOutline(View view, Outline outline) {
        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius(view.getHeight()));
    }

    public void drawBehind(Canvas canvas, View source, View bar) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            final int save = canvas.save();
            canvas.clipOutPath(this.capsule);
            canvas.drawPath(this.capsule, this.shadowPaint);
            canvas.restoreToCount(save);
        }
        final int save = canvas.save();
        canvas.clipPath(this.capsule);
        final boolean blurred = this.backdrop != null && source != null && canvas.isHardwareAccelerated()
                && GlassBackdrop.canBlur(source);
        if (blurred) {
            this.backdrop.draw(canvas, source, bar, this.backdropColor);
        }
        if (this.tint != null) {
            final boolean translucent = blurred || (GlassBackdrop.isSupported() && !this.blurRequested);
            this.tint.setAlpha(translucent ? this.tintAlpha : Math.max(this.tintAlpha, FALLBACK_TINT_ALPHA));
            this.tint.draw(canvas);
        }
        canvas.restoreToCount(save);
    }

    public void drawEdge(Canvas canvas) {
        canvas.drawPath(this.edge, this.edgePaint);
    }

    private int scaleAlpha(int color) {
        return Color.argb(Math.round(Color.alpha(color) * this.edgeStrength), Color.red(color), Color.green(color),
                Color.blue(color));
    }

    private int windowColor(View view) {
        final Drawable windowBackground = view.getRootView().getBackground();
        if (windowBackground instanceof ColorDrawable color) {
            return color.getColor();
        }
        final TypedArray attributes = this.context.obtainStyledAttributes(new int[] { android.R.attr.colorBackground });
        try {
            return attributes.getColor(0, this.dark ? Color.BLACK : Color.WHITE);
        } finally {
            attributes.recycle();
        }
    }

    private float radius(int height) {
        return Math.min(this.maxRadius, height / 2f);
    }

}
