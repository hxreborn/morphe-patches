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
package app.hxreborn.extension.snapseed.export;

import java.util.Collections;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public class ExportSizesTest {

    private static final String[] VALUES = { "0", "4000", "2000", "800" };

    private static final String[] NAMES = { "Do not resize", "4000 px", "2000 px", "800 px" };

    @Test
    public void selectedSizesSortBetweenHostSizes() {
        Assert.assertArrayEquals(new String[] { "0", "8000", "4000", "3000", "2000", "1080", "800" },
                ExportSizes.withSelected(VALUES, VALUES, Set.of("3000", "1080", "8000")));
    }

    @Test
    public void selectedNamesKeepTheHostUnitAndOrder() {
        Assert.assertArrayEquals(new String[] { "Do not resize", "4000 px", "3000 px", "2500 px", "2000 px", "800 px" },
                ExportSizes.withSelected(NAMES, VALUES, Set.of("3000", "2500")));
    }

    @Test
    public void emptySelectionKeepsTheHostList() {
        Assert.assertArrayEquals(NAMES, ExportSizes.withSelected(NAMES, VALUES, Collections.emptySet()));
    }

}
