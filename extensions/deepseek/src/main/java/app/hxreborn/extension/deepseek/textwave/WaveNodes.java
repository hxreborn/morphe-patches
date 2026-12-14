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
package app.hxreborn.extension.deepseek.textwave;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

final class WaveNodes {

    static final int MAX_NODES = 64;

    private final List<WaveNode> nodes = new ArrayList<>();

    void touch(Runnable node, long nowMs) {
        Iterator<WaveNode> iterator = this.nodes.iterator();
        while (iterator.hasNext()) {
            WaveNode tracked = iterator.next();
            if (tracked.isGone()) {
                iterator.remove();
                continue;
            }
            if (tracked.tracks(node)) {
                tracked.drawnAt(nowMs);
                return;
            }
        }
        if (this.nodes.size() >= MAX_NODES) {
            this.nodes.remove(0);
        }
        this.nodes.add(new WaveNode(node, nowMs));
    }

    boolean hasActive(long nowMs, long windowMs) {
        for (WaveNode tracked : this.nodes) {
            if (tracked.isActive(nowMs, windowMs)) {
                return true;
            }
        }
        return false;
    }

    void invalidateActive(long nowMs, long windowMs) {
        for (WaveNode tracked : this.nodes) {
            Runnable node = tracked.get();
            if (node != null && tracked.isActive(nowMs, windowMs)) {
                node.run();
            }
        }
    }

}
