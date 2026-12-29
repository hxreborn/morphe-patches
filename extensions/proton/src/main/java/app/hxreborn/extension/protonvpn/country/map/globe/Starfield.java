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
package app.hxreborn.extension.protonvpn.country.map.globe;

import java.util.Random;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

final class Starfield {

    private static final int STARS = 130;

    private static final long SEED = 7L;

    private static final float MAX_RADIUS_DP = 1.3f;

    private static final float TILT_DP_PER_DEGREE = 0.8f;

    private static final float TWINKLE_MS = 900f;

    private final float[] x = new float[STARS];

    private final float[] y = new float[STARS];

    private final float[] nearness = new float[STARS];

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    Starfield() {
        final Random random = new Random(SEED);
        for (int star = 0; star < STARS; star++) {
            this.x[star] = random.nextFloat();
            this.y[star] = random.nextFloat();
            this.nearness[star] = 0.25f + 0.75f * random.nextFloat() * random.nextFloat();
        }
        this.paint.setColor(Color.WHITE);
    }

    void draw(Canvas canvas, int width, int height, float density, GlobePose pose, float opacity, long now) {
        for (int star = 0; star < STARS; star++) {
            final float near = this.nearness[star];
            final float across = this.x[star] - pose.longitude / 360f * near;
            final float down = this.y[star] * height + pose.latitude * near * TILT_DP_PER_DEGREE * density;
            final double twinkle = 0.75 + 0.25 * Math.sin(now / TWINKLE_MS + star);
            this.paint.setAlpha((int) (255 * opacity * near * twinkle));
            canvas.drawCircle((across - (float) Math.floor(across)) * width, down, MAX_RADIUS_DP * density * near,
                    this.paint);
        }
    }

}
