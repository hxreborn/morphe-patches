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
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

public final class ActionButtonGlass extends View implements ViewTreeObserver.OnPreDrawListener {

    private final GlassSurface surface;

    private final View source;

    private final ViewTreeObserver.OnScrollChangedListener scrollListener = this::invalidate;

    private Drawable glyph;

    private int glyphSize;

    private int glyphTint;

    public ActionButtonGlass(Context context, View source, Drawable tint, int blurStrengthDp, int tintAlpha) {
        this(context, source, tint, blurStrengthDp, tintAlpha, BarStyleSetting.style(context));
    }

    ActionButtonGlass(Context context, View source, Drawable tint, int blurStrengthDp, int tintAlpha,
            BarStyle style) {
        super(context);
        final boolean material = style == BarStyle.MATERIAL_3;
        this.source = source;
        this.surface = new GlassSurface(context, material ? 0 : blurStrengthDp);
        this.surface.setEdgeStrength(FloatingBarSetting.fraction(FloatingBarSetting.EDGE.value(context)));
        this.surface.setTintAlpha(material ? GlassSurface.FULL_ALPHA : tintAlpha);
        this.surface.setMaterial(material);
        if (tint != null) {
            this.surface.setTint(tint);
        }
        setWillNotDraw(false);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void setGlyph(Drawable glyph, int sizePx, int tint) {
        if (glyph == this.glyph && sizePx == this.glyphSize && tint == this.glyphTint) {
            return;
        }
        this.glyph = glyph;
        this.glyphSize = sizePx;
        this.glyphTint = tint;
        if (glyph != null) {
            glyph.setTint(tint);
        }
        invalidate();
    }

    GlassSurface glassSurface() {
        return this.surface;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (getParent() instanceof ViewGroup parent) {
            parent.setClipChildren(false);
        }
        this.surface.resolveBackdropColor(this);
        getViewTreeObserver().addOnScrollChangedListener(this.scrollListener);
        getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnScrollChangedListener(this.scrollListener);
        getViewTreeObserver().removeOnPreDrawListener(this);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        this.surface.setSize(width, height);
    }

    @Override
    public boolean onPreDraw() {
        if (getVisibility() == View.VISIBLE && this.surface.backdropNeedsRedraw(this.source, this)) {
            invalidate();
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        this.surface.drawBehind(canvas, this.source, this);
        this.surface.drawEdge(canvas);
        drawGlyph(canvas);
    }

    private void drawGlyph(Canvas canvas) {
        if (this.glyph == null) {
            return;
        }
        int left = (getWidth() - this.glyphSize) / 2;
        int top = (getHeight() - this.glyphSize) / 2;
        this.glyph.setBounds(left, top, left + this.glyphSize, top + this.glyphSize);
        this.glyph.draw(canvas);
    }

}
