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
package app.hxreborn.extension.deepseek.wallpaper;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewTreeObserver;

final class WallpaperLayer extends View {

    private final Bitmap picture;

    private final WallpaperFit fit;

    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

    private final ViewTreeObserver.OnPreDrawListener baseColorWatcher = () -> {
        if (ChatWallpaper.baseColor() != this.drawnBaseColor) {
            invalidate();
        }
        return true;
    };

    private int drawnBaseColor;

    WallpaperLayer(Context context, Bitmap picture, WallpaperFit fit) {
        super(context);
        this.picture = picture;
        this.fit = fit;
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(this.baseColorWatcher);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(this.baseColorWatcher);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        this.drawnBaseColor = ChatWallpaper.baseColor();
        if (this.drawnBaseColor != 0) {
            canvas.drawColor(this.drawnBaseColor);
        }
        Rect destination = this.fit.destination(getWidth(), getHeight());
        Rect source = WallpaperFit.centerCrop(this.picture.getWidth(), this.picture.getHeight(), destination);
        canvas.drawBitmap(this.picture, source, destination, this.paint);
    }

}
