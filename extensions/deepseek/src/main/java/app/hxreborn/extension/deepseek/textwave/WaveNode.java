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
package app.hxreborn.extension.deepseek.textwave;

import java.lang.ref.WeakReference;

final class WaveNode {

    private final WeakReference<Runnable> node;

    private long drawnAtMs;

    WaveNode(Runnable node, long drawnAtMs) {
        this.node = new WeakReference<>(node);
        this.drawnAtMs = drawnAtMs;
    }

    Runnable get() {
        return this.node.get();
    }

    boolean tracks(Runnable candidate) {
        return this.node.get() == candidate;
    }

    boolean isGone() {
        return this.node.get() == null;
    }

    void drawnAt(long nowMs) {
        this.drawnAtMs = nowMs;
    }

    boolean isActive(long nowMs, long windowMs) {
        return !isGone() && nowMs - this.drawnAtMs <= windowMs;
    }

}
