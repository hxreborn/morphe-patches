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
package app.hxreborn.extension.deepseek.wallpaper;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

enum WallpaperFit {

    FILL("hx_deepseek_wallpaper_fit_fill", "Fill screen"),

    TOP_HALF("hx_deepseek_wallpaper_fit_top", "Top half"),

    BOTTOM_HALF("hx_deepseek_wallpaper_fit_bottom", "Bottom half");

    private static final int HALVES = 2;

    private final String stringName;

    private final String english;

    WallpaperFit(String stringName, String english) {
        this.stringName = stringName;
        this.english = english;
    }

    static WallpaperFit fromIndex(int index) {
        WallpaperFit[] fits = values();
        return (index >= 0 && index < fits.length) ? fits[index] : FILL;
    }

    String stringName() {
        return this.stringName;
    }

    String english() {
        return this.english;
    }

    Rect destination(int width, int height) {
        switch (this) {
            case TOP_HALF:
                return new Rect(0, 0, width, height / HALVES);
            case BOTTOM_HALF:
                return new Rect(0, height / HALVES, width, height);
            default:
                return new Rect(0, 0, width, height);
        }
    }

    void draw(Canvas canvas, Bitmap picture, int width, int height, Paint paint) {
        Rect destination = destination(width, height);
        Rect source = centerCrop(picture.getWidth(), picture.getHeight(), destination);
        canvas.drawBitmap(picture, source, destination, paint);
    }

    static Rect centerCrop(int sourceWidth, int sourceHeight, Rect destination) {
        long destinationWidth = destination.width();
        long destinationHeight = destination.height();
        if (sourceWidth <= 0 || sourceHeight <= 0 || destinationWidth <= 0 || destinationHeight <= 0) {
            return new Rect(0, 0, Math.max(sourceWidth, 0), Math.max(sourceHeight, 0));
        }
        if (sourceWidth * destinationHeight > sourceHeight * destinationWidth) {
            int cropWidth = Math.max(1, (int) (sourceHeight * destinationWidth / destinationHeight));
            int left = (sourceWidth - cropWidth) / 2;
            return new Rect(left, 0, left + cropWidth, sourceHeight);
        }
        int cropHeight = Math.max(1, (int) (sourceWidth * destinationHeight / destinationWidth));
        int top = (sourceHeight - cropHeight) / 2;
        return new Rect(0, top, sourceWidth, top + cropHeight);
    }

}
