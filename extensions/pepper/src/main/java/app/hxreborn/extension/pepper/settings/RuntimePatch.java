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
package app.hxreborn.extension.pepper.settings;

import app.hxreborn.extension.pepper.PatchSettings;

enum RuntimePatch {

    COMPACT_DEAL_CARDS("compactDealCards", PatchSettings.COMPACT_DEAL_CARDS, "hx_pepper_ic_view_agenda"),

    MATERIAL3_SWITCHES("material3Switches", PatchSettings.MATERIAL3_SWITCHES, "hx_pepper_ic_toggle_on"),

    MATERIAL3_LOADING_INDICATOR("material3LoadingIndicator", PatchSettings.MATERIAL3_LOADING_INDICATOR,
            "hx_pepper_ic_progress_activity");

    final String appliedKey;

    final String preferenceKey;

    final String iconName;

    RuntimePatch(String appliedKey, String preferenceKey, String iconName) {
        this.appliedKey = appliedKey;
        this.preferenceKey = preferenceKey;
        this.iconName = iconName;
    }

}
