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

import android.content.Context;
import hx.gateway.BuildTagFormat;

public final class HostConfig {

    private static final String HOST_CONFIG_ASSET = "hx_host_config";

    private static final String NETWORK_MANAGER_KEY = "network_manager";

    private static final String SHARED_HEADERS_KEY = "shared_headers";

    private static final String BUILD_TAG_FORMAT_KEY = "build_tag_format";

    private static final String LOGIN_PROVIDER_KEY = "login_provider";

    private static final String CURRENT_USER_KEY = "login_current_user";

    private static final String SAVE_USER_KEY = "login_save_user";

    private static final String ACCEPT_RESPONSE_KEY = "login_accept_response";

    private static final String[] REQUIRED_KEYS = { NETWORK_MANAGER_KEY, SHARED_HEADERS_KEY, BUILD_TAG_FORMAT_KEY,
            LOGIN_PROVIDER_KEY, CURRENT_USER_KEY, SAVE_USER_KEY, ACCEPT_RESPONSE_KEY };

    private final Properties config;

    private final BuildTagFormat buildTagFormat;

    private HostConfig(Properties config, BuildTagFormat buildTagFormat) {
        this.config = config;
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
        for (String key : REQUIRED_KEYS) {
            if (config.getProperty(key) == null) {
                throw new IOException(HOST_CONFIG_ASSET + " lacks " + key);
            }
        }
        try {
            return new HostConfig(config, BuildTagFormat.valueOf(config.getProperty(BUILD_TAG_FORMAT_KEY)));
        } catch (IllegalArgumentException ex) {
            throw new IOException(HOST_CONFIG_ASSET + " names an unknown build tag format", ex);
        }
    }

    public String networkManager() {
        return this.config.getProperty(NETWORK_MANAGER_KEY);
    }

    public String sharedHeaders() {
        return this.config.getProperty(SHARED_HEADERS_KEY);
    }

    public String loginProvider() {
        return this.config.getProperty(LOGIN_PROVIDER_KEY);
    }

    public String currentUserMethod() {
        return this.config.getProperty(CURRENT_USER_KEY);
    }

    public String saveUserMethod() {
        return this.config.getProperty(SAVE_USER_KEY);
    }

    public String acceptResponseMethod() {
        return this.config.getProperty(ACCEPT_RESPONSE_KEY);
    }

    public BuildTagFormat buildTagFormat() {
        return this.buildTagFormat;
    }

}
