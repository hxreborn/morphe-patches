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
package app.hxreborn.extension.pepper.switches;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class ComposeSwitchColorsTest {

    private static final long ACCENT = 0xFFFB6001L << 32;

    private static final long WHITE = 0xFFFFFFFFL << 32;

    private static final long STOCK_CHECKED_TRACK = 0x8AFB6001L << 32;

    private static final long STOCK_UNCHECKED_TRACK = 0x616B6D70L << 32;

    private static final long OPAQUE_GREY = 0xFF6B6D70L << 32;

    private static final long FAINT_GREY = 0x1F6B6D70L << 32;

    private static final long DISABLED_THUMB = 0xFFBDBEC0L << 32;

    private static final long DISPLAY_P3_ACCENT = (0x3C00L << 48) | 1L;

    @Test
    public void checkedTrackUsesOpaqueAccent() {
        assertEquals(ACCENT, ComposeSwitchColors.track(true, true, STOCK_CHECKED_TRACK, ACCENT));
    }

    @Test
    public void uncheckedTrackFadesStockColour() {
        assertEquals(FAINT_GREY, ComposeSwitchColors.track(false, true, STOCK_UNCHECKED_TRACK, ACCENT));
    }

    @Test
    public void disabledSwitchKeepsStockColours() {
        assertEquals(STOCK_CHECKED_TRACK, ComposeSwitchColors.track(true, false, STOCK_CHECKED_TRACK, ACCENT));
        assertEquals(ACCENT, ComposeSwitchColors.thumb(true, false, ACCENT, WHITE, STOCK_UNCHECKED_TRACK));
    }

    @Test
    public void checkedThumbUsesStockUncheckedThumb() {
        assertEquals(WHITE, ComposeSwitchColors.thumb(true, true, ACCENT, WHITE, STOCK_UNCHECKED_TRACK));
    }

    @Test
    public void uncheckedThumbAndOutlineShareOpaqueTrackColour() {
        assertEquals(OPAQUE_GREY, ComposeSwitchColors.thumb(false, true, WHITE, WHITE, STOCK_UNCHECKED_TRACK));
        assertEquals(OPAQUE_GREY, ComposeSwitchColors.outline(false, true, STOCK_UNCHECKED_TRACK, DISABLED_THUMB));
    }

    @Test
    public void checkedOutlineIsTransparent() {
        assertEquals(ComposeSwitchColors.TRANSPARENT,
                ComposeSwitchColors.outline(true, true, STOCK_UNCHECKED_TRACK, DISABLED_THUMB));
    }

    @Test
    public void disabledUncheckedOutlineUsesDisabledThumb() {
        assertEquals(DISABLED_THUMB, ComposeSwitchColors.outline(false, false, STOCK_UNCHECKED_TRACK, DISABLED_THUMB));
    }

    @Test
    public void nonSrgbColourKeepsItsAlpha() {
        assertEquals(DISPLAY_P3_ACCENT, ComposeSwitchColors.withAlpha(DISPLAY_P3_ACCENT, 1f));
    }

}
