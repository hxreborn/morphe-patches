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
package app.hxreborn.extension.iiec.files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public final class SelectedFilesTest {

    private static final String ALPHA = "/sdcard/project/alpha.py";

    private static final String BETA = "/sdcard/project/beta.py";

    private static final String GAMMA = "/sdcard/project/gamma.py";

    private static final List<String> LISTED = Arrays.asList(ALPHA, BETA, GAMMA);

    @Test
    public void toggleAddsAndRemovesFile() {
        SelectedFiles selected = new SelectedFiles();

        selected.toggle(ALPHA);
        assertTrue(selected.contains(ALPHA));

        selected.toggle(ALPHA);
        assertTrue(selected.isEmpty());
    }

    @Test
    public void inListOrderFollowsListNotSelectionOrder() {
        // given
        SelectedFiles selected = new SelectedFiles();
        selected.toggle(GAMMA);
        selected.toggle(ALPHA);

        // when
        List<String> ordered = selected.inListOrder(LISTED);

        // then
        assertEquals(Arrays.asList(ALPHA, GAMMA), ordered);
    }

    @Test
    public void retainListedDropsFilesFromAnotherFolder() {
        // given
        SelectedFiles selected = new SelectedFiles();
        selected.addAll(LISTED);

        // when
        selected.retainListed(Collections.singletonList(BETA));

        // then
        assertFalse(selected.contains(ALPHA));
        assertTrue(selected.contains(BETA));
        assertFalse(selected.contains(GAMMA));
    }

    @Test
    public void clearEmptiesSelection() {
        SelectedFiles selected = new SelectedFiles();
        selected.addAll(LISTED);

        selected.clear();

        assertTrue(selected.isEmpty());
    }

    @Test
    public void openLabelCountsSelectedFiles() {
        SelectedFiles selected = new SelectedFiles();
        selected.toggle(ALPHA);
        assertEquals("Open 1 file", selected.openLabel());

        selected.addAll(LISTED);
        assertEquals("Open 3 files", selected.openLabel());
    }

}
