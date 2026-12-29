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
package app.hxreborn.extension.duolingo.settings;

import android.content.Context;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatchSetting implements PatchSwitch {

    UNLOCK_PREMIUM(SettingSection.LEARNING, "unlockPremium", AppliedPatches.UNLOCK_PREMIUM, "hx_duolingo_ic_premium",
            RestartPolicy.REQUIRED),

    SKIP_AFTER_LESSON_PROMPTS(SettingSection.LEARNING, "skipAfterLessonPrompts",
            AppliedPatches.SKIP_AFTER_LESSON_PROMPTS, "hx_duolingo_ic_after_lesson", RestartPolicy.LIVE),

    SKIP_STREAK_AND_LEAGUE_SCREENS(SettingSection.LEARNING, "skipAfterLessonPrompts",
            PatchSettings.SKIP_STREAK_AND_LEAGUE_KEY, "hx_duolingo_ic_streak", RestartPolicy.LIVE) {

        @Override
        public String patchName() {
            return "Skip streak and league screens";
        }

        @Override
        public String description(Context context) {
            return "Goes straight on after a lesson and keeps reward screens";
        }

    },

    ACCEPT_LAST_SPEAKING_TRY(SettingSection.LEARNING, "acceptLastSpeakingTry", AppliedPatches.ACCEPT_LAST_SPEAKING_TRY,
            "hx_duolingo_ic_speaking", RestartPolicy.LIVE),

    LINEAR_LESSON_PROGRESS(SettingSection.LEARNING, "linearLessonProgress", AppliedPatches.LINEAR_LESSON_PROGRESS,
            "hx_duolingo_ic_progress", RestartPolicy.LIVE),

    SKIP_COLLECTED_PUZZLE_PIECES(SettingSection.LEARNING, "skipCollectedPuzzlePieces",
            AppliedPatches.SKIP_COLLECTED_PUZZLE_PIECES, "hx_duolingo_ic_puzzle", RestartPolicy.LIVE),

    PREVENT_SCREENSHOT_DETECTION(SettingSection.LEARNING, "preventScreenshotDetection",
            AppliedPatches.PREVENT_SCREENSHOT_DETECTION, "hx_duolingo_ic_screenshot", RestartPolicy.LIVE),

    SHOW_KEYBOARD_BUTTON(SettingSection.LEARNING, "showKeyboardButton", AppliedPatches.SHOW_KEYBOARD_BUTTON,
            "hx_duolingo_ic_keyboard", RestartPolicy.LIVE),

    MUTE_CHARACTER_VOICES(SettingSection.LEARNING, "muteCharacterVoices", AppliedPatches.MUTE_CHARACTER_VOICES,
            "hx_duolingo_ic_voice", RestartPolicy.LIVE),

    UNLIMITED_RAMPUP_TIME(SettingSection.LEARNING, "unlimitedRampUpTime", AppliedPatches.UNLIMITED_RAMPUP_TIME,
            "hx_duolingo_ic_rampup", RestartPolicy.LIVE),

    HIDE_SUGGESTED_FEED_POSTS(SettingSection.APP, "hideSuggestedFeedPosts", AppliedPatches.HIDE_SUGGESTED_FEED_POSTS,
            "hx_duolingo_ic_feed", RestartPolicy.REQUIRED),

    DISABLE_DYNAMIC_APP_ICON(SettingSection.APP, "disableDynamicAppIcon", AppliedPatches.DISABLE_DYNAMIC_APP_ICON,
            "hx_duolingo_ic_dynamic_icon", RestartPolicy.LIVE),

    DISABLE_FORCED_UPDATE(SettingSection.APP, "disableForcedUpdate", AppliedPatches.DISABLE_FORCED_UPDATE,
            "hx_duolingo_ic_update", RestartPolicy.REQUIRED),

    ENABLE_DEBUG_MODE(SettingSection.APP, "enableDebugMode", AppliedPatches.ENABLE_DEBUG_MODE, "hx_duolingo_ic_debug",
            RestartPolicy.REQUIRED),

    DISABLE_TRACKING(SettingSection.APP, "disableTracking", AppliedPatches.DISABLE_TRACKING, "hx_duolingo_ic_tracking",
            RestartPolicy.REQUIRED, "Ad permissions and ad IDs come back only when you patch again without it"),

    AMOLED_DARK_THEME(SettingSection.APP, "amoledDarkTheme", PatchSettings.AMOLED_DARK_THEME_KEY,
            "hx_duolingo_ic_theme", RestartPolicy.REQUIRED,
            "The widget placeholder and parts of notifications only change when you patch again without it");

    final SettingSection section;

    private final String patch;

    private final String key;

    private final String iconName;

    private final RestartPolicy restartPolicy;

    private final String repatchNote;

    PatchSetting(SettingSection section, String patch, String key, String iconName, RestartPolicy restartPolicy) {
        this(section, patch, key, iconName, restartPolicy, null);
    }

    PatchSetting(SettingSection section, String patch, String key, String iconName, RestartPolicy restartPolicy,
            String repatchNote) {
        this.section = section;
        this.patch = patch;
        this.key = key;
        this.iconName = iconName;
        this.restartPolicy = restartPolicy;
        this.repatchNote = repatchNote;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.patch);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.patch);
    }

    @Override
    public String description(Context context) {
        String description = AppliedPatches.description(this.patch);
        return (this.repatchNote != null) ? description + "\n" + this.repatchNote : description;
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(this.key, PatchSettings.defaultEnabled(this.key));
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(this.key, enabled);
    }

}
