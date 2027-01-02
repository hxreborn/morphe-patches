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
package hx.platform;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class AssetConfig {

    private final String asset;

    private final Properties values;

    private AssetConfig(String asset, Properties values) {
        this.asset = asset;
        this.values = values;
    }

    public static AssetConfig parse(String asset, InputStream content) throws IOException {
        Properties values = new Properties();
        values.load(content);
        return new AssetConfig(asset, values);
    }

    public String require(String key) throws IOException {
        String value = this.values.getProperty(key);
        if (value == null) {
            throw new IOException(this.asset + " lacks " + key);
        }
        return value;
    }

    public int requireId(String key) throws IOException {
        try {
            return Integer.decode(require(key));
        } catch (NumberFormatException ex) {
            throw new IOException(this.asset + " has a malformed " + key, ex);
        }
    }

}
