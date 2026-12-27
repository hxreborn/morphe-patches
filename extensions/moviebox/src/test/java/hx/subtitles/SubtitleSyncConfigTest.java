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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class SubtitleSyncConfigTest {

    private static final String IDS = "panel_id=0x7f0a03ce\nfirst_delay_id=0x7f0a131e\nsecond_delay_id=0x7f0a131d\n"
            + "delay_input_id=0x7f0a0326\nfirst_subtitle_id=0x1\nsecond_subtitle_id=0x2\n";

    private static final String NAMES = "engine_field=a\nturned_off_field=c\nplayer_field=e\nselected_field=h\n"
            + "delay_field=i\ncache_getter=i\ncached_lines_field=a\nline_start_field=b\nline_text_field=d\n";

    @Test
    public void readsTheIdsAndNames() throws IOException {
        // when
        SubtitleSyncConfig config = SubtitleSyncConfig.parse(asset(IDS + NAMES + "time_field=a\n"));

        // then
        Assertions.assertThat(config.panelId).isEqualTo(0x7f0a03ce);
        Assertions.assertThat(config.delayInputId).isEqualTo(0x7f0a0326);
        Assertions.assertThat(config.playerField).isEqualTo("e");
        Assertions.assertThat(config.timeField).isEqualTo("a");
    }

    @Test
    public void rejectsAMissingName() {
        Assertions.assertThatThrownBy(() -> SubtitleSyncConfig.parse(asset(IDS + NAMES)))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("time_field");
    }

    @Test
    public void rejectsAMalformedId() {
        Assertions.assertThatThrownBy(() -> SubtitleSyncConfig.parse(asset("panel_id=panel\n")))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("panel_id");
    }

    private static InputStream asset(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

}
