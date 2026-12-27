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

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum SettingSection implements SettingsSection {

    ACCOUNTS("Accounts", "accounts", "Switch between saved sign-ins"),
    REPLIES("Replies", "chat", "Copy, export, limits, emoji rain"),
    MESSAGE_BOX("Message box", "text_file", "Attachments, instructions, models"),
    HOME("Home", "greeting", "Greeting, whale, swipe gestures"),
    APPEARANCE("Appearance", "palette", "Theme, colors, wallpaper, avatar"),
    VOICE_INPUT("Voice input", "waves", "Hold time, timeout, quality"),
    PRIVACY("Privacy", "shield", "Root checks, tracking, training"),
    STORAGE("Storage", "storage", "Statistics, backup, image cache"),
    UPDATES("Updates", "update", "Block the app's update prompts"),
    STABILITY("Stability", "pause_circle", "Pause patches after a crash");

    private final SectionInfo info;

    SettingSection(String title, String icon, String summary) {
        this.info = new SectionInfo("hx_deepseek_section_", title, summary, "hx_deepseek_ic_" + icon);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
