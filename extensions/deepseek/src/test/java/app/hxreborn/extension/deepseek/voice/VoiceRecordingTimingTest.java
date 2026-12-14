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
package app.hxreborn.extension.deepseek.voice;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class VoiceRecordingTimingTest {

    private static final String HOST_KEY = "kv_settings_record_stop_delay_ms";

    private static final int HOST_VALUE = 700;

    private static final int CHOSEN_VALUE = 1000;

    private SharedPreferences host;

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        this.host = RuntimeEnvironment.getApplication().getSharedPreferences("host", Context.MODE_PRIVATE);
        this.host.edit().clear().commit();
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
        this.host.edit().clear().commit();
    }

    @Test
    @Config(shadows = AppliedVoiceRecordingTiming.class)
    public void followTheHostValueWhenNothingIsChosen() {
        this.host.edit().putInt(HOST_KEY, HOST_VALUE).commit();

        Assert.assertTrue(VoiceRecordingTiming.containsRecordAfterRelease(this.host, HOST_KEY));
        Assert.assertEquals(HOST_VALUE, VoiceRecordingTiming.readRecordAfterRelease(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedVoiceRecordingTiming.class)
    public void reportNoValueWhenNeitherSideHasOne() {
        Assert.assertFalse(VoiceRecordingTiming.containsRecordAfterRelease(this.host, HOST_KEY));
        Assert.assertEquals(0, VoiceRecordingTiming.readRecordAfterRelease(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedVoiceRecordingTiming.class)
    public void answerWithTheChosenValueOverTheHostValue() {
        this.host.edit().putInt(HOST_KEY, HOST_VALUE).commit();
        VoiceSetting.RECORD_AFTER_RELEASE.save(CHOSEN_VALUE);

        Assert.assertTrue(VoiceRecordingTiming.containsRecordAfterRelease(this.host, HOST_KEY));
        Assert.assertEquals(CHOSEN_VALUE, VoiceRecordingTiming.readRecordAfterRelease(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedVoiceRecordingTiming.class)
    public void answerWithAChosenZeroWhenTheHostHasNoValue() {
        VoiceSetting.RECORD_AFTER_RELEASE.save(0);

        Assert.assertTrue(VoiceRecordingTiming.containsRecordAfterRelease(this.host, HOST_KEY));
        Assert.assertEquals(0, VoiceRecordingTiming.readRecordAfterRelease(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedVoiceRecordingTiming.class)
    public void followTheHostValueAfterChoosingTheAppDefault() {
        this.host.edit().putInt(HOST_KEY, HOST_VALUE).commit();
        VoiceSetting.RECORD_AFTER_RELEASE.save(CHOSEN_VALUE);
        VoiceSetting.RECORD_AFTER_RELEASE.save(VoiceSetting.APP_DEFAULT);

        Assert.assertEquals(HOST_VALUE, VoiceRecordingTiming.readRecordAfterRelease(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedVoiceRecordingTiming.class)
    public void keepEachChoiceOnItsOwnSite() {
        VoiceSetting.HOLD_DELAY.save(600);

        Assert.assertEquals(600, VoiceRecordingTiming.readHoldDelay(this.host, HOST_KEY));
        Assert.assertEquals(0, VoiceRecordingTiming.readUploadBitrate(this.host, HOST_KEY));
        Assert.assertFalse(VoiceRecordingTiming.containsSilentMicrophoneTimeout(this.host, HOST_KEY));
    }

    @Test
    public void followTheHostValueWhenThePatchIsNotApplied() {
        this.host.edit().putInt(HOST_KEY, HOST_VALUE).commit();
        VoiceSetting.RECORD_AFTER_RELEASE.save(CHOSEN_VALUE);

        Assert.assertEquals(HOST_VALUE, VoiceRecordingTiming.readRecordAfterRelease(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedVoiceRecordingTiming.class)
    public void writeNothingToTheHostStore() {
        VoiceSetting.RECORD_AFTER_RELEASE.save(CHOSEN_VALUE);
        VoiceRecordingTiming.containsRecordAfterRelease(this.host, HOST_KEY);
        VoiceRecordingTiming.readRecordAfterRelease(this.host, HOST_KEY);

        Assert.assertTrue(this.host.getAll().isEmpty());
    }

    @Test
    @Config(shadows = AppliedVoiceRecordingTiming.class)
    public void forgetEveryChoiceAfterReset() {
        VoiceSetting.UPLOAD_BITRATE.save(16000);
        PatchSettings.resetToDefaults();

        Assert.assertFalse(VoiceSetting.UPLOAD_BITRATE.isOverridden());
        Assert.assertFalse(VoiceRecordingTiming.containsUploadBitrate(this.host, HOST_KEY));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedVoiceRecordingTiming {

        @Implementation
        protected static boolean voiceRecordingTiming() {
            return true;
        }

    }

}
