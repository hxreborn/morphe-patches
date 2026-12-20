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
package hx.debuginfo;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

final class DebugInfoConfig {

    static final String ASSET = "hx_debug_info";

    private static final String UNKNOWN_VERSION = "unknown";

    final int helpButtonId;

    final int[] neighbourIds;

    final int titleId;

    final int iconId;

    final String patchesVersion;

    private DebugInfoConfig(Properties config) throws IOException {
        this.helpButtonId = requireId(config, "help_button_id");
        this.neighbourIds = new int[] { requireId(config, "tv_button_id"), requireId(config, "download_view_id"),
                requireId(config, "unlock_hd_id") };
        this.titleId = requireId(config, "title_id");
        this.iconId = requireId(config, "icon_id");
        this.patchesVersion = config.getProperty("patches_version", UNKNOWN_VERSION);
    }

    static DebugInfoConfig parse(InputStream asset) throws IOException {
        Properties config = new Properties();
        config.load(asset);
        return new DebugInfoConfig(config);
    }

    private static int requireId(Properties config, String key) throws IOException {
        String value = config.getProperty(key);
        if (value == null) {
            throw new IOException(ASSET + " lacks " + key);
        }
        try {
            return Integer.decode(value);
        } catch (NumberFormatException ex) {
            throw new IOException(ASSET + " has a malformed " + key, ex);
        }
    }

}
