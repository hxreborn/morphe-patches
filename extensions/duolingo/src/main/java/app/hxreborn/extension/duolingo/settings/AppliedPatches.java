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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String ACCEPT_LAST_SPEAKING_TRY = "Accept last speaking try";

    public static final String UNLOCK_PREMIUM = "Unlock premium";

    public static final String DISABLE_DYNAMIC_APP_ICON = "Disable dynamic app icon";

    public static final String DISABLE_FORCED_UPDATE = "Disable forced update";

    public static final String DISABLE_TRACKING = "Disable tracking";

    public static final String ENABLE_DEBUG_MODE = "Enable debug mode";

    public static final String HIDE_SUGGESTED_FEED_POSTS = "Hide suggested feed posts";

    public static final String LINEAR_LESSON_PROGRESS = "Linear lesson progress";

    public static final String MUTE_CHARACTER_VOICES = "Mute character voices";

    public static final String PREVENT_SCREENSHOT_DETECTION = "Prevent screenshot detection";

    public static final String SHOW_KEYBOARD_BUTTON = "Show keyboard button";

    public static final String SKIP_AFTER_LESSON_PROMPTS = "Skip after-lesson prompts";

    public static final String SKIP_COLLECTED_PUZZLE_PIECES = "Skip collected puzzle pieces";

    public static final String UNLIMITED_RAMPUP_TIME = "Unlimited RampUp time";

    private static final List<String> KEYS = Collections.unmodifiableList(
            Arrays.asList("acceptLastSpeakingTry", "amoledDarkTheme", "disableDynamicAppIcon", "disableForcedUpdate",
                    "disableTracking", "enableDebugMode", "hideNavigationButtons", "hideSuggestedFeedPosts",
                    "linearLessonProgress", "muteCharacterVoices", "preventScreenshotDetection", "showKeyboardButton",
                    "skipAfterLessonPrompts", "skipCollectedPuzzlePieces", "unlimitedRampUpTime", "unlockPremium"));

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    public static List<String> keys() {
        return KEYS;
    }

    public static boolean isApplied(String key) {
        return name(key) != null;
    }

    public static String name(String key) {
        return metadata(key, false);
    }

    public static String description(String key) {
        return metadata(key, true);
    }

}
