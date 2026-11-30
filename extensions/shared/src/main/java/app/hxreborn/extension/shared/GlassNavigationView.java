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

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

public final class GlassNavigationView extends FrameLayout {

    private static final int DEFAULT_BLUR_STRENGTH_DP = 7;

    private static final int DEFAULT_TINT_ALPHA = 150;

    private final GlassBackdrop backdrop;

    private final ViewTreeObserver.OnScrollChangedListener scrollListener = this::invalidate;

    private final ViewTreeObserver.OnGlobalLayoutListener layoutListener = this::invalidate;

    public GlassNavigationView(Context context, AttributeSet attributes) {
        super(context, attributes);
        setWillNotDraw(false);
        final int blurStrengthDp = blurStrengthDp(context);
        this.backdrop = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurStrengthDp > 0)
                ? new GlassBackdrop(blurStrengthDp * getResources().getDisplayMetrics().density) : null;
    }

    private static int sourceId() {
        return 0;
    }

    private static int blurStrengthDp(Context context) {
        return DEFAULT_BLUR_STRENGTH_DP;
    }

    private static int tintAlpha(Context context) {
        return DEFAULT_TINT_ALPHA;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnScrollChangedListener(this.scrollListener);
        getViewTreeObserver().addOnGlobalLayoutListener(this.layoutListener);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnScrollChangedListener(this.scrollListener);
        getViewTreeObserver().removeOnGlobalLayoutListener(this.layoutListener);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        final View navigation = getChildAt(0);
        final Drawable background = navigation.getBackground();
        if (background != null) {
            final Drawable tint = background.mutate();
            tint.setAlpha(tintAlpha(getContext()));
            navigation.setBackground(tint);
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && this.backdrop != null && canvas.isHardwareAccelerated()) {
            final View source = getRootView().findViewById(sourceId());
            if (source != null && getWidth() > 0 && getHeight() > 0) {
                this.backdrop.draw(canvas, source, this);
            }
        }
        super.dispatchDraw(canvas);
    }

}
