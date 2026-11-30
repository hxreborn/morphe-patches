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
package hx.platform;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import android.content.Context;
import hx.gateway.BuildTagFormat;

public final class HostConfig {

    private static final String HOST_CONFIG_ASSET = "hx_host_config";

    private static final String NETWORK_MANAGER_KEY = "network_manager";

    private static final String SHARED_HEADERS_KEY = "shared_headers";

    private static final String BUILD_TAG_FORMAT_KEY = "build_tag_format";

    private final String networkManager;

    private final String sharedHeaders;

    private final BuildTagFormat buildTagFormat;

    private HostConfig(String networkManager, String sharedHeaders, BuildTagFormat buildTagFormat) {
        this.networkManager = networkManager;
        this.sharedHeaders = sharedHeaders;
        this.buildTagFormat = buildTagFormat;
    }

    public static HostConfig read(Context context) throws IOException {
        try (InputStream asset = context.getAssets().open(HOST_CONFIG_ASSET)) {
            return parse(asset);
        }
    }

    static HostConfig parse(InputStream asset) throws IOException {
        Properties config = new Properties();
        config.load(asset);
        String networkManager = require(config, NETWORK_MANAGER_KEY);
        String sharedHeaders = require(config, SHARED_HEADERS_KEY);
        String buildTagFormat = require(config, BUILD_TAG_FORMAT_KEY);
        try {
            return new HostConfig(networkManager, sharedHeaders, BuildTagFormat.valueOf(buildTagFormat));
        } catch (IllegalArgumentException ex) {
            throw new IOException(HOST_CONFIG_ASSET + " names an unknown build tag format", ex);
        }
    }

    private static String require(Properties config, String key) throws IOException {
        String value = config.getProperty(key);
        if (value == null) {
            throw new IOException(HOST_CONFIG_ASSET + " lacks " + key);
        }
        return value;
    }

    public String networkManager() {
        return this.networkManager;
    }

    public String sharedHeaders() {
        return this.sharedHeaders;
    }

    public BuildTagFormat buildTagFormat() {
        return this.buildTagFormat;
    }

}
