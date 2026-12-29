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

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;

@SuppressWarnings("unused")
public final class StreamSound {

    private static final LoweredVolume LOWERED_VOLUME = new LoweredVolume();

    private static volatile CallPause callPause;

    private static volatile boolean lowersVolumeItself;

    private StreamSound() {
    }

    @TargetApi(Build.VERSION_CODES.O)
    @SuppressLint("UseRequiresApi")
    public static void configureFocusRequest(Context context, AudioFocusRequest.Builder request) {
        lowersVolumeItself = context != null && callPause(context).isEnabled();
        request.setWillPauseWhenDucked(lowersVolumeItself);
    }

    public static boolean handleFocusChange(int focusChange) {
        CallPause current = callPause;
        if (current == null) {
            return false;
        }
        if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
            if (lowersVolumeItself) {
                LOWERED_VOLUME.lower(current.playing());
            }
            return lowersVolumeItself;
        }
        LOWERED_VOLUME.restore();
        return focusChange <= AudioManager.AUDIOFOCUS_LOSS && current.isEnabled();
    }

    public static void onPlayingChanged(Context context, Object player, boolean playing) {
        if (playing) {
            callPause(context).onPlaying(player);
        }
    }

    private static CallPause callPause(Context context) {
        if (callPause == null) {
            callPause = new CallPause(context.getApplicationContext());
        }
        return callPause;
    }

}
