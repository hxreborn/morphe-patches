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
package app.hxreborn.extension.bereal.camera;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.lifecycle.Lifecycle;
import org.junit.Test;

public final class CameraScreenStateTest {

    @Test
    public void hidesTheReviewWhileAnotherScreenIsInFront() {
        assertFalse(CameraScreenState.lifecycleResumed(new Owner(Lifecycle.State.STARTED)));
    }

    @Test
    public void showsTheReviewWhileItsRouteIsResumed() {
        assertTrue(CameraScreenState.lifecycleResumed(new Owner(Lifecycle.State.RESUMED)));
    }

    @Test
    public void hidesTheReviewAfterItsRouteIsDestroyed() {
        assertFalse(CameraScreenState.lifecycleResumed(new Owner(Lifecycle.State.DESTROYED)));
    }

    public static final class Owner {

        private final HostLifecycle lifecycle;

        Owner(Lifecycle.State state) {
            this.lifecycle = new HostLifecycle(state);
        }

        public HostLifecycle getLifecycle() {
            return this.lifecycle;
        }

    }

    public static final class HostLifecycle {

        private final Lifecycle.State state;

        HostLifecycle(Lifecycle.State state) {
            this.state = state;
        }

        public Lifecycle.State getCurrentState() {
            return this.state;
        }

    }

}
