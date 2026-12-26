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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.Random;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class SnowDrawable extends Drawable {

    private static final int FLAKES = 90;

    private static final long SEED = 24L;

    private static final int LIGHT_SCREEN_FLAKE = 0xFF9DB4D6;

    private static final int DARK_SCREEN_FLAKE = 0xFFFFFFFF;

    private static final int LIGHT_SCREEN_ALPHA = 0xFF;

    private static final int DARK_SCREEN_ALPHA = 0xB3;

    private static final double STILL_SECONDS = 4;

    private static final double MS_PER_SECOND = 1000;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Snowflake[] flakes = new Snowflake[FLAKES];

    private final long startMs = SystemClock.uptimeMillis();

    private final int background;

    private final int flakeAlpha;

    private final float density;

    private final boolean animated;

    SnowDrawable(SettingsStyle style, boolean animated) {
        this.background = style.screenBackground;
        this.flakeAlpha = style.dark ? DARK_SCREEN_ALPHA : LIGHT_SCREEN_ALPHA;
        this.density = style.dp(1);
        this.animated = animated;
        this.paint.setColor(style.dark ? DARK_SCREEN_FLAKE : LIGHT_SCREEN_FLAKE);
        Random random = new Random(SEED);
        for (int index = 0; index < FLAKES; index++) {
            this.flakes[index] = new Snowflake(random);
        }
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawColor(this.background);
        double seconds = STILL_SECONDS
                + (this.animated ? (SystemClock.uptimeMillis() - this.startMs) / MS_PER_SECOND : 0);
        for (Snowflake flake : this.flakes) {
            flake.draw(canvas, this.paint, getBounds(), this.density, seconds, this.flakeAlpha);
        }
        if (this.animated) {
            invalidateSelf();
        }
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        this.paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }

}
