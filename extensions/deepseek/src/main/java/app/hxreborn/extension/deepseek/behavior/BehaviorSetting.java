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
package app.hxreborn.extension.deepseek.behavior;

import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum BehaviorSetting {

    SELECT_TEXT("behavior_select_text", RestartPolicy.REQUIRED, "hx_deepseek_ic_select_text",
            "hx_deepseek_behavior_select_title", "Select text as", "hx_deepseek_behavior_select_description",
            "Format of selected reply text", BehaviorChoice.MARKDOWN, BehaviorChoice.PLAIN_TEXT),

    SELECTION_STYLE("behavior_selection_style", RestartPolicy.REQUIRED, "hx_deepseek_ic_selection_style",
            "hx_deepseek_behavior_style_title", "Text selection style", "hx_deepseek_behavior_style_description",
            "Inline or separate panel", BehaviorChoice.INLINE, BehaviorChoice.SEPARATE_PANEL),

    SINGLE_DOLLAR_MATH("behavior_single_dollar_math", RestartPolicy.REQUIRED, "hx_deepseek_ic_dollar",
            "hx_deepseek_behavior_dollar_title", "Single dollar math", "hx_deepseek_behavior_dollar_description",
            "Treat $ pairs as math or text", BehaviorChoice.RENDER_MATH, BehaviorChoice.KEEP_TEXT),

    HTML_PREVIEW("behavior_html_preview", RestartPolicy.REQUIRED, "hx_deepseek_ic_html_code",
            "hx_deepseek_behavior_html_title", "HTML previews", "hx_deepseek_behavior_html_description",
            "Preview of HTML code blocks", BehaviorChoice.SHOW, BehaviorChoice.REMOVE),

    SEARCH_AT_LAUNCH("behavior_search_at_launch", RestartPolicy.REQUIRED, "hx_deepseek_ic_search",
            "hx_deepseek_behavior_launch_title", "Web search at launch", "hx_deepseek_behavior_launch_description",
            "Search state at start, sign-in", BehaviorChoice.SEARCH_ON, BehaviorChoice.SEARCH_KEEP,
            BehaviorChoice.SEARCH_OFF),

    SEARCH_IN_NEW_CHATS("behavior_search_in_new_chats", RestartPolicy.LIVE, "hx_deepseek_ic_search_add",
            "hx_deepseek_behavior_new_chats_title", "Web search in new chats",
            "hx_deepseek_behavior_new_chats_description", "Search state in new chats", BehaviorChoice.SEARCH_ON,
            BehaviorChoice.SEARCH_KEEP, BehaviorChoice.SEARCH_OFF);

    static final int APP_DEFAULT = -1;

    final String preferenceKey;

    final RestartPolicy policy;

    final String iconName;

    final String titleResource;

    final String titleEnglish;

    final String descriptionResource;

    final String descriptionEnglish;

    private final BehaviorChoice[] choices;

    BehaviorSetting(String preferenceKey, RestartPolicy policy, String iconName, String titleResource,
            String titleEnglish, String descriptionResource, String descriptionEnglish, BehaviorChoice... choices) {
        this.preferenceKey = preferenceKey;
        this.policy = policy;
        this.iconName = iconName;
        this.titleResource = titleResource;
        this.titleEnglish = titleEnglish;
        this.descriptionResource = descriptionResource;
        this.descriptionEnglish = descriptionEnglish;
        this.choices = choices;
    }

    int saved() {
        int index = PatchSettings.integer(this.preferenceKey, APP_DEFAULT);
        return (index >= 0 && index < this.choices.length) ? index : APP_DEFAULT;
    }

    boolean isOverridden() {
        return saved() != APP_DEFAULT;
    }

    boolean save(int index) {
        boolean saved = PatchSettings.setInteger(this.preferenceKey, index);
        Log.i(PatchSettings.LOG_TAG, "Chat behavior " + this.preferenceKey + " set to " + index + " saved=" + saved);
        return saved;
    }

    int choiceCount() {
        return this.choices.length;
    }

    BehaviorChoice choiceAt(int index) {
        return this.choices[index];
    }

    BehaviorChoice chosen() {
        int index = saved();
        if (!AppliedPatches.chatBehaviorOptions() || PatchSettings.paused() || index == APP_DEFAULT) {
            return null;
        }
        return this.choices[index];
    }

}
