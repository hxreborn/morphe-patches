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
package hx.downloads;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

final class SaveDownloadsConfig {

    static final String ASSET = "hx_save_downloads";

    private static final String TRANSFER_BUTTON_KEY = "transfer_button_id";

    private static final String SPEED_UP_BUTTON_KEY = "speed_up_button_id";

    private static final String TITLE_KEY = "title_id";

    private static final String SAVE_ICON_KEY = "save_icon_id";

    private static final String KEY_HOLDER_KEY = "default_key_holder";

    private static final String KEY_INSTANCE_KEY = "default_key_instance";

    private static final String KEY_METHOD_KEY = "default_key_method";

    private final int transferButtonId;

    private final int speedUpButtonId;

    private final int titleId;

    private final int saveIconId;

    private final DefaultKeyNames defaultKey;

    private SaveDownloadsConfig(Properties config, DefaultKeyNames defaultKey) throws IOException {
        this.transferButtonId = requireId(config, TRANSFER_BUTTON_KEY);
        this.speedUpButtonId = requireId(config, SPEED_UP_BUTTON_KEY);
        this.titleId = requireId(config, TITLE_KEY);
        this.saveIconId = requireId(config, SAVE_ICON_KEY);
        this.defaultKey = defaultKey;
    }

    static SaveDownloadsConfig parse(InputStream asset) throws IOException {
        Properties config = new Properties();
        config.load(asset);
        return new SaveDownloadsConfig(config, defaultKeyNames(config));
    }

    private static DefaultKeyNames defaultKeyNames(Properties config) throws IOException {
        String[] names = optionalGroup(config, "default download key", KEY_HOLDER_KEY, KEY_INSTANCE_KEY,
                KEY_METHOD_KEY);
        return (names != null) ? new DefaultKeyNames(names[0], names[1], names[2]) : null;
    }

    private static String[] optionalGroup(Properties config, String group, String... keys) throws IOException {
        String[] values = new String[keys.length];
        int present = 0;
        for (int i = 0; i < keys.length; i++) {
            values[i] = config.getProperty(keys[i]);
            if (values[i] != null) {
                present++;
            }
        }
        if (present == 0) {
            return null;
        }
        if (present < keys.length) {
            throw new IOException(ASSET + " names only part of the " + group);
        }
        return values;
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

    int transferButtonId() {
        return this.transferButtonId;
    }

    int speedUpButtonId() {
        return this.speedUpButtonId;
    }

    int titleId() {
        return this.titleId;
    }

    int saveIconId() {
        return this.saveIconId;
    }

    DefaultKeyNames defaultKey() {
        return this.defaultKey;
    }

}
