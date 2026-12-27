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
package app.hxreborn.extension.shared.glass;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewOutlineProvider;

import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.nightmode.NightMode;

public final class GlassSurface extends ViewOutlineProvider {

    static final int FULL_ALPHA = 255;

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

    private static final int DARK_OUTLINE = 0x33FFFFFF;

    private static final int LIGHT_OUTLINE = 0x1F000000;

    private static final int DARK_INDICATOR_INK = 0x17FFFFFF;

    private static final int LIGHT_INDICATOR_INK = 0x17000000;

    private static final int OPAQUE_ALPHA = 0xFF000000;

    private static final int EDGE_REFRACTION_DP = 24;

    private static final int DARK_RIM_STROKE = 0x1FFFFFFF;

    private static final int LIGHT_RIM_STROKE = 0x14000000;

    private static final float RIM_STRENGTH = 0.75f;

    private static final int DARK_RIM_GLINT = 0x5CFFFFFF;

    private static final int LIGHT_RIM_GLINT = 0xB3FFFFFF;

    private static final float RIM_LIGHT_X = -1f;

    private static final float RIM_LIGHT_Y = -1f;

    private static final float GLOW_FLAT_ALPHA = 0.06f;

    private static final float GLOW_SPOT_ALPHA = 0.12f;

    private static final float GLOW_RADIUS_FRACTION = 1.2f;

    private static final float[] GLOW_STOPS = { 0f, 0.5f, 0.625f, 0.75f, 0.875f, 1f };

    private static final int[] GLOW_COLORS = { 0xFFFFFFFF, 0xFFFFFFFF, 0xD7FFFFFF, 0x80FFFFFF, 0x28FFFFFF, 0x00FFFFFF };

    private final Context context;

    private final boolean dark;

    private final float maxRadius;

    private float edgeStrength = 1f;

    private float shine = 1f;

    private float refraction = 1f;

    private float roundness = 1f;

    private TintColor tintColor = TintColor.AUTO;

    private int themeAccent;

    private int barAccent;

    private final Paint tintPaint = new Paint();

    private final Path capsule = new Path();

    private final Path edge = new Path();

    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Matrix glowPosition = new Matrix();

    private final RectF bounds = new RectF();

    private final RectF lensReach = new RectF();

    private final Rect tintReach = new Rect();

    private final Rect tintBounds = new Rect();

    private final float edgeRefraction;

    private final GlassRim rim;

    private RadialGradient glow;

    private boolean blurred;

    private GlassBackdrop backdrop;

    private Drawable tint;

    private int tintAlpha;

    private int backdropColor;

    private boolean blurRequested;

    private float blurRadius;

    private int width;

    private int height;

    private float shapedEdgeStrength = Float.NaN;

    private float shapedShine = Float.NaN;

    private float shapedRoundness = Float.NaN;

    private boolean material;

    public GlassSurface(Context context, int blurStrengthDp) {
        this.context = context;
        this.dark = NightMode.isActive(context);
        setShadowStrength(1f);
        this.edgePaint.setStyle(Paint.Style.STROKE);
        this.edgePaint.setStrokeWidth(Dimensions.dpExact(context, EDGE_WIDTH_DP));
        this.outlinePaint.setStyle(Paint.Style.STROKE);
        this.outlinePaint.setStrokeWidth(this.edgePaint.getStrokeWidth());
        final int outlineColor = this.dark ? DARK_OUTLINE : LIGHT_OUTLINE;
        this.outlinePaint.setColor(outlineColor);
        this.outlinePaint.setColorFilter(FloatingNavigationView.tabTint(outlineColor));
        this.maxRadius = Dimensions.dpExact(context, CORNER_RADIUS_DP);
        this.edgeRefraction = Dimensions.dpExact(context, EDGE_REFRACTION_DP);
        this.glowPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        this.rim = GlassShaders.isSupported() ? GlassRim.create(context, this.edgePaint.getStrokeWidth(),
                this.dark ? DARK_RIM_STROKE : LIGHT_RIM_STROKE, this.dark ? DARK_RIM_GLINT : LIGHT_RIM_GLINT,
                RIM_LIGHT_X, RIM_LIGHT_Y) : null;
        setBlurStrengthDp(blurStrengthDp);
    }

    public void setEdgeStrength(float edgeStrength) {
        this.edgeStrength = edgeStrength;
    }

    void applyLook(Context context) {
        setEdgeStrength(FloatingBarSetting.fraction(FloatingBarSetting.EDGE.value(context)));
        setShine(FloatingBarSetting.SHINE.relativeToDefault(context));
        setShadowStrength(FloatingBarSetting.SHADOW.relativeToDefault(context));
        setRefraction(FloatingBarSetting.REFRACTION.relativeToDefault(context));
        setRoundness(FloatingBarSetting.fraction(FloatingBarSetting.CORNER.value(context)));
        setTintColor(TintSetting.color(FloatingBarSetting.preferences(context)));
    }

    void setShine(float shine) {
        this.shine = shine;
        if (this.rim != null) {
            this.rim.setGlint(scaleAlpha(this.dark ? DARK_RIM_GLINT : LIGHT_RIM_GLINT, shine));
        }
    }

    void setShadowStrength(float strength) {
        final int shadowColor = scaleAlpha(this.dark ? DARK_SHADOW_COLOR : LIGHT_SHADOW_COLOR, strength);
        this.shadowPaint.setColor(shadowColor);
        this.shadowPaint.setShadowLayer(Dimensions.dpExact(this.context, SHADOW_RADIUS_DP), 0, 0, shadowColor);
    }

    void setRefraction(float refraction) {
        this.refraction = refraction;
        if (this.backdrop != null) {
            this.backdrop.setEdgeRefraction(this.edgeRefraction * refraction);
        }
    }

    void setRoundness(float roundness) {
        this.roundness = roundness;
    }

    void setTintColor(TintColor tintColor) {
        this.tintColor = tintColor;
        if (tintColor == TintColor.APP_ACCENT && this.themeAccent == 0) {
            this.themeAccent = themeColor(android.R.attr.colorAccent, Color.GRAY);
        }
    }

    void setAccent(int accent) {
        this.barAccent = accent;
    }

    void setMaterial(boolean material) {
        this.material = material;
    }

    boolean blursBackdrop() {
        return this.backdrop != null;
    }

    public void setBlurStrengthDp(int blurStrengthDp) {
        this.blurRequested = blurStrengthDp > 0;
        if (!GlassBackdrop.isSupported() || blurStrengthDp <= 0) {
            this.backdrop = null;
            return;
        }
        final float blurRadius = Dimensions.dpExact(this.context, blurStrengthDp);
        if (this.backdrop == null) {
            this.backdrop = new GlassBackdrop(blurRadius, this.edgeRefraction * this.refraction);
            this.backdrop.setShape(this.width, this.height, radius(this.height));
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
        if (width != this.width || height != this.height || this.edgeStrength != this.shapedEdgeStrength
                || this.shine != this.shapedShine || this.roundness != this.shapedRoundness) {
            this.width = width;
            this.height = height;
            this.shapedEdgeStrength = this.edgeStrength;
            this.shapedShine = this.shine;
            this.shapedRoundness = this.roundness;
            buildShapes(width, height);
        }
        if (this.tint != null) {
            this.tint.setBounds(0, 0, width, height);
        }
        this.bounds.set(0, 0, width, height);
        this.tintBounds.set(0, 0, width, height);
        if (this.backdrop != null) {
            this.backdrop.setShape(width, height, radius(height));
        }
    }

    private void buildShapes(int width, int height) {
        final float radius = radius(height);
        this.capsule.reset();
        this.capsule.addRoundRect(0, 0, width, height, radius, radius, Path.Direction.CW);
        final float inset = this.edgePaint.getStrokeWidth() / 2f;
        this.edge.reset();
        final float edgeRadius = Math.max(0f, radius - inset);
        this.edge.addRoundRect(inset, inset, width - inset, height - inset, edgeRadius, edgeRadius, Path.Direction.CW);
        final int top = scaleAlpha(this.dark ? DARK_EDGE_TOP : LIGHT_EDGE_TOP, this.edgeStrength * this.shine);
        final int bottom = scaleAlpha(this.dark ? DARK_EDGE_BOTTOM : LIGHT_EDGE_BOTTOM, this.edgeStrength);
        this.edgePaint.setShader(new LinearGradient(0, inset, 0, height - inset, top, bottom, Shader.TileMode.CLAMP));
        final float glowRadius = Math.min(width, height) * GLOW_RADIUS_FRACTION;
        this.glow = (glowRadius > 0f)
                ? new RadialGradient(0f, 0f, glowRadius, GLOW_COLORS, GLOW_STOPS, Shader.TileMode.CLAMP) : null;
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
        this.blurred = this.backdrop != null && source != null && canvas.isHardwareAccelerated()
                && GlassBackdrop.canBlur(source);
        if (this.blurred) {
            this.backdrop.draw(canvas, source, bar, this.backdropColor);
        }
        drawTint(canvas);
        canvas.restoreToCount(save);
    }

    void drawInLens(Canvas canvas, RectF lens, float strength) {
        final boolean glass = this.blurred && canvas.isHardwareAccelerated();
        this.lensReach.set(this.bounds);
        this.lensReach.union(lens);
        this.lensReach.roundOut(this.tintReach);
        if (glass) {
            drawTint(canvas, this.tintReach, FULL_ALPHA);
            final int save = canvas.save();
            final float pivot = Math.max(1f, Math.min(this.width - 1f, lens.centerX()));
            final float scale = scaleCovering(lens, pivot);
            canvas.scale(scale, scale, pivot, this.height / 2f);
            this.backdrop.drawRecordedBlur(canvas);
            canvas.restoreToCount(save);
        }
        final int resting = restingTintAlpha();
        drawTint(canvas, this.tintReach, glass ? resting : Math.round(resting + (FULL_ALPHA - resting) * strength));
        drawGlowOver(canvas, this.lensReach, lens.centerX(), strength);
    }

    private void drawTint(Canvas canvas, Rect area, int alpha) {
        if (this.tintColor != TintColor.AUTO) {
            final int accent = (this.barAccent != 0) ? this.barAccent : this.themeAccent;
            this.tintPaint.setColor(this.tintColor.fill(accent, this.backdropColor));
            this.tintPaint.setAlpha(alpha);
            canvas.drawRect(area, this.tintPaint);
            return;
        }
        if (this.tint == null) {
            if (this.material) {
                canvas.drawColor(this.backdropColor);
            }
            return;
        }
        this.tint.setBounds(area);
        this.tint.setAlpha(alpha);
        this.tint.draw(canvas);
        this.tint.setBounds(0, 0, this.width, this.height);
    }

    private float scaleCovering(RectF lens, float pivot) {
        final float across = Math.max((pivot - lens.left) / pivot, (lens.right - pivot) / (this.width - pivot));
        return Math.max(1f, Math.max(lens.height() / this.height, across));
    }

    void clipToCapsule(Canvas canvas) {
        canvas.clipPath(this.capsule);
    }

    void drawGlow(Canvas canvas, float centerX, float strength) {
        if (strength <= 0f || this.glow == null) {
            return;
        }
        final int save = canvas.save();
        canvas.clipPath(this.capsule);
        drawGlowOver(canvas, this.bounds, centerX, strength);
        canvas.restoreToCount(save);
    }

    private void drawGlowOver(Canvas canvas, RectF area, float centerX, float strength) {
        if (strength <= 0f || this.glow == null) {
            return;
        }
        this.glowPaint.setShader(null);
        this.glowPaint.setColor(Color.WHITE);
        this.glowPaint.setAlpha(Math.round(FULL_ALPHA * GLOW_FLAT_ALPHA * strength));
        canvas.drawRect(area, this.glowPaint);
        this.glowPosition.setTranslate(centerX, this.height / 2f);
        this.glow.setLocalMatrix(this.glowPosition);
        this.glowPaint.setShader(this.glow);
        this.glowPaint.setAlpha(Math.round(FULL_ALPHA * GLOW_SPOT_ALPHA * strength));
        canvas.drawRect(area, this.glowPaint);
    }

    public void drawEdge(Canvas canvas) {
        if (this.material) {
            canvas.drawPath(this.edge, this.outlinePaint);
            return;
        }
        if (this.rim != null && canvas.isHardwareAccelerated()) {
            this.rim.draw(canvas, this.bounds, radius(this.height), RIM_STRENGTH * this.edgeStrength);
        } else {
            canvas.drawPath(this.edge, this.edgePaint);
        }
    }

    private void drawTint(Canvas canvas) {
        drawTint(canvas, this.tintBounds, restingTintAlpha());
    }

    private int restingTintAlpha() {
        final boolean translucent = this.blurred || (GlassBackdrop.isSupported() && !this.blurRequested);
        return translucent ? this.tintAlpha : Math.max(this.tintAlpha, FALLBACK_TINT_ALPHA);
    }

    private static int scaleAlpha(int color, float factor) {
        return Color.argb(Math.min(FULL_ALPHA, Math.round(Color.alpha(color) * factor)), Color.red(color),
                Color.green(color), Color.blue(color));
    }

    private int windowColor(View view) {
        final Drawable windowBackground = view.getRootView().getBackground();
        if (windowBackground instanceof ColorDrawable color) {
            return color.getColor();
        }
        return themeColor(android.R.attr.colorBackground, this.dark ? Color.BLACK : Color.WHITE);
    }

    private int themeColor(int attribute, int fallback) {
        final TypedArray attributes = this.context.obtainStyledAttributes(new int[] { attribute });
        try {
            return attributes.getColor(0, fallback);
        } finally {
            attributes.recycle();
        }
    }

    public float cornerRadius() {
        return radius(this.height);
    }

    private float radius(int height) {
        return Math.min(this.maxRadius, height / 2f) * this.roundness;
    }

}
