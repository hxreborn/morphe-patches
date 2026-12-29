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

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@Implements(value = HostPlayer.class, isInAndroidSdk = false)
@SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
public final class HostPlayerShadow {

    @Implementation
    protected static boolean isMuted(Object player) {
        return ((FakePlayer) player).muted;
    }

    @Implementation
    protected static boolean isLive(Object player) {
        return ((FakePlayer) player).live;
    }

    @Implementation
    protected static boolean getPlayWhenReady(Object player) {
        return ((FakePlayer) player).playWhenReady;
    }

    @Implementation
    protected static float getVolume(Object player) {
        return ((FakePlayer) player).volume;
    }

    @Implementation
    protected static void setVolume(Object player, float volume) {
        ((FakePlayer) player).volume = volume;
    }

    @Implementation
    protected static void play(Object player) {
        ((FakePlayer) player).playWhenReady = true;
    }

    @Implementation
    protected static void pause(Object player) {
        ((FakePlayer) player).playWhenReady = false;
    }

    @Implementation
    protected static void seekToDefaultPosition(Object player) {
        ((FakePlayer) player).liveSeeks++;
    }

}
