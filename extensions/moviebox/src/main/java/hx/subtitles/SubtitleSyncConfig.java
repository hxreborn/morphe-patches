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
package hx.subtitles;

import java.io.IOException;
import java.io.InputStream;

import hx.platform.AssetConfig;

final class SubtitleSyncConfig {

    static final String ASSET = "hx_subtitle_sync";

    final int panelId;

    final int firstDelayId;

    final int secondDelayId;

    final int delayInputId;

    final int firstSubtitleId;

    final int secondSubtitleId;

    final String engineField;

    final String turnedOffField;

    final String playerField;

    final String selectedField;

    final String delayField;

    final String cacheGetter;

    final String cachedLinesField;

    final String lineStartField;

    final String lineTextField;

    final String timeField;

    private SubtitleSyncConfig(AssetConfig config) throws IOException {
        this.panelId = config.requireId("panel_id");
        this.firstDelayId = config.requireId("first_delay_id");
        this.secondDelayId = config.requireId("second_delay_id");
        this.delayInputId = config.requireId("delay_input_id");
        this.firstSubtitleId = config.requireId("first_subtitle_id");
        this.secondSubtitleId = config.requireId("second_subtitle_id");
        this.engineField = config.require("engine_field");
        this.turnedOffField = config.require("turned_off_field");
        this.playerField = config.require("player_field");
        this.selectedField = config.require("selected_field");
        this.delayField = config.require("delay_field");
        this.cacheGetter = config.require("cache_getter");
        this.cachedLinesField = config.require("cached_lines_field");
        this.lineStartField = config.require("line_start_field");
        this.lineTextField = config.require("line_text_field");
        this.timeField = config.require("time_field");
    }

    static SubtitleSyncConfig parse(InputStream asset) throws IOException {
        return new SubtitleSyncConfig(AssetConfig.parse(ASSET, asset));
    }

}
