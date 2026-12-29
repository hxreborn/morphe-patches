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
package app.hxreborn.extension.duolingo;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.duolingo.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxDuolingo";

    public static final String PREFERENCES_NAME = "hx_duolingo_patches";

    public static final String AMOLED_DARK_THEME_KEY = "amoled_dark_theme";

    public static final String HIDE_QUESTS_KEY = "hide_navigation_tab_quests";

    public static final String HIDE_LEAGUES_KEY = "hide_navigation_tab_leagues";

    public static final String HIDE_FEED_KEY = "hide_navigation_tab_feed";

    public static final String HIDE_SHOP_KEY = "hide_navigation_tab_shop";

    public static final String HIDE_SUPER_KEY = "hide_navigation_tab_super";

    public static final String SKIP_STREAK_AND_LEAGUE_KEY = "skip_streak_and_league_screens";

    private static final List<String> SWITCH_KEYS = Arrays.asList(AppliedPatches.UNLOCK_PREMIUM,
            AppliedPatches.ACCEPT_LAST_SPEAKING_TRY, AppliedPatches.DISABLE_DYNAMIC_APP_ICON,
            AppliedPatches.DISABLE_FORCED_UPDATE, AppliedPatches.DISABLE_TRACKING, AppliedPatches.ENABLE_DEBUG_MODE,
            AppliedPatches.HIDE_SUGGESTED_FEED_POSTS, AppliedPatches.LINEAR_LESSON_PROGRESS,
            AppliedPatches.MUTE_CHARACTER_VOICES, AppliedPatches.PREVENT_SCREENSHOT_DETECTION,
            AppliedPatches.SHOW_KEYBOARD_BUTTON, AppliedPatches.SKIP_AFTER_LESSON_PROMPTS,
            AppliedPatches.SKIP_COLLECTED_PUZZLE_PIECES, AppliedPatches.UNLIMITED_RAMPUP_TIME, AMOLED_DARK_THEME_KEY,
            HIDE_QUESTS_KEY, HIDE_LEAGUES_KEY, HIDE_FEED_KEY, HIDE_SHOP_KEY, HIDE_SUPER_KEY,
            SKIP_STREAK_AND_LEAGUE_KEY);

    private static final Set<String> OFF_BY_DEFAULT = new HashSet<>(
            Arrays.asList(AppliedPatches.ENABLE_DEBUG_MODE, AppliedPatches.HIDE_SUGGESTED_FEED_POSTS,
                    AppliedPatches.MUTE_CHARACTER_VOICES, AppliedPatches.UNLIMITED_RAMPUP_TIME, HIDE_QUESTS_KEY,
                    HIDE_LEAGUES_KEY, HIDE_FEED_KEY, HIDE_SHOP_KEY, HIDE_SUPER_KEY, SKIP_STREAK_AND_LEAGUE_KEY));

    private static final int UNLIMITED_RAMPUP_SECONDS = 3600;

    private static final float SILENT = 0f;

    private static final float FULL_VOLUME = 1f;

    private static volatile boolean updateRequired;

    private static volatile boolean stepByStepLevel;

    private static volatile boolean nextVoiceMuted;

    private static volatile boolean voiceMuted;

    private static volatile boolean voiceVolumeChanged;

    private PatchSettings() {
    }

    public static boolean isPremiumUnlocked() {
        return isFeatureEnabled(AppliedPatches.isApplied("unlockPremium"), AppliedPatches.UNLOCK_PREMIUM);
    }

    public static int energyOrMax(int energy, int maxEnergy) {
        return isPremiumUnlocked() ? maxEnergy : energy;
    }

    public static boolean isDynamicAppIconDisabled() {
        return isFeatureEnabled(AppliedPatches.isApplied("disableDynamicAppIcon"),
                AppliedPatches.DISABLE_DYNAMIC_APP_ICON);
    }

    public static boolean isAmoledThemeEnabled() {
        return isFeatureEnabled(AppliedPatches.isApplied("amoledDarkTheme"), AMOLED_DARK_THEME_KEY);
    }

    public static boolean isTrackingDisabled() {
        return isFeatureEnabled(AppliedPatches.isApplied("disableTracking"), AppliedPatches.DISABLE_TRACKING);
    }

    public static boolean isDebugModeEnabled() {
        return isFeatureEnabled(AppliedPatches.isApplied("enableDebugMode"), AppliedPatches.ENABLE_DEBUG_MODE);
    }

    public static boolean areSuggestedFeedPostsHidden() {
        return isFeatureEnabled(AppliedPatches.isApplied("hideSuggestedFeedPosts"),
                AppliedPatches.HIDE_SUGGESTED_FEED_POSTS);
    }

    public static boolean areAfterLessonPromptsSkipped() {
        return isFeatureEnabled(AppliedPatches.isApplied("skipAfterLessonPrompts"),
                AppliedPatches.SKIP_AFTER_LESSON_PROMPTS);
    }

    public static boolean areStreakAndLeagueScreensSkipped() {
        return isFeatureEnabled(AppliedPatches.isApplied("skipAfterLessonPrompts"), SKIP_STREAK_AND_LEAGUE_KEY);
    }

    public static boolean isScreenshotDetectionPrevented() {
        return isFeatureEnabled(AppliedPatches.isApplied("preventScreenshotDetection"),
                AppliedPatches.PREVENT_SCREENSHOT_DETECTION);
    }

    public static boolean areCollectedPuzzlePiecesSkipped() {
        return isFeatureEnabled(AppliedPatches.isApplied("skipCollectedPuzzlePieces"),
                AppliedPatches.SKIP_COLLECTED_PUZZLE_PIECES);
    }

    public static boolean isLastSpeakingTryAccepted() {
        return isFeatureEnabled(AppliedPatches.isApplied("acceptLastSpeakingTry"),
                AppliedPatches.ACCEPT_LAST_SPEAKING_TRY);
    }

    public static boolean isLessonProgressLinear() {
        return isFeatureEnabled(AppliedPatches.isApplied("linearLessonProgress"),
                AppliedPatches.LINEAR_LESSON_PROGRESS);
    }

    public static boolean isKeyboardButtonShown() {
        return isFeatureEnabled(AppliedPatches.isApplied("showKeyboardButton"), AppliedPatches.SHOW_KEYBOARD_BUTTON);
    }

    public static boolean areCharacterVoicesMuted() {
        return isFeatureEnabled(AppliedPatches.isApplied("muteCharacterVoices"), AppliedPatches.MUTE_CHARACTER_VOICES);
    }

    public static void onExerciseOpened(boolean inStepByStepLevel) {
        stepByStepLevel = inStepByStepLevel;
    }

    public static void onMathVoice() {
        nextVoiceMuted = !stepByStepLevel && areCharacterVoicesMuted();
    }

    public static void onChessVoice() {
        nextVoiceMuted = areCharacterVoicesMuted();
    }

    public static void onVoiceStart() {
        voiceMuted = nextVoiceMuted;
        nextVoiceMuted = false;
        if (voiceMuted) {
            voiceVolumeChanged = true;
        }
    }

    public static boolean isVoiceVolumeChanged() {
        return voiceVolumeChanged;
    }

    public static float voiceVolume() {
        return voiceMuted ? SILENT : FULL_VOLUME;
    }

    public static int rampUpSecondsOrUnlimited(int seconds) {
        return isFeatureEnabled(AppliedPatches.isApplied("unlimitedRampUpTime"), AppliedPatches.UNLIMITED_RAMPUP_TIME)
                ? UNLIMITED_RAMPUP_SECONDS : seconds;
    }

    public static boolean isForcedUpdateDisabled() {
        return isFeatureEnabled(AppliedPatches.isApplied("disableForcedUpdate"), AppliedPatches.DISABLE_FORCED_UPDATE);
    }

    public static Integer minimumVersionOrNull(Integer minimumVersion) {
        return isForcedUpdateDisabled() ? null : minimumVersion;
    }

    public static int requiredVersion(Integer minimumVersion, int installedVersion) {
        boolean required = isForcedUpdateDisabled() && minimumVersion != null && minimumVersion > installedVersion;
        updateRequired = required;
        return required ? minimumVersion : 0;
    }

    public static int updateReminderMessage(int message, int unsupportedMessage) {
        return updateRequired ? unsupportedMessage : message;
    }

    static boolean isFeatureEnabled(boolean patched, String key) {
        return patched && isEnabled(key, defaultEnabled(key));
    }

    public static boolean defaultEnabled(String key) {
        return !OFF_BY_DEFAULT.contains(key);
    }

    public static boolean isEnabled(String key, boolean fallback) {
        SharedPreferences preferences = preferences();
        return (preferences != null) ? preferences.getBoolean(key, fallback) : fallback;
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(String key, boolean enabled) {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static void resetToDefaults() {
        SharedPreferences preferences = preferences();
        if (preferences == null) {
            return;
        }
        SharedPreferences.Editor editor = preferences.edit();
        for (String key : SWITCH_KEYS) {
            editor.putBoolean(key, defaultEnabled(key));
        }
        editor.commit();
    }

    private static SharedPreferences preferences() {
        Context context = Utils.getContext();
        return (context != null) ? context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE) : null;
    }

}
