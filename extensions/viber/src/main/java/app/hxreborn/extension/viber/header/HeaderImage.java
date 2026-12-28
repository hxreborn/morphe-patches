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
package app.hxreborn.extension.viber.header;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;

final class HeaderImage {

    private static final int ICON_HEIGHT_DP = 26;

    private static final int ICON_GAP_DP = 7;

    private static final float BUBBLE_CENTER_FRACTION = 0.4f;

    private static final float LETTER_CENTER_FRACTION = 0.364f;

    private static final int GRADIENT_START = 0xFF7360F2;

    private static final int GRADIENT_END = 0xFF9760F2;

    private final Context context;

    private final DisplayMetrics metrics;

    private final int color;

    HeaderImage(Context context, int color) {
        this.context = context;
        this.metrics = context.getResources().getDisplayMetrics();
        this.color = color;
    }

    Bitmap create(HeaderLogo logo) {
        switch (logo) {
            case VIBER:
                return tintedLogo(wordmarkId());
            case VIBER_WITH_ICON:
                return iconBeside(tintedLogo(wordmarkId()));
            case ICON_ONLY:
                return icon();
            default:
                return tintedLogo(originalLogoId());
        }
    }

    private Bitmap tintedLogo(int id) {
        Drawable logo = this.context.getDrawable(id).mutate();
        logo.setColorFilter(this.color, PorterDuff.Mode.SRC_IN);
        return draw(logo, logo.getIntrinsicWidth(), logo.getIntrinsicHeight());
    }

    private Bitmap icon() {
        Drawable outline = this.context.getDrawable(iconId());
        int height = px(ICON_HEIGHT_DP);
        int width = Math.round((float) height * outline.getIntrinsicWidth() / outline.getIntrinsicHeight());
        Bitmap icon = draw(outline, width, height);
        Shader gradient = new LinearGradient(0, height, width, 0, GRADIENT_START, GRADIENT_END, Shader.TileMode.CLAMP);
        Paint paint = new Paint();
        paint.setShader(gradient);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        new Canvas(icon).drawRect(0, 0, width, height, paint);
        return icon;
    }

    private Bitmap iconBeside(Bitmap wordmark) {
        Bitmap icon = icon();
        int wordStart = icon.getWidth() + px(ICON_GAP_DP);
        Bitmap header = transparent(wordStart + wordmark.getWidth(), icon.getHeight());
        Canvas canvas = new Canvas(header);
        canvas.drawBitmap(icon, 0, 0, null);
        int wordTop = Math
            .round(icon.getHeight() * BUBBLE_CENTER_FRACTION - wordmark.getHeight() * LETTER_CENTER_FRACTION);
        canvas.drawBitmap(wordmark, wordStart, wordTop, null);
        return header;
    }

    private Bitmap draw(Drawable drawable, int width, int height) {
        Bitmap bitmap = transparent(width, height);
        drawable.setBounds(0, 0, width, height);
        drawable.draw(new Canvas(bitmap));
        return bitmap;
    }

    private Bitmap transparent(int width, int height) {
        return Bitmap.createBitmap(this.metrics, width, height, Bitmap.Config.ARGB_8888);
    }

    private int px(int dp) {
        return Math.round(dp * this.metrics.density);
    }

    static int wordmarkId() {
        return 0;
    }

    static int originalLogoId() {
        return 0;
    }

    static int iconId() {
        return 0;
    }

}
