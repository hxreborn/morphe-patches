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
package app.hxreborn.extension.photoeditorpro;

import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.EnumSetting;
import app.morphe.extension.shared.settings.StringSetting;

import app.hxreborn.extension.photoeditorpro.trace.LiveOverlay;

public final class PatchSettings {

    public static final BooleanSetting HIDE_ADS = new BooleanSetting("pep_hide_ads", true, true);

    public static final BooleanSetting UNLOCK_PREMIUM = new BooleanSetting("pep_unlock_premium", true, true);

    public static final BooleanSetting HIDE_SHARE = new BooleanSetting("pep_hide_share", true);

    public static final BooleanSetting SHOW_AI_PROGRESS = new BooleanSetting("pep_show_ai_progress", true);

    @SuppressWarnings("ClassEscapesDefinedScope")
    public static final EnumSetting<LiveOverlay.Position> OVERLAY_POSITION = new EnumSetting<>("pep_overlay_position",
            LiveOverlay.Position.TOP);

    @SuppressWarnings("ClassEscapesDefinedScope")
    public static final EnumSetting<LiveOverlay.Linger> OVERLAY_LINGER = new EnumSetting<>("pep_overlay_linger",
            LiveOverlay.Linger.NORMAL);

    public static final BooleanSetting LOG_ENDPOINTS = new BooleanSetting("pep_log_endpoints", false);

    public static final StringSetting RUN_HISTORY = new StringSetting("pep_run_history", "");

    private PatchSettings() {
    }

}
