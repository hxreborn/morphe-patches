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
import java.util.Properties;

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

    private SubtitleSyncConfig(Properties config) throws IOException {
        this.panelId = requireId(config, "panel_id");
        this.firstDelayId = requireId(config, "first_delay_id");
        this.secondDelayId = requireId(config, "second_delay_id");
        this.delayInputId = requireId(config, "delay_input_id");
        this.firstSubtitleId = requireId(config, "first_subtitle_id");
        this.secondSubtitleId = requireId(config, "second_subtitle_id");
        this.engineField = require(config, "engine_field");
        this.turnedOffField = require(config, "turned_off_field");
        this.playerField = require(config, "player_field");
        this.selectedField = require(config, "selected_field");
        this.delayField = require(config, "delay_field");
        this.cacheGetter = require(config, "cache_getter");
        this.cachedLinesField = require(config, "cached_lines_field");
        this.lineStartField = require(config, "line_start_field");
        this.lineTextField = require(config, "line_text_field");
        this.timeField = require(config, "time_field");
    }

    static SubtitleSyncConfig parse(InputStream asset) throws IOException {
        Properties config = new Properties();
        config.load(asset);
        return new SubtitleSyncConfig(config);
    }

    private static String require(Properties config, String key) throws IOException {
        String value = config.getProperty(key);
        if (value == null) {
            throw new IOException(ASSET + " lacks " + key);
        }
        return value;
    }

    private static int requireId(Properties config, String key) throws IOException {
        try {
            return Integer.decode(require(config, key));
        } catch (NumberFormatException ex) {
            throw new IOException(ASSET + " has a malformed " + key, ex);
        }
    }

}
