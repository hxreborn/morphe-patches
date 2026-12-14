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

import java.util.HashSet;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public final class VoiceSettingTest {

    @Test
    public void showWholeSecondsInSeconds() {
        Assert.assertEquals(VoiceUnit.SECOND, VoiceSetting.RECORD_AFTER_RELEASE.unitFor(1000));
        Assert.assertEquals(12, VoiceUnit.SECOND.amount(12000));
    }

    @Test
    public void showPartialSecondsInMilliseconds() {
        Assert.assertEquals(VoiceUnit.MILLISECOND, VoiceSetting.HOLD_DELAY.unitFor(250));
        Assert.assertEquals(VoiceUnit.MILLISECOND, VoiceSetting.HOLD_DELAY.unitFor(1500));
        Assert.assertEquals(700, VoiceUnit.MILLISECOND.amount(700));
    }

    @Test
    public void showZeroInMilliseconds() {
        Assert.assertEquals(VoiceUnit.MILLISECOND, VoiceSetting.RECORD_AFTER_RELEASE.unitFor(0));
    }

    @Test
    public void showBitrateInKilobits() {
        Assert.assertEquals(VoiceUnit.KILOBIT, VoiceSetting.UPLOAD_BITRATE.unitFor(24000));
        Assert.assertEquals(16, VoiceUnit.KILOBIT.amount(16000));
    }

    @Test
    public void callZeroOffOnlyForTheSilentMicrophoneTimeout() {
        Assert.assertTrue(VoiceSetting.SILENT_MICROPHONE_TIMEOUT.isOff(0));
        Assert.assertFalse(VoiceSetting.SILENT_MICROPHONE_TIMEOUT.isOff(3000));
        Assert.assertFalse(VoiceSetting.RECORD_AFTER_RELEASE.isOff(0));
    }

    @Test
    public void keepEveryPresetNonNegativeAndAscending() {
        for (VoiceSetting setting : VoiceSetting.values()) {
            int previous = -1;
            for (int preset : setting.presets()) {
                Assert.assertTrue(setting.name(), preset > previous);
                previous = preset;
            }
        }
    }

    @Test
    public void giveEverySettingItsOwnPreferenceKey() {
        Set<String> keys = new HashSet<>();
        for (VoiceSetting setting : VoiceSetting.values()) {
            Assert.assertTrue(setting.name(), keys.add(setting.preferenceKey));
        }
    }

}
