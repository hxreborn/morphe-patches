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
package app.hxreborn.extension.botim.premium;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class SduiCollectionsTest {

    private static final Map<String, Object> TODO = Collections.singletonMap("id", "slot.botim.home.todo");

    @Test
    public void removesTheVipUpsellItem() {
        assertEquals(Collections.singletonList(TODO), withoutVipUpsell("screen_vip.root"));
    }

    @Test
    public void removesTheVipUpsellSlot() {
        assertEquals(Collections.singletonList(TODO), withoutVipUpsell("slot.botim.home.vip"));
    }

    private static List<Object> withoutVipUpsell(String id) {
        return SduiCollections.withoutVipUpsell(Arrays.asList(Collections.singletonMap("id", id), TODO));
    }

}
