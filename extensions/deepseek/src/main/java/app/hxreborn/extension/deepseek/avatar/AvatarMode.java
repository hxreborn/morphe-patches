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
package app.hxreborn.extension.deepseek.avatar;

enum AvatarMode {

    OFF("off", "hx_deepseek_avatar_mode_off", "Off"),

    WHALE("whale", "hx_deepseek_avatar_mode_whale", "DeepSeek whale"),

    CUSTOM("custom", "hx_deepseek_avatar_mode_custom", "Custom picture");

    private final String key;

    private final String labelName;

    private final String englishLabel;

    AvatarMode(String key, String labelName, String englishLabel) {
        this.key = key;
        this.labelName = labelName;
        this.englishLabel = englishLabel;
    }

    String key() {
        return this.key;
    }

    String labelName() {
        return this.labelName;
    }

    String englishLabel() {
        return this.englishLabel;
    }

    boolean showsAvatar() {
        return this != OFF;
    }

    static AvatarMode fromKey(String key) {
        for (AvatarMode mode : values()) {
            if (mode.key.equals(key)) {
                return mode;
            }
        }
        return OFF;
    }

}
