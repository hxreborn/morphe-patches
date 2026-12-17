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
package app.hxreborn.extension.deepseek.launchericon;

enum LauncherIcon {

    DEFAULT("com.deepseek.chat.HxIconDefault", "hx_deepseek_launcher_icon_default", "Default"),

    BLUE("com.deepseek.chat.HxIconBlue", "hx_deepseek_launcher_icon_blue", "Blue"),

    DARK("com.deepseek.chat.HxIconDark", "hx_deepseek_launcher_icon_dark", "Dark"),

    BLACK("com.deepseek.chat.HxIconBlack", "hx_deepseek_launcher_icon_black", "Black");

    final String component;

    final String labelKey;

    final String fallbackLabel;

    LauncherIcon(String component, String labelKey, String fallbackLabel) {
        this.component = component;
        this.labelKey = labelKey;
        this.fallbackLabel = fallbackLabel;
    }

}
