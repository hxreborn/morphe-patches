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

import android.app.Activity;
import android.content.Context;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum SwitchSetting implements PatchSwitch {

    COPY_REPLY_AS_MARKDOWN(SettingSection.REPLIES, AppliedPatches.COPY_REPLY_AS_MARKDOWN,
            PatchSettings.COPY_REPLY_AS_MARKDOWN, "copy_markdown", RestartPolicy.REQUIRED),
    COPY_REPLY_REASONING(SettingSection.REPLIES, AppliedPatches.COPY_REPLY_REASONING,
            PatchSettings.COPY_REPLY_REASONING, "copy_reasoning", RestartPolicy.REQUIRED),
    MESSAGE_DETAILS(SettingSection.REPLIES, AppliedPatches.MESSAGE_DETAILS, PatchSettings.MESSAGE_DETAILS,
            "message_details", RestartPolicy.REQUIRED),
    SHOW_MODEL_NAME_ON_REPLIES(SettingSection.REPLIES, AppliedPatches.SHOW_MODEL_NAME_ON_REPLIES,
            PatchSettings.SHOW_MODEL_NAME_ON_REPLIES, "model_label", RestartPolicy.REQUIRED),
    SAVE_CHAT_AS_MARKDOWN(SettingSection.REPLIES, AppliedPatches.SAVE_CHAT_AS_MARKDOWN,
            PatchSettings.SAVE_CHAT_AS_MARKDOWN, "save_markdown", RestartPolicy.REQUIRED),
    CONTINUE_IN_NEW_CHAT(SettingSection.REPLIES, AppliedPatches.CONTINUE_IN_NEW_CHAT,
            PatchSettings.CONTINUE_IN_NEW_CHAT, "continue_chat", RestartPolicy.REQUIRED),
    THINKING_CODE_COPY(SettingSection.REPLIES, AppliedPatches.THINKING_CODE_COPY, PatchSettings.THINKING_CODE_COPY,
            "code", RestartPolicy.REQUIRED),
    AUTO_CONTINUE(SettingSection.REPLIES, AppliedPatches.AUTO_CONTINUE, PatchSettings.AUTO_CONTINUE, "continue",
            RestartPolicy.LIVE),
    LIFT_EDIT_AND_REGENERATE_LIMITS(SettingSection.REPLIES, AppliedPatches.LIFT_EDIT_AND_REGENERATE_LIMITS,
            PatchSettings.LIFT_EDIT_AND_REGENERATE_LIMITS, "message_limits", RestartPolicy.REQUIRED),
    ATTACH_LONG_PASTED_TEXT(SettingSection.MESSAGE_BOX, AppliedPatches.ATTACH_LONG_PASTED_TEXT,
            PatchSettings.ATTACH_LONG_PASTED_TEXT, "text_file", RestartPolicy.LIVE),
    REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS(SettingSection.MESSAGE_BOX,
            AppliedPatches.REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS, PatchSettings.REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS,
            "attachment_off", RestartPolicy.LIVE),
    REMOVE_MODEL_SWITCH_SUGGESTIONS(SettingSection.MESSAGE_BOX, AppliedPatches.REMOVE_MODEL_SWITCH_SUGGESTIONS,
            PatchSettings.REMOVE_MODEL_SWITCH_SUGGESTIONS, "chat_off", RestartPolicy.LIVE),
    SHOW_EXPERT_AND_VISION_MODELS(SettingSection.MESSAGE_BOX, AppliedPatches.SHOW_EXPERT_AND_VISION_MODELS,
            PatchSettings.SHOW_EXPERT_AND_VISION_MODELS, "models", RestartPolicy.REQUIRED),
    STANDARD_HOME_GREETING(SettingSection.HOME, AppliedPatches.STANDARD_HOME_GREETING,
            PatchSettings.STANDARD_HOME_GREETING, "greeting", RestartPolicy.REQUIRED),
    SWIPE_TO_OPEN_SETTINGS(SettingSection.HOME, AppliedPatches.SWIPE_TO_OPEN_SETTINGS, PatchSettings.SWIPE_TO_SETTINGS,
            "swipe", RestartPolicy.LIVE),
    SWIPE_UP_FOR_NEW_CHAT(SettingSection.HOME, AppliedPatches.SWIPE_UP_FOR_NEW_CHAT,
            PatchSettings.SWIPE_UP_FOR_NEW_CHAT, "swipe_up", RestartPolicy.LIVE),
    AMOLED_THEME(SettingSection.APPEARANCE, AppliedPatches.AMOLED_THEME, PatchSettings.AMOLED_THEME, "dark_mode",
            RestartPolicy.REQUIRED),
    LOGIN_SCREEN_PATCHES_BUTTON(SettingSection.APPEARANCE, AppliedPatches.LOGIN_SCREEN_PATCHES_BUTTON,
            PatchSettings.LOGIN_SCREEN_BUTTON, "login_button", RestartPolicy.LIVE),
    ANIMATED_REPLY_TEXT_WAVE(SettingSection.APPEARANCE, AppliedPatches.ANIMATED_REPLY_TEXT_WAVE,
            PatchSettings.TEXT_WAVE, "waves", RestartPolicy.REQUIRED),
    DISABLE_ROOT_CHECKS(SettingSection.PRIVACY, AppliedPatches.DISABLE_ROOT_CHECKS, PatchSettings.DISABLE_ROOT_CHECKS,
            "shield", RestartPolicy.REQUIRED),
    DISABLE_TRACKING(SettingSection.PRIVACY, AppliedPatches.DISABLE_TRACKING, PatchSettings.DISABLE_TRACKING,
            "visibility_off", RestartPolicy.REQUIRED),
    KEEP_CHATS_OUT_OF_TRAINING(SettingSection.PRIVACY, AppliedPatches.KEEP_CHATS_OUT_OF_TRAINING,
            PatchSettings.KEEP_CHATS_OUT_OF_TRAINING, "training_off", RestartPolicy.LIVE),
    DISABLE_UPDATE_PROMPTS(SettingSection.UPDATES, AppliedPatches.DISABLE_UPDATE_PROMPTS,
            PatchSettings.DISABLE_UPDATE_PROMPTS, "update", RestartPolicy.LIVE);

    private static final String ICON_PREFIX = "hx_deepseek_ic_";

    final SettingSection section;

    final String patchKey;

    final String key;

    private final RestartPolicy restartPolicy;

    private final String icon;

    SwitchSetting(SettingSection section, String patchKey, String key, String icon, RestartPolicy restartPolicy) {
        this.section = section;
        this.patchKey = patchKey;
        this.key = key;
        this.icon = icon;
        this.restartPolicy = restartPolicy;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.patchKey);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.patchKey);
    }

    @Override
    public String description(Context context) {
        return MenuStrings.patchDescription(context, patchName(), AppliedPatches.description(this.patchKey));
    }

    @Override
    public String iconName() {
        return ICON_PREFIX + this.icon;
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
        return PatchSettings.isEnabled(this.key);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        boolean saved = PatchSettings.setEnabled(this.key, enabled);
        if (saved && this == AMOLED_THEME) {
            PatchesSettingsActivity.selectLaunchScreen((Activity) context);
        }
        return saved;
    }

}
