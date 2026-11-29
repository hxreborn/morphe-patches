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
package app.hxreborn.extension.proton.glass;

final class SpringEdge {

    private static final float STEP_S = 0.004f;

    private static final float MAX_FRAME_S = 0.032f;

    private static final float REST_DISTANCE_PX = 0.5f;

    private static final float REST_SPEED_PX_PER_S = 8f;

    private float position;

    private float velocity;

    private float target;

    private float stiffness;

    private float damping;

    float position() {
        return this.position;
    }

    void snapTo(float value) {
        this.position = value;
        this.target = value;
        this.velocity = 0f;
    }

    void animateTo(float value, float dampingRatio, float responseS) {
        final double frequency = 2 * Math.PI / responseS;
        this.target = value;
        this.stiffness = (float) (frequency * frequency);
        this.damping = (float) (2 * dampingRatio * frequency);
    }

    boolean step(float seconds) {
        if (isResting()) {
            snapTo(this.target);
            return false;
        }
        final float elapsed = Math.min(seconds, MAX_FRAME_S);
        final int steps = Math.max(1, (int) Math.ceil(elapsed / STEP_S));
        final float delta = elapsed / steps;
        for (int i = 0; i < steps; i++) {
            final float acceleration = -this.stiffness * (this.position - this.target) - this.damping * this.velocity;
            this.velocity += acceleration * delta;
            this.position += this.velocity * delta;
        }
        if (isResting()) {
            snapTo(this.target);
            return false;
        }
        return true;
    }

    private boolean isResting() {
        return Math.abs(this.position - this.target) < REST_DISTANCE_PX
                && Math.abs(this.velocity) < REST_SPEED_PX_PER_S;
    }

}
