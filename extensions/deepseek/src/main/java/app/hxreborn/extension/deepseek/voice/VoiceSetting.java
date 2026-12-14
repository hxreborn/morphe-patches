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

import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum VoiceSetting {

    HOLD_DELAY("voice_hold_delay_ms", RestartPolicy.REQUIRED, false, null, "hx_deepseek_ic_touch",
            new MenuText("hx_deepseek_voice_hold_title", "Press-and-hold time"),
            new MenuText("hx_deepseek_voice_hold_description", "Hold before recording starts"), 100, 150, 250, 400,
            600, 800),

    RECORD_AFTER_RELEASE("voice_record_after_release_ms", RestartPolicy.LIVE, false, null, "hx_deepseek_ic_timer",
            new MenuText("hx_deepseek_voice_release_title", "Record after release"),
            new MenuText("hx_deepseek_voice_release_description", "Keep recording after release"), 0, 200, 400, 700,
            1000),

    SILENT_MICROPHONE_TIMEOUT("voice_silent_microphone_timeout_ms", RestartPolicy.LIVE, true, null,
            "hx_deepseek_ic_mic_off", new MenuText("hx_deepseek_voice_silent_title", "Silent microphone timeout"),
            new MenuText("hx_deepseek_voice_silent_description", "Wait before no sound error"), 0, 3000, 5000, 8000,
            12000),

    UPLOAD_BITRATE("voice_upload_bitrate", RestartPolicy.LIVE, false, VoiceUnit.KILOBIT, "hx_deepseek_ic_graphic_eq",
            new MenuText("hx_deepseek_voice_bitrate_title", "Voice upload bitrate"),
            new MenuText("hx_deepseek_voice_bitrate_description", "Bitrate of the voice upload"), 16000, 24000, 32000,
            64000);

    static final int APP_DEFAULT = -1;

    final String preferenceKey;

    final RestartPolicy policy;

    final String iconName;

    final MenuText title;

    final MenuText description;

    private final boolean zeroMeansOff;

    private final VoiceUnit fixedUnit;

    private final int[] presets;

    VoiceSetting(String preferenceKey, RestartPolicy policy, boolean zeroMeansOff, VoiceUnit fixedUnit,
            String iconName, MenuText title, MenuText description, int... presets) {
        this.preferenceKey = preferenceKey;
        this.policy = policy;
        this.zeroMeansOff = zeroMeansOff;
        this.fixedUnit = fixedUnit;
        this.iconName = iconName;
        this.title = title;
        this.description = description;
        this.presets = presets;
    }

    int saved() {
        return PatchSettings.integer(this.preferenceKey, APP_DEFAULT);
    }

    boolean isOverridden() {
        return saved() >= 0;
    }

    boolean save(int value) {
        boolean saved = PatchSettings.setInteger(this.preferenceKey, value);
        Log.i(PatchSettings.LOG_TAG, "Voice setting " + this.preferenceKey + " set to " + value + " saved=" + saved);
        return saved;
    }

    int[] presets() {
        return this.presets.clone();
    }

    boolean isOff(int value) {
        return this.zeroMeansOff && value == 0;
    }

    VoiceUnit unitFor(int value) {
        return (this.fixedUnit != null) ? this.fixedUnit : VoiceUnit.forDuration(value);
    }

}
