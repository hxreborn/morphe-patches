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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import hx.gateway.BuildTagFormat;
import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class HostConfigTest {

    private static final String LOGIN_NAMES = "login_provider=l.t\nlogin_current_user=i\nlogin_save_user=c\n"
            + "login_accept_response=h\n";

    private static final String COMPLETE = "network_manager=hp.c\nshared_headers=gp.b\nbuild_tag_format=MILLIS\n"
            + LOGIN_NAMES;

    private static final String WITHOUT_SHARED_HEADERS = "network_manager=hp.c\nbuild_tag_format=MILLIS\n"
            + LOGIN_NAMES;

    private static final String UNKNOWN_FORMAT = "network_manager=hp.c\nshared_headers=gp.b\nbuild_tag_format=HOURS\n"
            + LOGIN_NAMES;

    @Test
    public void readsTheHostClassNamesAndTheBuildTagFormat() throws IOException {
        // when
        HostConfig config = HostConfig.parse(asset(COMPLETE));

        // then
        Assertions.assertThat(config.networkManager()).isEqualTo("hp.c");
        Assertions.assertThat(config.sharedHeaders()).isEqualTo("gp.b");
        Assertions.assertThat(config.buildTagFormat()).isEqualTo(BuildTagFormat.MILLIS);
    }

    @Test
    public void readsTheLoginNames() throws IOException {
        // when
        HostConfig config = HostConfig.parse(asset(COMPLETE));

        // then
        Assertions.assertThat(config.loginProvider()).isEqualTo("l.t");
        Assertions.assertThat(config.currentUserMethod()).isEqualTo("i");
        Assertions.assertThat(config.saveUserMethod()).isEqualTo("c");
        Assertions.assertThat(config.acceptResponseMethod()).isEqualTo("h");
    }

    @Test
    public void rejectsAnAssetWithoutTheSharedHeaders() {
        Assertions.assertThatThrownBy(() -> HostConfig.parse(asset(WITHOUT_SHARED_HEADERS)))
            .isInstanceOf(IOException.class);
    }

    @Test
    public void rejectsAnUnknownBuildTagFormat() {
        Assertions.assertThatThrownBy(() -> HostConfig.parse(asset(UNKNOWN_FORMAT))).isInstanceOf(IOException.class);
    }

    private static InputStream asset(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

}
