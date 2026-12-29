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

final class HostPlayer {

    private HostPlayer() {
    }

    static boolean isMuted(Object player) {
        return false;
    }

    static boolean isLive(Object player) {
        return false;
    }

    static boolean getPlayWhenReady(Object player) {
        return false;
    }

    static float getVolume(Object player) {
        return 0;
    }

    static void setVolume(Object player, float volume) {
    }

    static void play(Object player) {
    }

    static void pause(Object player) {
    }

    static void seekToDefaultPosition(Object player) {
    }

}
