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

import org.assertj.core.api.Assertions;
import org.assertj.core.data.Offset;
import org.junit.Test;

public class SpringInterpolatorTest {

    private static final int SAMPLES = 1000;

    private static final Offset<Float> SETTLED = Offset.offset(0.005f);

    private static float peak(SpringInterpolator spring) {
        float peak = 0f;
        for (int sample = 0; sample <= SAMPLES; sample++) {
            peak = Math.max(peak, spring.getInterpolation((float) sample / SAMPLES));
        }
        return peak;
    }

    @Test
    public void startsAtZero() {
        Assertions.assertThat(MenuMotion.DEFAULT_SPATIAL_SPRING.getInterpolation(0f)).isEqualTo(0f);
        Assertions.assertThat(MenuMotion.DEFAULT_EFFECTS_SPRING.getInterpolation(0f)).isEqualTo(0f);
    }

    @Test
    public void endsAtOne() {
        Assertions.assertThat(MenuMotion.DEFAULT_SPATIAL_SPRING.getInterpolation(1f)).isEqualTo(1f);
        Assertions.assertThat(MenuMotion.DEFAULT_EFFECTS_SPRING.getInterpolation(1f)).isEqualTo(1f);
    }

    @Test
    public void reachesTheTargetBeforeTheLastFrame() {
        SpringInterpolator spring = MenuMotion.DEFAULT_SPATIAL_SPRING;

        Assertions.assertThat(spring.getInterpolation(0.999f)).isCloseTo(1f, SETTLED);
    }

    @Test
    public void overshootsWhenDampingIsBelowOne() {
        Assertions.assertThat(peak(MenuMotion.DEFAULT_SPATIAL_SPRING)).isGreaterThan(1f);
    }

    @Test
    public void neverOvershootsWhenCriticallyDamped() {
        Assertions.assertThat(peak(MenuMotion.DEFAULT_EFFECTS_SPRING)).isLessThanOrEqualTo(1f);
    }

    @Test
    public void stifferSpringSettlesSooner() {
        long slide = MenuMotion.DEFAULT_SPATIAL_SPRING.durationMs();
        long fade = MenuMotion.DEFAULT_EFFECTS_SPRING.durationMs();

        Assertions.assertThat(fade).isLessThan(slide);
        Assertions.assertThat(slide).isBetween(300L, 450L);
    }

}
