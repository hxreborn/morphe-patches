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
package app.hxreborn.extension.utorrent.settings;

import android.content.Context;

import app.hxreborn.extension.utorrent.PatchSettings;
import app.hxreborn.extension.utorrent.theme.AmoledTheme;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    SettingsStyle(Context context) {
        this(context, PatchSettings.isDark(context));
    }

    private SettingsStyle(Context context, boolean dark) {
        super(context, dark, dark ? AmoledTheme.resourceId(darkBackgroundId()) : 0,
                dark ? darkDividerId() : lightDividerId(), dark ? darkTitleId() : lightTitleId(),
                dark ? darkLabelId() : lightLabelId(), dark ? darkAccentId() : lightAccentId());
    }

    @Override
    protected int backIconResource() {
        return backIconId();
    }

    static int themeIconId() {
        return 0;
    }

    static int resetIconId() {
        return 0;
    }

    static int backIconId() {
        return 0;
    }

    static int chevronIconId() {
        return 0;
    }

    static int darkBackgroundId() {
        return 0;
    }

    static int darkDividerId() {
        return 0;
    }

    static int lightDividerId() {
        return 0;
    }

    static int darkTitleId() {
        return 0;
    }

    static int lightTitleId() {
        return 0;
    }

    static int darkLabelId() {
        return 0;
    }

    static int lightLabelId() {
        return 0;
    }

    static int darkAccentId() {
        return 0;
    }

    static int lightAccentId() {
        return 0;
    }

}
