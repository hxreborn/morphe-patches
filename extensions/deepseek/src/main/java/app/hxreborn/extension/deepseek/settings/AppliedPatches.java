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
package app.hxreborn.extension.deepseek.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String ACCOUNT_SWITCHER = "accountSwitcher";

    public static final String AMOLED_THEME = "amoledTheme";

    public static final String ANIMATED_REPLY_TEXT_WAVE = "animatedReplyTextWave";

    public static final String ATTACH_LONG_PASTED_TEXT = "attachLongPastedText";

    public static final String AUTO_CONTINUE = "autoContinue";

    public static final String BACKGROUND_REPLIES = "backgroundReplies";

    public static final String CHAT_BEHAVIOR_OPTIONS = "chatBehaviorOptions";

    public static final String CHAT_STATISTICS = "chatStatistics";

    public static final String CHAT_WALLPAPER = "chatWallpaper";

    public static final String CHOOSE_LAUNCHER_ICON = "chooseLauncherIcon";

    public static final String CLEAR_OLD_CACHED_IMAGES = "clearOldCachedImages";

    public static final String CONTINUE_IN_NEW_CHAT = "continueInNewChat";

    public static final String COPY_REPLY_AS_MARKDOWN = "copyReplyAsMarkdown";

    public static final String COPY_REPLY_REASONING = "copyReplyReasoning";

    public static final String CUSTOM_ACCENT_COLOR = "customAccentColor";

    public static final String CUSTOM_ASSISTANT_AVATAR = "customAssistantAvatar";

    public static final String CUSTOM_GREETING = "customGreeting";

    public static final String CUSTOM_INSTRUCTIONS = "customInstructions";

    public static final String CUSTOM_USER_MESSAGE_COLOR = "customUserMessageColor";

    public static final String DISABLE_ROOT_CHECKS = "disableRootChecks";

    public static final String DISABLE_TRACKING = "disableTracking";

    public static final String DISABLE_UPDATE_PROMPTS = "disableUpdatePrompts";

    public static final String EXPORT_CHAT_BACKUP = "exportChatBackup";

    public static final String GMS_CORE_SUPPORT = "gmsCoreSupport";

    public static final String KEEP_CHATS_OUT_OF_TRAINING = "keepChatsOutOfTraining";

    public static final String KEYWORD_RAIN = "keywordRain";

    public static final String LIFT_ATTACHMENT_LIMITS = "liftAttachmentLimits";

    public static final String LIFT_EDIT_AND_REGENERATE_LIMITS = "liftEditAndRegenerateLimits";

    public static final String LOCAL_API = "localApi";

    public static final String LOGIN_SCREEN_PATCHES_BUTTON = "loginScreenPatchesButton";

    public static final String MESSAGE_DETAILS = "messageDetails";

    public static final String REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS = "removeAttachmentPromptSuggestions";

    public static final String REMOVE_MODEL_SWITCH_SUGGESTIONS = "removeModelSwitchSuggestions";

    public static final String SAVE_CHAT_AS_MARKDOWN = "saveChatAsMarkdown";

    public static final String SHOW_EXPERT_AND_VISION_MODELS = "showExpertAndVisionModels";

    public static final String SHOW_MODEL_NAME_ON_REPLIES = "showModelNameOnReplies";

    public static final String SPIN_HOME_WHALE = "spinHomeWhale";

    public static final String STANDARD_HOME_GREETING = "standardHomeGreeting";

    public static final String SWIPE_TO_OPEN_SETTINGS = "swipeToOpenSettings";

    public static final String SWIPE_UP_FOR_NEW_CHAT = "swipeUpForNewChat";

    public static final String THINKING_CODE_COPY = "thinkingCodeCopy";

    public static final String VOICE_RECORDING_TIMING = "voiceRecordingTiming";

    private static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList(ACCOUNT_SWITCHER, AMOLED_THEME,
            ANIMATED_REPLY_TEXT_WAVE, ATTACH_LONG_PASTED_TEXT, AUTO_CONTINUE, BACKGROUND_REPLIES, CHAT_BEHAVIOR_OPTIONS,
            CHAT_STATISTICS, CHAT_WALLPAPER, CHOOSE_LAUNCHER_ICON, CLEAR_OLD_CACHED_IMAGES, CONTINUE_IN_NEW_CHAT,
            COPY_REPLY_AS_MARKDOWN, COPY_REPLY_REASONING, CUSTOM_ACCENT_COLOR, CUSTOM_ASSISTANT_AVATAR, CUSTOM_GREETING,
            CUSTOM_INSTRUCTIONS, CUSTOM_USER_MESSAGE_COLOR, DISABLE_ROOT_CHECKS, DISABLE_TRACKING,
            DISABLE_UPDATE_PROMPTS, EXPORT_CHAT_BACKUP, GMS_CORE_SUPPORT, KEEP_CHATS_OUT_OF_TRAINING, KEYWORD_RAIN,
            LIFT_ATTACHMENT_LIMITS, LIFT_EDIT_AND_REGENERATE_LIMITS, LOCAL_API, LOGIN_SCREEN_PATCHES_BUTTON,
            MESSAGE_DETAILS, REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS, REMOVE_MODEL_SWITCH_SUGGESTIONS,
            SAVE_CHAT_AS_MARKDOWN, SHOW_EXPERT_AND_VISION_MODELS, SHOW_MODEL_NAME_ON_REPLIES, SPIN_HOME_WHALE,
            STANDARD_HOME_GREETING, SWIPE_TO_OPEN_SETTINGS, SWIPE_UP_FOR_NEW_CHAT, THINKING_CODE_COPY,
            VOICE_RECORDING_TIMING));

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
