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
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

public final class GlassBackground extends Drawable
        implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {

    private final View bar;

    private final GlassSurface surface;

    private View source;

    private GlassBackground(View bar, Drawable fill, int blurStrengthDp, int tintAlpha) {
        final Context context = bar.getContext();
        this.bar = bar;
        this.surface = new GlassSurface(context, blurStrengthDp);
        this.surface.setEdgeStrength(FloatingBarSetting.fraction(FloatingBarSetting.EDGE.value(context)));
        this.surface.setTintAlpha(tintAlpha);
        this.surface.setTint(fill);
    }

    public static void attach(View bar, Drawable fill, int blurStrengthDp, int tintAlpha) {
        final GlassBackground glass = new GlassBackground(bar, fill, blurStrengthDp, tintAlpha);
        bar.setBackground(glass);
        bar.addOnAttachStateChangeListener(glass);
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        this.surface.resolveBackdropColor(view);
        this.source = contentBehind(view);
        view.getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        view.getViewTreeObserver().removeOnPreDrawListener(this);
        this.source = null;
    }

    @Override
    public boolean onPreDraw() {
        if (this.surface.backdropNeedsRedraw(this.source, this.bar)) {
            invalidateSelf();
        }
        return true;
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        this.surface.setSize(bounds.width(), bounds.height());
    }

    @Override
    public void draw(Canvas canvas) {
        this.surface.drawBehind(canvas, this.source, this.bar);
        this.surface.drawEdge(canvas);
    }

    private static View contentBehind(View bar) {
        if (!(bar.getParent() instanceof ViewGroup parent) || parent.getChildCount() == 0) {
            return null;
        }
        final View content = parent.getChildAt(0);
        return (content != bar) ? content : null;
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

}
