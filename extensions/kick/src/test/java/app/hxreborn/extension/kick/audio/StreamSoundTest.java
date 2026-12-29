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

import android.app.Application;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.kick.PatchSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, shadows = HostPlayerShadow.class)
public class StreamSoundTest {

    private static final float ORIGINAL_VOLUME = 0.5f;

    private final Application application = RuntimeEnvironment.getApplication();

    private final FakePlayer player = new FakePlayer();

    @Before
    public void startPlaying() {
        ReflectionHelpers.setStaticField(StreamSound.class, "callPause", null);
        this.player.volume = ORIGINAL_VOLUME;
        StreamSound.onPlayingChanged(this.application, this.player, true);
    }

    @After
    public void clearSettings() {
        PatchSettings.preferences(this.application).edit().clear().commit();
    }

    @Test
    public void everyLossThatPausesIsHandled() {
        assertTrue(StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_LOSS));
        assertTrue(StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT));
        assertFalse(StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_GAIN));
    }

    @Test
    public void switchedOffLeavesEveryLossToTheHost() {
        PatchSettings.setEnabled(this.application, PatchSettings.KEEP_PLAYING, false);
        configuredRequest();

        assertFalse(StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_LOSS));
        assertFalse(StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT));
        assertFalse(StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK));
        assertEquals(ORIGINAL_VOLUME, this.player.volume, 0);
    }

    @Test
    public void volumeIsLoweredOnceAndRestored() {
        configuredRequest();

        assertTrue(StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK));
        assertTrue(StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK));
        assertEquals(ORIGINAL_VOLUME * LoweredVolume.LOWERED_SHARE, this.player.volume, 0);
        StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_GAIN);

        assertEquals(ORIGINAL_VOLUME, this.player.volume, 0);
    }

    @Test
    public void lastingLossRestoresALoweredVolume() {
        configuredRequest();
        StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK);

        StreamSound.handleFocusChange(AudioManager.AUDIOFOCUS_LOSS);

        assertEquals(ORIGINAL_VOLUME, this.player.volume, 0);
    }

    @Test
    public void focusRequestOptsOutOfTheSystemFade() {
        assertTrue(configuredRequest().willPauseWhenDucked());
    }

    @Test
    public void switchedOffKeepsTheHostRequest() {
        PatchSettings.setEnabled(this.application, PatchSettings.KEEP_PLAYING, false);

        assertFalse(configuredRequest().willPauseWhenDucked());
    }

    private AudioFocusRequest configuredRequest() {
        AudioFocusRequest.Builder request = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setOnAudioFocusChangeListener(focusChange -> {
            });
        StreamSound.configureFocusRequest(this.application, request);
        return request.build();
    }

}
