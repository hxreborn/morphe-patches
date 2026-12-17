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

import android.animation.TimeInterpolator;

public final class SpringInterpolator implements TimeInterpolator {

    private static final double SETTLED_DISTANCE = 0.005;

    private static final double MILLIS_PER_SECOND = 1000.0;

    private final boolean underdamped;

    private final double naturalFrequency;

    private final double decayRate;

    private final double dampedFrequency;

    private final double sineWeight;

    private final long durationMs;

    SpringInterpolator(double dampingRatio, double stiffness) {
        this.underdamped = dampingRatio < 1.0;
        this.naturalFrequency = Math.sqrt(stiffness);
        this.decayRate = dampingRatio * this.naturalFrequency;
        this.dampedFrequency = this.underdamped ? this.naturalFrequency * Math.sqrt(1.0 - dampingRatio * dampingRatio)
                : 0.0;
        this.sineWeight = this.underdamped ? this.decayRate / this.dampedFrequency : 0.0;
        this.durationMs = Math.round(settleSeconds() * MILLIS_PER_SECOND);
    }

    public long durationMs() {
        return this.durationMs;
    }

    @Override
    public float getInterpolation(float fraction) {
        if (fraction >= 1f) {
            return 1f;
        }
        return (float) position(fraction * (this.durationMs / MILLIS_PER_SECOND));
    }

    private double position(double seconds) {
        double decay = Math.exp(-this.decayRate * seconds);
        if (!this.underdamped) {
            return 1.0 - decay * (1.0 + this.naturalFrequency * seconds);
        }
        return 1.0 - decay * (Math.cos(this.dampedFrequency * seconds)
                + this.sineWeight * Math.sin(this.dampedFrequency * seconds));
    }

    private double settleSeconds() {
        if (!this.underdamped) {
            double seconds = 0.0;
            while (Math.exp(-this.decayRate * seconds) * (1.0 + this.naturalFrequency * seconds) > SETTLED_DISTANCE) {
                seconds += 1.0 / MILLIS_PER_SECOND;
            }
            return seconds;
        }
        double amplitude = this.naturalFrequency / this.dampedFrequency;
        return Math.log(amplitude / SETTLED_DISTANCE) / this.decayRate;
    }

}
