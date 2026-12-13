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
package app.hxreborn.extension.outlook.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class FooterButtonLayoutTest {

    private static final float DELTA = 0.001f;

    private static final float DENSITY = 3f;

    private static final int BUTTON = 144;

    private static final int SURFACE = 6;

    private static final int LIST_LEFT = 0;

    private static final int LIST_RIGHT = 1280;

    private static final int LIST_BOTTOM = 2835;

    private static final int SLOT_CENTER_X = 1100;

    private static final int SLOT_CENTER_Y = 2718;

    private static final int COMPOSE_GLYPH = 11;

    private static final int CALENDAR_GLYPH = 12;

    private static final int CONTACTS_GLYPH = 13;

    private static final int CALENDAR_CONTENT = 21;

    private static final int CONTACTS_CONTENT = 22;

    private static final int OTHER_PARENT = 23;

    @Test
    public void endInsetPlacesTheButtonCentreOnTheSlotCentre() {
        FooterInsets insets = layout(false, SLOT_CENTER_X, SLOT_CENTER_Y);

        assertEquals(34f, insets.endDp(), DELTA);
    }

    @Test
    public void bottomInsetPlacesTheButtonCentreOnTheSlotCentre() {
        FooterInsets insets = layout(false, SLOT_CENTER_X, SLOT_CENTER_Y);

        assertEquals(15f, insets.bottomDp(), DELTA);
    }

    @Test
    public void rightToLeftMeasuresTheEndInsetFromTheLeftEdge() {
        FooterInsets insets = layout(true, 180, SLOT_CENTER_Y);

        assertEquals(34f, insets.endDp(), DELTA);
    }

    @Test
    public void aSlotCloserToTheEdgeThanTheButtonClampsToZero() {
        FooterInsets insets = layout(false, LIST_RIGHT - 10, LIST_BOTTOM - 10);

        assertEquals(0f, insets.endDp(), DELTA);
        assertEquals(0f, insets.bottomDp(), DELTA);
    }

    @Test
    public void computedInsetsOwnTheirGlyph() {
        assertTrue(layout(false, SLOT_CENTER_X, SLOT_CENTER_Y).owns(COMPOSE_GLYPH));
    }

    @Test
    public void releasedInsetsOwnNoGlyph() {
        assertFalse(FooterInsets.NONE.owns(COMPOSE_GLYPH));
    }

    @Test
    public void equalInsetsCompareEqual() {
        assertEquals(layout(false, SLOT_CENTER_X, SLOT_CENTER_Y), layout(false, SLOT_CENTER_X, SLOT_CENTER_Y));
    }

    @Test
    public void movedInsetsCompareDifferent() {
        assertNotEquals(layout(false, SLOT_CENTER_X, SLOT_CENTER_Y), layout(false, SLOT_CENTER_X - 3, SLOT_CENTER_Y));
    }

    @Test
    public void zeroInsetsAreDistinctFromReleasedInsets() {
        assertNotEquals(FooterInsets.NONE, FooterInsets.of(0f, 0f, COMPOSE_GLYPH));
    }

    @Test
    public void insetsOwnOnlyTheGlyphTheyWereComputedFor() {
        FooterInsets insets = FooterInsets.of(1f, 2f, CALENDAR_GLYPH);

        assertTrue(insets.owns(CALENDAR_GLYPH));
        assertFalse(insets.owns(COMPOSE_GLYPH));
        assertFalse(insets.owns(0));
    }

    @Test
    public void releasedInsetsOwnNothing() {
        assertFalse(FooterInsets.NONE.owns(0));
        assertFalse(FooterInsets.NONE.owns(COMPOSE_GLYPH));
    }

    @Test
    public void insetsForDifferentGlyphsCompareDifferent() {
        assertNotEquals(FooterInsets.of(1f, 2f, CALENDAR_GLYPH), FooterInsets.of(1f, 2f, CONTACTS_GLYPH));
    }

    @Test
    public void insetsKeepTheGlyphTheyWereComputedFor() {
        assertTrue(layout(false, SLOT_CENTER_X, SLOT_CENTER_Y).owns(COMPOSE_GLYPH));
    }

    @Test
    public void calendarContentHostsTheNewEventGlyph() {
        assertEquals(CALENDAR_GLYPH, floatingGlyph(CALENDAR_CONTENT));
    }

    @Test
    public void contactsContentHostsTheNewContactGlyph() {
        assertEquals(CONTACTS_GLYPH, floatingGlyph(CONTACTS_CONTENT));
    }

    @Test
    public void anyOtherFloatingParentHasNoGlyph() {
        assertEquals(0, floatingGlyph(OTHER_PARENT));
    }

    @Test
    public void anUnsetParentIdHasNoGlyph() {
        assertEquals(0, FooterButtonLayout.floatingGlyph(0, 0, CALENDAR_GLYPH, 0, CONTACTS_GLYPH));
    }

    private static int floatingGlyph(int parentId) {
        return FooterButtonLayout.floatingGlyph(parentId, CALENDAR_CONTENT, CALENDAR_GLYPH, CONTACTS_CONTENT,
                CONTACTS_GLYPH);
    }

    private static FooterInsets layout(boolean rtl, int slotCenterX, int slotCenterY) {
        return FooterButtonLayout.insets(LIST_LEFT, LIST_RIGHT, LIST_BOTTOM, slotCenterX, slotCenterY, rtl, BUTTON,
                SURFACE, DENSITY, COMPOSE_GLYPH);
    }

}
