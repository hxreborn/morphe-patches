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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class SettingsMenuConfigTest {

    private static final String ADAPTER_NAMES = "item_inserter=n\nheader_count_getter=a0\nitem_background_field=d\n";

    private static final String COMPLETE = "settings_activity=host.SettingsActivity\nlist_id=0x7f0a0c49\n"
            + "title_id=0x7f0a11c7\nprivacy_title_id=0x7f12077a\npage_color_id=0x7f06007a\n"
            + "menu_class=hx.settings.PatchesMenu\n" + ADAPTER_NAMES;

    private static final String WITHOUT_LIST = "settings_activity=host.SettingsActivity\ntitle_id=0x7f0a11c7\n"
            + "privacy_title_id=0x7f12077a\npage_color_id=0x7f06007a\n"
            + "menu_class=hx.settings.PatchesMenu\n" + ADAPTER_NAMES;

    private static final String MALFORMED_ID = "settings_activity=host.SettingsActivity\nlist_id=rv\n"
            + "title_id=0x7f0a11c7\nprivacy_title_id=0x7f12077a\npage_color_id=0x7f06007a\n"
            + "menu_class=hx.settings.PatchesMenu\n" + ADAPTER_NAMES;

    @Test
    public void readsTheHostScreenAndTheMenuClass() throws IOException {
        // when
        SettingsMenuConfig config = SettingsMenuConfig.parse(asset(COMPLETE));

        // then
        Assertions.assertThat(config.settingsActivity).isEqualTo("host.SettingsActivity");
        Assertions.assertThat(config.listId).isEqualTo(0x7f0a0c49);
        Assertions.assertThat(config.titleId).isEqualTo(0x7f0a11c7);
        Assertions.assertThat(config.privacyTitleId).isEqualTo(0x7f12077a);
        Assertions.assertThat(config.pageColorId).isEqualTo(0x7f06007a);
        Assertions.assertThat(config.menuClass).isEqualTo("hx.settings.PatchesMenu");
        Assertions.assertThat(config.itemInserter).isEqualTo("n");
        Assertions.assertThat(config.headerCountGetter).isEqualTo("a0");
    }

    @Test
    public void rejectsAnAssetWithoutTheListId() {
        Assertions.assertThatThrownBy(() -> SettingsMenuConfig.parse(asset(WITHOUT_LIST)))
            .isInstanceOf(IOException.class);
    }

    @Test
    public void rejectsAMalformedResourceId() {
        Assertions.assertThatThrownBy(() -> SettingsMenuConfig.parse(asset(MALFORMED_ID)))
            .isInstanceOf(IOException.class);
    }

    private static InputStream asset(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

}
