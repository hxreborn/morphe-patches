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
import android.graphics.Paint;
import android.graphics.Rect;

final class Snowflake {

    private static final float MIN_RADIUS_DP = 1.2f;

    private static final float RADIUS_RANGE_DP = 2.4f;

    private static final float MIN_SPEED_DP = 14f;

    private static final float SPEED_RANGE_DP = 22f;

    private static final float MIN_SWAY_DP = 6f;

    private static final float SWAY_RANGE_DP = 14f;

    private static final double SWAY_SPEED = 0.7;

    private static final float MIN_OPACITY = 0.55f;

    private static final float EDGE_DP = 4f;

    private final float column;

    private final float row;

    private final float radiusDp;

    private final float speedDp;

    private final float swayDp;

    private final double swayStart;

    private final float opacity;

    Snowflake(Random random) {
        this.column = random.nextFloat();
        this.row = random.nextFloat();
        this.radiusDp = MIN_RADIUS_DP + random.nextFloat() * RADIUS_RANGE_DP;
        this.speedDp = MIN_SPEED_DP + random.nextFloat() * SPEED_RANGE_DP;
        this.swayDp = MIN_SWAY_DP + random.nextFloat() * SWAY_RANGE_DP;
        this.swayStart = random.nextDouble() * 2 * Math.PI;
        this.opacity = MIN_OPACITY + random.nextFloat() * (1 - MIN_OPACITY);
    }

    void draw(Canvas canvas, Paint paint, Rect area, float density, double seconds, int maxAlpha) {
        double sway = Math.sin(seconds * SWAY_SPEED + this.swayStart) * this.swayDp * density;
        double fallen = seconds * this.speedDp * density;
        float edge = EDGE_DP * density;
        float x = (float) ((this.column * area.width() + sway + area.width()) % area.width());
        float y = (float) ((this.row * area.height() + fallen) % (area.height() + 2 * edge) - edge);
        paint.setAlpha(Math.round(maxAlpha * this.opacity));
        canvas.drawCircle(area.left + x, area.top + y, this.radiusDp * density, paint);
    }

}
