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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class SaveDownloadsConfigTest {

    private static final String IDS = "transfer_button_id=0x7f0a128b\nspeed_up_button_id=0x7f0a0ddb\n"
            + "title_id=0x7f0a127d\nsave_icon_id=0x7f0803ec\n";

    private static final String KEY = "default_key_holder=if0.b\ndefault_key_instance=a\ndefault_key_method=c\n";

    @Test
    public void readsTheHeaderIdsAndTheKeyHolder() throws IOException {
        // when
        SaveDownloadsConfig config = SaveDownloadsConfig.parse(asset(IDS + KEY));

        // then
        Assertions.assertThat(config.transferButtonId()).isEqualTo(0x7f0a128b);
        Assertions.assertThat(config.speedUpButtonId()).isEqualTo(0x7f0a0ddb);
        Assertions.assertThat(config.titleId()).isEqualTo(0x7f0a127d);
        Assertions.assertThat(config.saveIconId()).isEqualTo(0x7f0803ec);
        Assertions.assertThat(config.defaultKey().holder()).isEqualTo("if0.b");
        Assertions.assertThat(config.defaultKey().instance()).isEqualTo("a");
        Assertions.assertThat(config.defaultKey().method()).isEqualTo("c");
    }

    @Test
    public void leavesTheKeyHolderOutForAVersionWithoutEncryption() throws IOException {
        Assertions.assertThat(SaveDownloadsConfig.parse(asset(IDS)).defaultKey()).isNull();
    }

    @Test
    public void rejectsAPartialKeyHolder() {
        Assertions.assertThatThrownBy(() -> SaveDownloadsConfig.parse(asset(IDS + "default_key_holder=if0.b\n")))
            .isInstanceOf(IOException.class);
    }

    @Test
    public void rejectsAMalformedId() {
        Assertions.assertThatThrownBy(() -> SaveDownloadsConfig.parse(asset(IDS.replace("0x7f0a128b", "tv_transfer"))))
            .isInstanceOf(IOException.class);
    }

    private static InputStream asset(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

}
