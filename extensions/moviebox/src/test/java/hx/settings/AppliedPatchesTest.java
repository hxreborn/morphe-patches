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
package hx.settings;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class AppliedPatchesTest {

    @Test
    public void listsEachNamedPatchOnce() throws IOException {
        // given
        String asset = "Remove ads\nUnlock premium\n\n  Copy debug info  \nRemove ads\n";

        // when
        Set<String> names = AppliedPatches.parse(new ByteArrayInputStream(asset.getBytes(StandardCharsets.UTF_8)));

        // then
        Assertions.assertThat(names).containsExactly("Remove ads", "Unlock premium", "Copy debug info");
    }

}
