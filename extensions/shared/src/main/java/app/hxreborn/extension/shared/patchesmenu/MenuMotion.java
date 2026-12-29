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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;
import android.provider.Settings;
import android.view.animation.PathInterpolator;

public final class MenuMotion {

    public static final long STANDARD_DURATION_MS = 300L;

    private static final float DEFAULT_DURATION_SCALE = 1f;

    private static final float STANDARD_EASING_X1 = 0.2f;

    private static final float STANDARD_EASING_Y1 = 0f;

    private static final float STANDARD_EASING_X2 = 0f;

    private static final float STANDARD_EASING_Y2 = 1f;

    private static final double DEFAULT_SPATIAL_DAMPING = 0.8;

    private static final double DEFAULT_SPATIAL_STIFFNESS = 380.0;

    private static final double FAST_SPATIAL_DAMPING = 0.6;

    private static final double FAST_SPATIAL_STIFFNESS = 800.0;

    private static final double DEFAULT_EFFECTS_DAMPING = 1.0;

    private static final double DEFAULT_EFFECTS_STIFFNESS = 1600.0;

    public static final SpringInterpolator DEFAULT_SPATIAL_SPRING = new SpringInterpolator(DEFAULT_SPATIAL_DAMPING,
            DEFAULT_SPATIAL_STIFFNESS);

    public static final SpringInterpolator FAST_SPATIAL_SPRING = new SpringInterpolator(FAST_SPATIAL_DAMPING,
            FAST_SPATIAL_STIFFNESS);

    public static final SpringInterpolator DEFAULT_EFFECTS_SPRING = new SpringInterpolator(DEFAULT_EFFECTS_DAMPING,
            DEFAULT_EFFECTS_STIFFNESS);

    private MenuMotion() {
    }

    public static boolean isEnabled(Context context) {
        return Settings.Global.getFloat(context.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE,
                DEFAULT_DURATION_SCALE) > 0;
    }

    public static PathInterpolator standardEasing() {
        return new PathInterpolator(STANDARD_EASING_X1, STANDARD_EASING_Y1, STANDARD_EASING_X2, STANDARD_EASING_Y2);
    }

}
