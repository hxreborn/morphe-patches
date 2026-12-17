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
package hx.source;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class LruMapTest {

    @Test
    public void dropsTheEldestEntryBeyondItsCapacity() {
        // given
        LruMap<String> map = new LruMap<>(2);
        map.put("a", "1");
        map.put("b", "2");

        // when
        map.put("c", "3");

        // then
        Assertions.assertThat(map.get("a")).isNull();
        Assertions.assertThat(map.get("b")).isEqualTo("2");
        Assertions.assertThat(map.get("c")).isEqualTo("3");
    }

    @Test
    public void keepsTheEntryThatWasReadLast() {
        // given
        LruMap<String> map = new LruMap<>(2);
        map.put("a", "1");
        map.put("b", "2");
        map.get("a");

        // when
        map.put("c", "3");

        // then
        Assertions.assertThat(map.get("a")).isEqualTo("1");
        Assertions.assertThat(map.containsKey("b")).isFalse();
        Assertions.assertThat(map.containsKey("c")).isTrue();
    }

}
