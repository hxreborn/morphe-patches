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

import java.time.Duration;

import android.app.Application;
import android.content.Context;
import android.media.AudioManager;
import android.os.Looper;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.kick.PatchSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, shadows = HostPlayerShadow.class)
public class CallPauseTest {

    private static final Duration SEVERAL_CHECKS = Duration.ofMillis(CallPause.CHECK_INTERVAL_MS * 4);

    private final Application application = RuntimeEnvironment.getApplication();

    private final AudioManager audioManager = (AudioManager) this.application.getSystemService(Context.AUDIO_SERVICE);

    private final CallPause callPause = new CallPause(this.application);

    private final FakePlayer player = new FakePlayer();

    @After
    public void clearSettings() {
        PatchSettings.preferences(this.application).edit().clear().commit();
    }

    @Test
    public void ringingPausesUntilTheCallEnds() {
        this.callPause.onPlaying(this.player);

        changeMode(AudioManager.MODE_RINGTONE);
        assertFalse(this.player.playWhenReady);
        changeMode(AudioManager.MODE_IN_CALL);
        assertFalse(this.player.playWhenReady);
        changeMode(AudioManager.MODE_NORMAL);

        assertTrue(this.player.playWhenReady);
        assertEquals(1, this.player.liveSeeks);
    }

    @Test
    public void callOfAnotherAppPausesToo() {
        this.callPause.onPlaying(this.player);

        changeMode(AudioManager.MODE_IN_COMMUNICATION);

        assertFalse(this.player.playWhenReady);
    }

    @Test
    public void pastBroadcastKeepsItsPosition() {
        this.player.live = false;
        this.callPause.onPlaying(this.player);

        changeMode(AudioManager.MODE_IN_CALL);
        changeMode(AudioManager.MODE_NORMAL);

        assertTrue(this.player.playWhenReady);
        assertEquals(0, this.player.liveSeeks);
    }

    @Test
    public void playerPausedBeforeTheCallStaysPaused() {
        this.callPause.onPlaying(this.player);
        this.player.playWhenReady = false;

        changeMode(AudioManager.MODE_IN_CALL);
        changeMode(AudioManager.MODE_NORMAL);

        assertFalse(this.player.playWhenReady);
    }

    @Test
    public void mutedPlayerKeepsPlayingDuringACall() {
        this.player.muted = true;
        this.callPause.onPlaying(this.player);

        changeMode(AudioManager.MODE_IN_CALL);

        assertTrue(this.player.playWhenReady);
    }

    @Test
    public void playerStartedDuringACallIsNotPausedAgain() {
        this.audioManager.setMode(AudioManager.MODE_IN_CALL);

        this.callPause.onPlaying(this.player);
        checkSeveralTimes();

        assertTrue(this.player.playWhenReady);
    }

    @Test
    public void onlyTheAudiblePlayerOfTwoIsPaused() {
        FakePlayer mutedPreview = new FakePlayer();
        mutedPreview.muted = true;
        this.callPause.onPlaying(this.player);
        this.callPause.onPlaying(mutedPreview);

        changeMode(AudioManager.MODE_IN_CALL);
        changeMode(AudioManager.MODE_NORMAL);

        assertTrue(this.player.playWhenReady);
        assertEquals(1, this.player.liveSeeks);
        assertEquals(0, mutedPreview.liveSeeks);
    }

    @Test
    public void switchedOffLeavesTheCallToTheHost() {
        PatchSettings.setEnabled(this.application, PatchSettings.KEEP_PLAYING, false);
        this.callPause.onPlaying(this.player);

        changeMode(AudioManager.MODE_IN_CALL);

        assertTrue(this.player.playWhenReady);
    }

    private void changeMode(int mode) {
        this.audioManager.setMode(mode);
        checkSeveralTimes();
    }

    private static void checkSeveralTimes() {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(SEVERAL_CHECKS);
    }

}
