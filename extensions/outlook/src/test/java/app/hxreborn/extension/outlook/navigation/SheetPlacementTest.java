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
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class SheetPlacementTest {

    private static final int CAPSULE_LEFT = 100;

    private static final int CAPSULE_RIGHT = 700;

    private static final int SLOT_LEFT = 730;

    private static final int SLOT_RIGHT = 826;

    private static final int MINIMUM_WIDTH = 1000;

    private static final int NARROW_MINIMUM_WIDTH = 600;

    @Test
    public void panelMatchesCapsuleWithoutSlot() {
        SheetPlacement placement = SheetPlacement.around(CAPSULE_LEFT, CAPSULE_RIGHT, false, 0, 0);

        assertEquals(600, placement.width());
        assertEquals(400, placement.centerX());
    }

    @Test
    public void panelSpansCapsuleAndSlotOnTheEndSide() {
        SheetPlacement placement = SheetPlacement.around(CAPSULE_LEFT, CAPSULE_RIGHT, true, SLOT_LEFT, SLOT_RIGHT);

        assertEquals(726, placement.width());
        assertEquals(463, placement.centerX());
    }

    @Test
    public void panelSpansCapsuleAndSlotOnTheStartSide() {
        SheetPlacement placement = SheetPlacement.around(300, 900, true, 100, 270);

        assertEquals(800, placement.width());
        assertEquals(500, placement.centerX());
    }

    @Test
    public void narrowPanelWidensToTheMinimumAroundItsCenter() {
        SheetPlacement placement = SheetPlacement.around(500, 800, false, 0, 0).widenedTo(MINIMUM_WIDTH, 40, 1400);

        assertEquals(MINIMUM_WIDTH, placement.width());
        assertEquals(650, placement.centerX());
    }

    @Test
    public void widenedPanelStaysInsideTheBounds() {
        SheetPlacement placement = SheetPlacement.around(1000, 1300, false, 0, 0).widenedTo(MINIMUM_WIDTH, 40, 1400);

        assertEquals(MINIMUM_WIDTH, placement.width());
        assertEquals(1400 - MINIMUM_WIDTH / 2, placement.centerX());
    }

    @Test
    public void minimumNeverExceedsTheBounds() {
        SheetPlacement placement = SheetPlacement.around(500, 600, false, 0, 0).widenedTo(MINIMUM_WIDTH, 40, 840);

        assertEquals(800, placement.width());
        assertEquals(440, placement.centerX());
    }

    @Test
    public void widePanelKeepsItsWidth() {
        SheetPlacement placement = SheetPlacement.around(CAPSULE_LEFT, CAPSULE_RIGHT, true, SLOT_LEFT, SLOT_RIGHT)
            .widenedTo(NARROW_MINIMUM_WIDTH, 40, 1400);

        assertEquals(726, placement.width());
        assertEquals(463, placement.centerX());
    }

    @Test
    public void touchInsideCountsOnlyUpToTheEndEdges() {
        assertTrue(SheetPlacement.contains(10, 20, 110, 220, 10, 20));
        assertFalse(SheetPlacement.contains(10, 20, 110, 220, 110, 100));
        assertFalse(SheetPlacement.contains(10, 20, 110, 220, 50, 220));
    }

}
