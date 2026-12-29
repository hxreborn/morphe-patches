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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;

import app.hxreborn.extension.kick.PatchSettings;

final class CallPause implements Runnable {

    static final long CHECK_INTERVAL_MS = 500;

    private static final int QUIET_CHECKS_AFTER_CALL = 2;

    private final Context context;

    private final AudioManager audioManager;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Set<Object> playing = Collections.newSetFromMap(new WeakHashMap<>());

    private final Set<Object> paused = Collections.newSetFromMap(new WeakHashMap<>());

    private boolean checking;

    private boolean inCall;

    private int quietChecks;

    CallPause(Context context) {
        this.context = context;
        this.audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    boolean isEnabled() {
        return PatchSettings.isEnabled(this.context, PatchSettings.KEEP_PLAYING);
    }

    Iterable<Object> playing() {
        return this.playing;
    }

    void onPlaying(Object player) {
        this.paused.remove(player);
        this.playing.add(player);
        if (!this.checking) {
            this.checking = true;
            this.inCall = isCallActive();
            this.quietChecks = 0;
            scheduleCheck();
        }
    }

    @Override
    public void run() {
        if (isCallActive()) {
            this.quietChecks = 0;
            if (!this.inCall) {
                this.inCall = true;
                pausePlayers();
            }
        } else if (this.inCall && ++this.quietChecks == QUIET_CHECKS_AFTER_CALL) {
            this.inCall = false;
            resumePlayers();
        }
        forgetStoppedPlayers();
        this.checking = !this.playing.isEmpty() || !this.paused.isEmpty();
        if (this.checking) {
            scheduleCheck();
        }
    }

    private void scheduleCheck() {
        this.handler.postDelayed(this, CHECK_INTERVAL_MS);
    }

    private boolean isCallActive() {
        return this.audioManager.getMode() > AudioManager.MODE_NORMAL;
    }

    private void pausePlayers() {
        if (!isEnabled()) {
            return;
        }
        for (Object player : this.playing) {
            if (HostPlayer.getPlayWhenReady(player) && !HostPlayer.isMuted(player)) {
                HostPlayer.pause(player);
                this.paused.add(player);
            }
        }
    }

    private void resumePlayers() {
        List<Object> players = new ArrayList<>(this.paused);
        this.paused.clear();
        this.playing.addAll(players);
        for (Object player : players) {
            if (HostPlayer.isLive(player)) {
                HostPlayer.seekToDefaultPosition(player);
            }
            HostPlayer.play(player);
        }
    }

    private void forgetStoppedPlayers() {
        for (Iterator<Object> players = this.playing.iterator(); players.hasNext();) {
            if (!HostPlayer.getPlayWhenReady(players.next())) {
                players.remove();
            }
        }
    }

}
