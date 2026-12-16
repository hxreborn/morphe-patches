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
package app.hxreborn.extension.deepseek.keywordrain;

import java.util.Random;

final class RainParticle {

    private static final float MAX_START_DELAY = 0.4f;

    private static final float MIN_SIZE_DP = 24f;

    private static final float MAX_SIZE_DP = 48f;

    private static final float MAX_SWAY_DP = 24f;

    private static final float MAX_TURN_DEGREES = 180f;

    private static final float FULL_TURN_RADIANS = (float) (2 * Math.PI);

    private static final float SWAY_CYCLES = 2f;

    private final float column;

    private final float startDelay;

    private final float sizeDp;

    private final float swayDp;

    private final float swayPhase;

    private final float turnDegrees;

    RainParticle(Random random) {
        this.column = random.nextFloat();
        this.startDelay = random.nextFloat() * MAX_START_DELAY;
        this.sizeDp = MIN_SIZE_DP + random.nextFloat() * (MAX_SIZE_DP - MIN_SIZE_DP);
        this.swayDp = random.nextFloat() * MAX_SWAY_DP;
        this.swayPhase = random.nextFloat() * FULL_TURN_RADIANS;
        this.turnDegrees = (random.nextFloat() * 2 - 1) * MAX_TURN_DEGREES;
    }

    static float fallProgress(float progress, float startDelay) {
        float fall = (progress - startDelay) / (1f - startDelay);
        return Math.max(0f, Math.min(1f, fall));
    }

    static float fallY(float fall, float height, float size) {
        return -size + fall * (height + 2 * size);
    }

    float progress(float progress) {
        return fallProgress(progress, this.startDelay);
    }

    float x(float fall, float width, float density) {
        float sway = (float) Math.sin(this.swayPhase + fall * SWAY_CYCLES * FULL_TURN_RADIANS);
        return this.column * width + sway * this.swayDp * density;
    }

    float y(float fall, float height, float density) {
        return fallY(fall, height, size(density));
    }

    float size(float density) {
        return this.sizeDp * density;
    }

    float rotation(float fall) {
        return fall * this.turnDegrees;
    }

}
