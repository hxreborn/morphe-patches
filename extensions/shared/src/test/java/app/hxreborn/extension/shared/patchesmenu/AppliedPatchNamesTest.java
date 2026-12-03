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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class AppliedPatchNamesTest {

    private static final List<String> KEYS = Arrays.asList("amoledDarkTheme", "removeAds", "unlockPremium");

    @Test
    public void keepsTheNamesOfAppliedKeysInKeyOrder() {
        Map<String, String> names = new HashMap<>();
        names.put("unlockPremium", "Unlock premium");
        names.put("amoledDarkTheme", "AMOLED dark theme");

        assertEquals(Arrays.asList("AMOLED dark theme", "Unlock premium"),
                new ArrayList<>(AppliedPatchNames.of(KEYS, names::get)));
    }

    @Test
    public void isEmptyWhenNoKeyIsApplied() {
        assertEquals(0, AppliedPatchNames.of(KEYS, (key) -> null).size());
    }

}
