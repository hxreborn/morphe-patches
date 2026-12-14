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

import android.content.SharedPreferences;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class VoiceRecordingTiming {

    private VoiceRecordingTiming() {
    }

    public static boolean containsHoldDelay(SharedPreferences host, String key) {
        return contains(VoiceSetting.HOLD_DELAY, host, key);
    }

    public static int readHoldDelay(SharedPreferences host, String key) {
        return read(VoiceSetting.HOLD_DELAY, host, key);
    }

    public static boolean containsRecordAfterRelease(SharedPreferences host, String key) {
        return contains(VoiceSetting.RECORD_AFTER_RELEASE, host, key);
    }

    public static int readRecordAfterRelease(SharedPreferences host, String key) {
        return read(VoiceSetting.RECORD_AFTER_RELEASE, host, key);
    }

    public static boolean containsSilentMicrophoneTimeout(SharedPreferences host, String key) {
        return contains(VoiceSetting.SILENT_MICROPHONE_TIMEOUT, host, key);
    }

    public static int readSilentMicrophoneTimeout(SharedPreferences host, String key) {
        return read(VoiceSetting.SILENT_MICROPHONE_TIMEOUT, host, key);
    }

    public static boolean containsUploadBitrate(SharedPreferences host, String key) {
        return contains(VoiceSetting.UPLOAD_BITRATE, host, key);
    }

    public static int readUploadBitrate(SharedPreferences host, String key) {
        return read(VoiceSetting.UPLOAD_BITRATE, host, key);
    }

    static boolean contains(VoiceSetting setting, SharedPreferences host, String key) {
        return chosen(setting) >= 0 || host.contains(key);
    }

    static int read(VoiceSetting setting, SharedPreferences host, String key) {
        int value = chosen(setting);
        return (value >= 0) ? value : host.getInt(key, 0);
    }

    private static int chosen(VoiceSetting setting) {
        boolean active = AppliedPatches.voiceRecordingTiming() && !PatchSettings.paused();
        return active ? setting.saved() : VoiceSetting.APP_DEFAULT;
    }

}
