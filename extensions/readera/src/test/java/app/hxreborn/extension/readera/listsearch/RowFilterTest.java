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
package app.hxreborn.extension.readera.listsearch;

import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

public class RowFilterTest {

    private static final List<String> ROWS = Arrays.asList("first", "second");

    @Test
    public void emptyQueryKeepsTheHostRows() {
        RowFilter filter = new RowFilter();
        filter.setQuery("  ");

        Assert.assertFalse(filter.isActive());
        Assert.assertSame(ROWS, filter.filter(ROWS));
        Assert.assertSame(ROWS, filter.filteredRows(ROWS));
    }

    @Test
    public void itemLookupsReadTheLastFilteredRows() {
        RowFilter filter = new RowFilter();
        filter.setQuery("x");

        List<?> filtered = filter.filter(ROWS);

        Assert.assertTrue(filter.isActive());
        Assert.assertTrue(filtered.isEmpty());
        Assert.assertSame(filtered, filter.filteredRows(ROWS));
    }

    @Test
    public void clearedQueryListsTheHostRowsAgain() {
        RowFilter filter = new RowFilter();
        filter.setQuery("x");
        filter.filter(ROWS);
        filter.setQuery("");

        Assert.assertSame(ROWS, filter.filter(ROWS));
        Assert.assertSame(ROWS, filter.filteredRows(ROWS));
    }

    @Test
    public void emptyQueryFindsTheHostPosition() {
        RowFilter filter = new RowFilter();

        Assert.assertEquals(1, filter.positionOf(ROWS, "second"));
    }

    @Test
    public void filteredOutRowHasNoPosition() {
        RowFilter filter = new RowFilter();
        filter.setQuery("x");

        Assert.assertEquals(-1, filter.positionOf(ROWS, "second"));
    }

    @Test
    public void matchIgnoresCase() {
        Assert.assertTrue(RowFilter.matches(new String[] { "The Quick Fox" }, "quick"));
    }

    @Test
    public void matchChecksEveryText() {
        Assert.assertTrue(RowFilter.matches(new String[] { "quote", "my note" }, "note"));
    }

    @Test
    public void missingTextDoesNotMatch() {
        Assert.assertFalse(RowFilter.matches(new String[] { null, "quote" }, "note"));
    }

}
