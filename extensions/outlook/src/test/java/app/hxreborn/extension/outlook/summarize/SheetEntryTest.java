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
package app.hxreborn.extension.outlook.summarize;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.view.Menu;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.fakes.RoboMenu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class SheetEntryTest {

    private static final List<Object> ONE_SELECTED = Collections.singletonList(new Object());

    private static final List<Object> TWO_SELECTED = Arrays.asList(new Object(), new Object());

    @Test
    public void oneSelectedMessageShowsTheEntry() {
        assertTrue(SummarizeAction.showsInSheet(true, false, ONE_SELECTED));
    }

    @Test
    public void twoSelectedMessagesShowTheEntry() {
        assertTrue(SummarizeAction.showsInSheet(true, false, TWO_SELECTED));
    }

    @Test
    public void emptySelectionHidesTheEntry() {
        assertFalse(SummarizeAction.showsInSheet(true, false, Collections.emptyList()));
    }

    @Test
    public void otherHostHidesTheEntry() {
        assertFalse(SummarizeAction.showsInSheet(true, false, null));
    }

    @Test
    public void readingPaneShowsTheEntry() {
        assertTrue(SummarizeAction.showsInSheet(true, true, null));
    }

    @Test
    public void disabledSwitchHidesTheEntry() {
        assertFalse(SummarizeAction.showsInSheet(false, false, ONE_SELECTED));
        assertFalse(SummarizeAction.showsInSheet(false, true, null));
    }

    @Test
    public void unpatchedSheetHostHidesTheEntry() {
        assertFalse(SummarizeAction.showsInSheet(new Object()));
    }

    @Test
    public void selectionMenuShowsTheEntryForOneOrMoreMessages() {
        assertTrue(SummarizeAction.showsInSelectionMenu(true, ONE_SELECTED));
        assertTrue(SummarizeAction.showsInSelectionMenu(true, TWO_SELECTED));
    }

    @Test
    public void selectionMenuHidesTheEntryWithoutSelectionOrSwitch() {
        assertFalse(SummarizeAction.showsInSelectionMenu(true, Collections.emptyList()));
        assertFalse(SummarizeAction.showsInSelectionMenu(false, TWO_SELECTED));
    }

    @Test
    public void unpatchedSelectionMenuStaysUnchanged() {
        // given
        Menu menu = new RoboMenu(RuntimeEnvironment.getApplication());

        // when
        SummarizeAction.prepareSelectionMenu(menu, new Object());

        // then
        assertEquals(0, menu.size());
    }

}
