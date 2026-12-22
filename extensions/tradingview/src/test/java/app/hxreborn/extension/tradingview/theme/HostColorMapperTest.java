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
package app.hxreborn.extension.tradingview.theme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class HostColorMapperTest {

    private static final double TONE_TOLERANCE = 1;

    private static final int PRICE_RED = 0xFFF23645;

    private static final int PRICE_GREEN = 0xFF089981;

    private static final int WARNING_ORANGE = 0xFFFF9800;

    private static final int FLAG_BLUE = 0xFF2979FF;

    private static final int BRAND_BLUE = 0xFF2962FF;

    private static final int TRANSLUCENT_GRAY = 0x61F2F2F2;

    private static final int DARK_CONTROL = 0xFF0F0F0F;

    private static final int LIGHT_CONTROL = 0xFFFFFFFF;

    private static final int LIGHT_CHIP = 0xFFF2F2F2;

    private static final int DARK_CHIP = 0xFF2E2E2E;

    private static final ToneRamp SURFACES = new ToneRamp(new int[] { 0xFFFFFF, 0xFFFBFF, 0xF4EFF4, 0xE6E1E6, 0xC9C5CA,
            0xAEAAAE, 0x938F94, 0x787579, 0x605D62, 0x48464A, 0x313033, 0x1C1B1F, 0x000000 });

    private static final ToneRamp ACCENTS = new ToneRamp(new int[] { 0xFFFFFF, 0xFFFBFE, 0xF6EDFF, 0xEADDFF, 0xD0BCFF,
            0xB69DF8, 0x9A82DB, 0x7F67BE, 0x6750A4, 0x4F378B, 0x381E72, 0x21005D, 0x000000 });

    private static final ToneRamp CONTAINERS = new ToneRamp(new int[] { 0xFFFFFF, 0xFFFBFE, 0xF6EDFF, 0xE8DEF8,
            0xCCC2DC, 0xB0A7C0, 0x958DA5, 0x7A7289, 0x625B71, 0x4A4458, 0x332D41, 0x1D192B, 0x000000 });

    private final HostColorMapper balance = new HostColorMapper(ColorStyle.BALANCE, SURFACES, ACCENTS, CONTAINERS);

    private final HostColorMapper vivid = new HostColorMapper(ColorStyle.VIVID, SURFACES, ACCENTS, CONTAINERS);

    private final HostColorMapper neutral = new HostColorMapper(ColorStyle.NEUTRAL, SURFACES, ACCENTS, CONTAINERS);

    @Test
    public void colorsOutsideTheHostPaletteStayUnchanged() {
        for (int color : new int[] { PRICE_RED, PRICE_GREEN, WARNING_ORANGE, FLAG_BLUE }) {
            assertEquals(color, this.balance.recolor(color));
            assertEquals(color, this.vivid.recolor(color));
        }
    }

    @Test
    public void brandBlueKeepsItsTone() {
        int recolored = this.balance.recolor(BRAND_BLUE);

        assertNotEquals(BRAND_BLUE, recolored);
        assertEquals(ToneRamp.tone(BRAND_BLUE), ToneRamp.tone(recolored), TONE_TOLERANCE);
    }

    @Test
    public void graysKeepTheirOrderWithinTheSurfaceToneRange() {
        double previous = 0;
        for (int gray = 0; gray <= 0xFF; gray++) {
            double tone = ToneRamp.tone(this.balance.recolor(0xFF000000 | gray << 16 | gray << 8 | gray));
            assertTrue("gray " + gray, tone >= previous - TONE_TOLERANCE);
            previous = tone;
        }
        assertEquals(6, ToneRamp.tone(this.balance.recolor(0xFF000000)), TONE_TOLERANCE);
        assertEquals(98, ToneRamp.tone(this.balance.recolor(0xFFFFFFFF)), TONE_TOLERANCE);
    }

    @Test
    public void recoloringKeepsAlpha() {
        assertEquals(0x61, this.balance.recolor(TRANSLUCENT_GRAY) >>> 24);
    }

    @Test
    public void onlyNeutralKeepsControlsOnTheSurfaceRamp() {
        assertEquals(this.neutral.recolor(DARK_CONTROL), this.neutral.recolorControl(DARK_CONTROL));
        assertEquals(40, ToneRamp.tone(this.balance.recolorControl(DARK_CONTROL)), TONE_TOLERANCE);
        assertEquals(80, ToneRamp.tone(this.vivid.recolorControl(LIGHT_CONTROL)), TONE_TOLERANCE);
    }

    @Test
    public void onlyNeutralKeepsContainersOnTheSurfaceRamp() {
        assertEquals(this.neutral.recolor(LIGHT_CHIP), this.neutral.recolorContainer(LIGHT_CHIP));
        assertEquals(CONTAINERS.colorAt(90), this.balance.recolorContainer(LIGHT_CHIP) & 0xFFFFFF);
        assertEquals(30, ToneRamp.tone(this.vivid.recolorContainer(DARK_CHIP)), TONE_TOLERANCE);
    }

    @Test
    public void onlyBalanceColorsCards() {
        assertEquals(LIGHT_CHIP, this.neutral.recolorCard(LIGHT_CHIP));
        assertEquals(LIGHT_CHIP, this.vivid.recolorCard(LIGHT_CHIP));
        assertEquals(93, ToneRamp.tone(this.balance.recolorCard(LIGHT_CHIP)), TONE_TOLERANCE);
        assertEquals(20, ToneRamp.tone(this.balance.recolorCard(DARK_CHIP)), TONE_TOLERANCE);
    }

    @Test
    public void chartFrameScriptRecolorsEverythingButBuyBlue() {
        String script = ChartFrameStyle.script(this.vivid);

        assertTrue(script, script.contains("--color-buy: #2962ff;"));
        assertFalse(script, script.contains("--color-tv-blue-500: #2962ff;"));
        assertFalse(script, script.contains("recolor("));
    }

}
