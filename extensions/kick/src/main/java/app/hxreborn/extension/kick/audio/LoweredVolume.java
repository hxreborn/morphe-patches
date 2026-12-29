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
package app.hxreborn.extension.kick.audio;

import java.util.Map;
import java.util.WeakHashMap;

final class LoweredVolume {

    static final float LOWERED_SHARE = 0.2f;

    private final Map<Object, Float> originalVolumes = new WeakHashMap<>();

    void lower(Iterable<Object> players) {
        for (Object player : players) {
            if (!HostPlayer.isMuted(player) && !this.originalVolumes.containsKey(player)) {
                float volume = HostPlayer.getVolume(player);
                this.originalVolumes.put(player, volume);
                HostPlayer.setVolume(player, volume * LOWERED_SHARE);
            }
        }
    }

    void restore() {
        for (Map.Entry<Object, Float> original : this.originalVolumes.entrySet()) {
            HostPlayer.setVolume(original.getKey(), original.getValue());
        }
        this.originalVolumes.clear();
    }

}
