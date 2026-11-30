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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import hx.gateway.BuildTagFormat;
import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class HostConfigTest {

    private static final String COMPLETE = "network_manager=hp.c\nshared_headers=gp.b\nbuild_tag_format=MILLIS\n";

    private static final String WITHOUT_SHARED_HEADERS = "network_manager=hp.c\nbuild_tag_format=MILLIS\n";

    private static final String UNKNOWN_FORMAT = "network_manager=hp.c\nshared_headers=gp.b\nbuild_tag_format=HOURS\n";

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
