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
package hx.menu;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

final class SettingsMenuConfig {

    static final String ASSET = "hx_settings_menu";

    final String settingsActivity;

    final int listId;

    final int titleId;

    final int privacyTitleId;

    final int pageColorId;

    final String menuClass;

    final String itemInserter;

    final String headerCountGetter;

    final String itemBackgroundField;

    private SettingsMenuConfig(Properties config) throws IOException {
        this.settingsActivity = require(config, "settings_activity");
        this.listId = requireId(config, "list_id");
        this.titleId = requireId(config, "title_id");
        this.privacyTitleId = requireId(config, "privacy_title_id");
        this.pageColorId = requireId(config, "page_color_id");
        this.menuClass = require(config, "menu_class");
        this.itemInserter = require(config, "item_inserter");
        this.headerCountGetter = require(config, "header_count_getter");
        this.itemBackgroundField = require(config, "item_background_field");
    }

    static SettingsMenuConfig parse(InputStream asset) throws IOException {
        Properties config = new Properties();
        config.load(asset);
        return new SettingsMenuConfig(config);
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
