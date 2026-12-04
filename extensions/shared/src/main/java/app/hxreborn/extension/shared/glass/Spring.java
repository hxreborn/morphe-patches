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
package app.hxreborn.extension.shared.glass;

final class Spring {

    private static final float STEP_S = 0.004f;

    private static final float LONGEST_FRAME_S = 0.064f;

    private final float dampingRatio;

    private final float naturalFrequency;

    private final float restDistance;

    private float value;

    private float velocity;

    private float target;

    Spring(float dampingRatio, float stiffness, float restDistance) {
        this.dampingRatio = dampingRatio;
        this.naturalFrequency = (float) Math.sqrt(stiffness);
        this.restDistance = restDistance;
    }

    float value() {
        return this.value;
    }

    float velocity() {
        return this.velocity;
    }

    boolean isAtRest() {
        return this.value == this.target && this.velocity == 0f;
    }

    void setTarget(float target) {
        this.target = target;
    }

    void jumpTo(float value) {
        this.value = value;
        this.target = value;
        this.velocity = 0f;
    }

    void advance(float seconds) {
        float remaining = Math.min(seconds, LONGEST_FRAME_S);
        while (remaining > 0f) {
            final float step = Math.min(remaining, STEP_S);
            final float acceleration = this.naturalFrequency * this.naturalFrequency * (this.target - this.value)
                    - 2f * this.dampingRatio * this.naturalFrequency * this.velocity;
            this.velocity += acceleration * step;
            this.value += this.velocity * step;
            remaining -= step;
        }
        if (Math.abs(this.target - this.value) + Math.abs(this.velocity) / this.naturalFrequency < this.restDistance) {
            jumpTo(this.target);
        }
    }

}
