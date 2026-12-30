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
package app.hxreborn.extension.deepseek;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

import app.hxreborn.extension.deepseek.host.ForegroundActivity;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxDeepSeek";

    public static final String PREFERENCES_NAME = "hx_deepseek_patches";

    public static final String DISABLE_ROOT_CHECKS = "skip_su_and_magisk_checks";

    public static final String DISABLE_UPDATE_PROMPTS = "disable_update_prompts";

    public static final String DISABLE_TRACKING = "disable_tracking";

    public static final String KEEP_CHATS_OUT_OF_TRAINING = "keep_chats_out_of_training";

    public static final String REMOVE_MODEL_SWITCH_SUGGESTIONS = "remove_model_switch_suggestions";

    public static final String THINKING_CODE_COPY = "thinking_code_copy";

    public static final String REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS = "remove_attachment_prompt_suggestions";

    public static final String CUSTOM_GREETING = "custom_greeting";

    public static final String STANDARD_HOME_GREETING = "standard_home_greeting";

    public static final String KEYWORD_RAIN = "keyword_rain";

    public static final String CUSTOM_INSTRUCTIONS = "custom_instructions";

    public static final String CUSTOM_INSTRUCTIONS_HISTORY = "custom_instructions_history";

    public static final String AMOLED_THEME = "amoled_theme";

    public static final String CACHE_CLEANUP_DAYS = "cache_cleanup_days";

    public static final String CACHE_LAST_CLEANUP = "cache_last_cleanup";

    public static final String ACCENT_COLOR = "accent_color";

    public static final String AUTO_CONTINUE = "auto_continue";

    public static final String BACKGROUND_REPLIES = "background_replies";

    public static final String BACKGROUND_REPLIES_ASKED = "background_replies_notifications_asked";

    public static final String LOGIN_SCREEN_BUTTON = "login_screen_button";

    public static final String ATTACH_LONG_PASTED_TEXT = "attach_long_pasted_text";

    public static final String COPY_REPLY_AS_MARKDOWN = "copy_reply_as_markdown";

    public static final String USER_BUBBLE_COLOR_LIGHT = "user_bubble_color_light";

    public static final String USER_BUBBLE_COLOR_DARK = "user_bubble_color_dark";

    public static final String SWIPE_TO_SETTINGS = "swipe_to_settings";

    public static final String SWIPE_UP_FOR_NEW_CHAT = "swipe_up_for_new_chat";

    public static final String SPIN_HOME_WHALE = "spin_home_whale";

    public static final String WHALE_SPIN_SPEED = "whale_spin_speed";

    public static final String MESSAGE_DETAILS = "message_details";

    public static final String COPY_REPLY_REASONING = "copy_reply_reasoning";

    public static final String SAVE_CHAT_AS_MARKDOWN = "save_chat_as_markdown";

    public static final String CONTINUE_IN_NEW_CHAT = "continue_in_new_chat";

    public static final String CHAT_WALLPAPER = "chat_wallpaper";

    public static final String CHAT_WALLPAPER_PICTURE = "chat_wallpaper_picture";

    public static final String CHAT_WALLPAPER_VISIBILITY = "chat_wallpaper_visibility";

    public static final String CHAT_WALLPAPER_FIT = "chat_wallpaper_fit";

    public static final String ASSISTANT_AVATAR_MODE = "assistant_avatar_mode";

    public static final String ASSISTANT_AVATAR_FILE = "assistant_avatar_file";

    public static final String TEXT_WAVE = "text_wave";

    public static final String TEXT_WAVE_SPEED = "text_wave_speed";

    public static final String LIFT_EDIT_AND_REGENERATE_LIMITS = "lift_edit_and_regenerate_limits";

    public static final String SHOW_EXPERT_AND_VISION_MODELS = "show_expert_and_vision_models";

    public static final String SHOW_MODEL_NAME_ON_REPLIES = "show_model_name_on_replies";

    public static final String ACCEPT_EVERY_FILE_TYPE = "accept_every_file_type";

    public static final String ATTACHMENT_COUNT = "attachment_count";

    public static final String ATTACHMENT_SIZE = "attachment_size";

    public static final String LOCAL_API = "local_api";

    public static final String LOCAL_API_PORT = "local_api_port";

    public static final String LOCAL_API_KEY = "local_api_key";

    public static final String LOCAL_API_OWNED_SESSIONS = "local_api_owned_sessions";

    public static final String LOCAL_API_CAPTCHA_PENDING = "local_api_captcha_pending";

    public static final String PERSONAL_SETTINGS_OWNER = "personal_settings_owner";

    public static final String PERSONAL_FILES_FOLDER = "personal_files_folder";

    public static final String WALLPAPER_FILE = "hx_chat_wallpaper.jpg";

    public static final String AVATAR_DIRECTORY = "hx_deepseek";

    private static final String PERSONAL_FILES_DIRECTORY = "hx_deepseek_accounts";

    private static final List<String> KEPT_AFTER_RESET = Arrays.asList(PERSONAL_SETTINGS_OWNER, PERSONAL_FILES_FOLDER,
            LOCAL_API_KEY, LOCAL_API_OWNED_SESSIONS, CUSTOM_INSTRUCTIONS_HISTORY);

    private static final Set<String> OFF_BY_DEFAULT = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList(SPIN_HOME_WHALE, TEXT_WAVE, BACKGROUND_REPLIES)));

    private static volatile SharedPreferences preferences;

    private static volatile Context applicationContext;

    private PatchSettings() {
    }

    public static void initialize(Context context) {
        preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        Context application = context.getApplicationContext();
        applicationContext = (application != null) ? application : context;
        if (AppliedPatches.isApplied(AppliedPatches.MESSAGE_DETAILS)
                || AppliedPatches.isApplied(AppliedPatches.SAVE_CHAT_AS_MARKDOWN)
                || AppliedPatches.isApplied(AppliedPatches.CONTINUE_IN_NEW_CHAT)) {
            ForegroundActivity.register(applicationContext);
        }
    }

    public static Context applicationContext() {
        return applicationContext;
    }

    public static File personalFiles(Context context) {
        return personalFiles(context, text(PERSONAL_FILES_FOLDER));
    }

    public static File personalFiles(Context context, String folder) {
        return folder.isEmpty() ? context.getFilesDir()
                : new File(new File(context.getFilesDir(), PERSONAL_FILES_DIRECTORY), folder);
    }

    public static boolean isEnabled(String key) {
        return isEnabled(key, !OFF_BY_DEFAULT.contains(key));
    }

    public static boolean isEnabled(String key, boolean fallback) {
        SharedPreferences saved = preferences;
        return (saved != null) ? saved.getBoolean(key, fallback) : fallback;
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(String key, boolean enabled) {
        SharedPreferences saved = preferences;
        return (saved != null) && saved.edit().putBoolean(key, enabled).commit();
    }

    public static int integer(String key, int fallback) {
        SharedPreferences saved = preferences;
        return (saved != null) ? saved.getInt(key, fallback) : fallback;
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setInteger(String key, int value) {
        SharedPreferences saved = preferences;
        return (saved != null) && saved.edit().putInt(key, value).commit();
    }

    public static String text(String key) {
        SharedPreferences saved = preferences;
        return (saved != null) ? saved.getString(key, "") : "";
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setText(String key, String value) {
        SharedPreferences saved = preferences;
        return (saved != null) && saved.edit().putString(key, value).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setTexts(String firstKey, String firstValue, String secondKey, String secondValue) {
        SharedPreferences saved = preferences;
        return (saved != null)
                && saved.edit().putString(firstKey, firstValue).putString(secondKey, secondValue).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static boolean resetToDefaults() {
        SharedPreferences saved = preferences;
        if (saved == null) {
            return false;
        }
        SharedPreferences.Editor editor = saved.edit().clear();
        for (String key : KEPT_AFTER_RESET) {
            String value = saved.getString(key, null);
            if (value != null) {
                editor.putString(key, value);
            }
        }
        if (saved.getBoolean(LOCAL_API_CAPTCHA_PENDING, false)) {
            editor.putBoolean(LOCAL_API_CAPTCHA_PENDING, true);
        }
        return editor.commit();
    }

    public static boolean disableRootChecks() {
        return AppliedPatches.isApplied(AppliedPatches.DISABLE_ROOT_CHECKS) && isEnabled(DISABLE_ROOT_CHECKS);
    }

    public static boolean disableUpdatePrompts() {
        return AppliedPatches.isApplied(AppliedPatches.DISABLE_UPDATE_PROMPTS) && isEnabled(DISABLE_UPDATE_PROMPTS);
    }

    public static boolean disableTracking() {
        return AppliedPatches.isApplied(AppliedPatches.DISABLE_TRACKING) && isEnabled(DISABLE_TRACKING);
    }

    public static boolean keepChatsOutOfTraining() {
        return AppliedPatches.isApplied(AppliedPatches.KEEP_CHATS_OUT_OF_TRAINING)
                && isEnabled(KEEP_CHATS_OUT_OF_TRAINING);
    }

    public static boolean removeModelSwitchSuggestions() {
        return AppliedPatches.isApplied(AppliedPatches.REMOVE_MODEL_SWITCH_SUGGESTIONS)
                && isEnabled(REMOVE_MODEL_SWITCH_SUGGESTIONS);
    }

    public static boolean thinkingCodeCopy() {
        return AppliedPatches.isApplied(AppliedPatches.THINKING_CODE_COPY) && isEnabled(THINKING_CODE_COPY);
    }

    public static boolean standardHomeGreeting() {
        return AppliedPatches.isApplied(AppliedPatches.STANDARD_HOME_GREETING) && isEnabled(STANDARD_HOME_GREETING);
    }

    public static boolean removeAttachmentPromptSuggestions() {
        return AppliedPatches.isApplied(AppliedPatches.REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS)
                && isEnabled(REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS);
    }

    public static boolean amoledTheme() {
        return AppliedPatches.isApplied(AppliedPatches.AMOLED_THEME) && isEnabled(AMOLED_THEME);
    }

    public static String accentColor() {
        return AppliedPatches.isApplied(AppliedPatches.CUSTOM_ACCENT_COLOR) ? text(ACCENT_COLOR) : "";
    }

    public static String customInstructions() {
        return AppliedPatches.isApplied(AppliedPatches.CUSTOM_INSTRUCTIONS) ? text(CUSTOM_INSTRUCTIONS) : "";
    }

    public static boolean autoContinue() {
        return AppliedPatches.isApplied(AppliedPatches.AUTO_CONTINUE) && isEnabled(AUTO_CONTINUE);
    }

    public static boolean backgroundReplies() {
        return AppliedPatches.isApplied(AppliedPatches.BACKGROUND_REPLIES) && isEnabled(BACKGROUND_REPLIES);
    }

    public static boolean loginScreenButton() {
        return AppliedPatches.isApplied(AppliedPatches.LOGIN_SCREEN_PATCHES_BUTTON) && isEnabled(LOGIN_SCREEN_BUTTON);
    }

    public static boolean attachLongPastedText() {
        return AppliedPatches.isApplied(AppliedPatches.ATTACH_LONG_PASTED_TEXT) && isEnabled(ATTACH_LONG_PASTED_TEXT);
    }

    public static boolean copyReplyAsMarkdown() {
        return AppliedPatches.isApplied(AppliedPatches.COPY_REPLY_AS_MARKDOWN) && isEnabled(COPY_REPLY_AS_MARKDOWN);
    }

    public static boolean swipeToSettings() {
        return AppliedPatches.isApplied(AppliedPatches.SWIPE_TO_OPEN_SETTINGS) && isEnabled(SWIPE_TO_SETTINGS);
    }

    public static boolean swipeUpForNewChat() {
        return AppliedPatches.isApplied(AppliedPatches.SWIPE_UP_FOR_NEW_CHAT) && isEnabled(SWIPE_UP_FOR_NEW_CHAT);
    }

    public static boolean showExpertAndVisionModels() {
        return AppliedPatches.isApplied(AppliedPatches.SHOW_EXPERT_AND_VISION_MODELS)
                && isEnabled(SHOW_EXPERT_AND_VISION_MODELS);
    }

    public static boolean showModelNameOnReplies() {
        return AppliedPatches.isApplied(AppliedPatches.SHOW_MODEL_NAME_ON_REPLIES)
                && isEnabled(SHOW_MODEL_NAME_ON_REPLIES);
    }

    public static boolean acceptEveryFileType() {
        return AppliedPatches.isApplied(AppliedPatches.LIFT_ATTACHMENT_LIMITS) && isEnabled(ACCEPT_EVERY_FILE_TYPE);
    }

    public static boolean spinHomeWhale() {
        return AppliedPatches.isApplied(AppliedPatches.SPIN_HOME_WHALE) && isEnabled(SPIN_HOME_WHALE);
    }

    public static boolean messageDetails() {
        return AppliedPatches.isApplied(AppliedPatches.MESSAGE_DETAILS) && isEnabled(MESSAGE_DETAILS);
    }

    public static boolean copyReplyReasoning() {
        return AppliedPatches.isApplied(AppliedPatches.COPY_REPLY_REASONING) && isEnabled(COPY_REPLY_REASONING);
    }

    public static boolean saveChatAsMarkdown() {
        return AppliedPatches.isApplied(AppliedPatches.SAVE_CHAT_AS_MARKDOWN) && isEnabled(SAVE_CHAT_AS_MARKDOWN);
    }

    public static boolean continueInNewChat() {
        return AppliedPatches.isApplied(AppliedPatches.CONTINUE_IN_NEW_CHAT) && isEnabled(CONTINUE_IN_NEW_CHAT);
    }

    public static boolean chatWallpaper() {
        return AppliedPatches.isApplied(AppliedPatches.CHAT_WALLPAPER) && isEnabled(CHAT_WALLPAPER);
    }

    public static boolean textWave() {
        return AppliedPatches.isApplied(AppliedPatches.ANIMATED_REPLY_TEXT_WAVE) && isEnabled(TEXT_WAVE);
    }

    public static boolean liftEditAndRegenerateLimits() {
        return AppliedPatches.isApplied(AppliedPatches.LIFT_EDIT_AND_REGENERATE_LIMITS)
                && isEnabled(LIFT_EDIT_AND_REGENERATE_LIMITS);
    }

    public static boolean localApi() {
        return AppliedPatches.isApplied(AppliedPatches.LOCAL_API) && isEnabled(LOCAL_API, false);
    }

}
