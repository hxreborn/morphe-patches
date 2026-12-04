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
package app.hxreborn.extension.outlook.loading;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class LoadingIndicatorTest {

    private static final int ARGB = 0xFF0F6CBD;

    private static final long SRGB_COLOR = ((long) ARGB) << 32;

    private static final long UNSPECIFIED_COLOR = 0x10L;

    private static final long DISPLAY_P3_COLOR = SRGB_COLOR | 0x7L;

    private static final int NO_DEFAULTS = 0;

    private static final int DEFAULT_MODIFIER = 0x1;

    private static final int DEFAULT_COLOR = 0x2;

    @Test
    public void explicitSrgbColorConvertsToArgb() {
        assertTrue(LoadingIndicator.hasExplicitColor(SRGB_COLOR, DEFAULT_MODIFIER));
        assertEquals(ARGB, LoadingIndicator.argb(SRGB_COLOR));
    }

    @Test
    public void defaultColorIsNotExplicit() {
        assertFalse(LoadingIndicator.hasExplicitColor(SRGB_COLOR, DEFAULT_COLOR));
    }

    @Test
    public void unspecifiedColorIsNotExplicit() {
        assertFalse(LoadingIndicator.hasExplicitColor(UNSPECIFIED_COLOR, NO_DEFAULTS));
    }

    @Test
    public void colorOutsideSrgbIsNotExplicit() {
        assertFalse(LoadingIndicator.hasExplicitColor(DISPLAY_P3_COLOR, NO_DEFAULTS));
    }

}
