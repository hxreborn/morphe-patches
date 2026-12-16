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

final class BehaviorChoice {

    static final BehaviorChoice MARKDOWN = new BehaviorChoice("hx_deepseek_behavior_markdown", "Markdown", "false");

    static final BehaviorChoice PLAIN_TEXT = new BehaviorChoice("hx_deepseek_behavior_plain_text", "Plain text",
            "true");

    static final BehaviorChoice INLINE = new BehaviorChoice("hx_deepseek_behavior_inline", "Inline", "true");

    static final BehaviorChoice SEPARATE_PANEL = new BehaviorChoice("hx_deepseek_behavior_panel", "Separate panel",
            "false");

    static final BehaviorChoice RENDER_MATH = new BehaviorChoice("hx_deepseek_behavior_render_math", "Render as math",
            "false");

    static final BehaviorChoice KEEP_TEXT = new BehaviorChoice("hx_deepseek_behavior_keep_text", "Keep as text",
            "true");

    static final BehaviorChoice SHOW = new BehaviorChoice("hx_deepseek_behavior_show", "Show", "true");

    static final BehaviorChoice REMOVE = new BehaviorChoice("hx_deepseek_behavior_remove", "Remove", "false");

    static final BehaviorChoice SEARCH_ON = new BehaviorChoice("hx_deepseek_behavior_search_on", "On", "on");

    static final BehaviorChoice SEARCH_KEEP = new BehaviorChoice("hx_deepseek_behavior_search_keep", "Keep last",
            "keep");

    static final BehaviorChoice SEARCH_OFF = new BehaviorChoice("hx_deepseek_behavior_search_off", "Off", "off");

    final String labelResource;

    final String labelEnglish;

    final String hostValue;

    private BehaviorChoice(String labelResource, String labelEnglish, String hostValue) {
        this.labelResource = labelResource;
        this.labelEnglish = labelEnglish;
        this.hostValue = hostValue;
    }

    boolean booleanValue() {
        return Boolean.parseBoolean(this.hostValue);
    }

}
