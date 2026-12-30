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

import java.util.HashMap;
import java.util.Map;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@SuppressWarnings("unused")
@Implements(AppliedPatches.class)
public final class EveryPatchApplied {

    private static final Map<String, String[]> PATCHES = new HashMap<>();

    static {
        PATCHES.put("unlockPremium", new String[] { "Unlock premium",
                "Unlocks Super, removes ads and keeps energy full. Video calls do not work." });
        PATCHES.put("acceptLastSpeakingTry",
                new String[] { "Accept last speaking try", "Injected acceptLastSpeakingTry description." });
        PATCHES.put("amoledDarkTheme",
                new String[] { "AMOLED dark theme", "Replaces the dark theme background with pure black." });
        PATCHES.put("disableDynamicAppIcon",
                new String[] { "Disable dynamic app icon", "Keeps the default launcher icon." });
        PATCHES.put("disableForcedUpdate",
                new String[] { "Disable forced update",
                        "Replaces the screen that blocks an outdated app with a daily reminder. "
                                + "Features Duolingo drops for old versions can still fail." });
        PATCHES.put("disableTracking",
                new String[] { "Disable tracking", "Stops analytics, crash reports and ad attribution. "
                        + "Removes the advertising ID permission." });
        PATCHES.put("enableDebugMode", new String[] { "Enable debug mode", "Injected enableDebugMode description." });
        PATCHES.put("hideNavigationButtons",
                new String[] { "Hide navigation buttons", "Injected hideNavigationButtons description." });
        PATCHES.put("hideSuggestedFeedPosts",
                new String[] { "Hide suggested feed posts", "Injected hideSuggestedFeedPosts description." });
        PATCHES.put("linearLessonProgress",
                new String[] { "Linear lesson progress", "Injected linearLessonProgress description." });
        PATCHES.put("muteCharacterVoices",
                new String[] { "Mute character voices", "Injected muteCharacterVoices description." });
        PATCHES.put("preventScreenshotDetection",
                new String[] { "Prevent screenshot detection", "Injected preventScreenshotDetection description." });
        PATCHES.put("showKeyboardButton",
                new String[] { "Show keyboard button", "Adds the keyboard button to word bank translations. "
                        + "They open with the keyboard or the word bank, whichever you picked last." });
        PATCHES.put("skipAfterLessonPrompts",
                new String[] { "Skip after-lesson prompts", "Injected skipAfterLessonPrompts description." });
        PATCHES.put("skipCollectedPuzzlePieces",
                new String[] { "Skip collected puzzle pieces", "Injected skipCollectedPuzzlePieces description." });
        PATCHES.put("unlimitedRampUpTime", new String[] { "Unlimited RampUp time",
                "Holds the RampUp timer at one hour. Turn it on in the patches menu." });
    }

    @Implementation
    public static String metadata(String key, boolean description) {
        String[] patch = PATCHES.get(key);
        return (patch != null) ? patch[description ? 1 : 0] : null;
    }

}
