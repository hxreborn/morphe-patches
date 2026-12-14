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
package app.hxreborn.extension.deepseek.textwave;

import org.junit.Assert;
import org.junit.Test;

public final class WaveColorsTest {

    private static final int NEAR_WHITE = 0xFFECECEC;

    private static final int NEAR_BLACK = 0xFF1B1B1B;

    private static final int LINK_BLUE = 0xFF2F6FED;

    private static final int WARNING_ORANGE = 0xFFE67E22;

    private static final int GREY_BLUE = 0xFF8A93A6;

    private static final int REPLY_TEXT = 0xFF191B23;

    private static final int FAINT_ALPHA = 0x04FFFFFF;

    @Test
    public void waveNeutralTextColors() {
        Assert.assertTrue(WaveColors.waveable(NEAR_WHITE));
        Assert.assertTrue(WaveColors.waveable(NEAR_BLACK));
    }

    @Test
    public void waveSlightlyTintedGreyText() {
        Assert.assertTrue(WaveColors.waveable(GREY_BLUE));
        Assert.assertTrue(WaveColors.waveable(REPLY_TEXT));
    }

    @Test
    public void skipSaturatedTextColors() {
        Assert.assertFalse(WaveColors.waveable(LINK_BLUE));
        Assert.assertFalse(WaveColors.waveable(WARNING_ORANGE));
    }

    @Test
    public void skipNearlyTransparentText() {
        Assert.assertFalse(WaveColors.waveable(FAINT_ALPHA));
    }

    @Test
    public void treatBlackAsUnsaturated() {
        Assert.assertEquals(0f, WaveColors.saturation(0xFF000000), 0f);
    }

    @Test
    public void classifyLightTextOnDarkSurfaces() {
        Assert.assertTrue(WaveColors.lightText(NEAR_WHITE));
        Assert.assertFalse(WaveColors.lightText(NEAR_BLACK));
    }

    @Test
    public void dropTheAlphaFromGradientStops() {
        int[] stops = WaveColors.gradient(0x80ECECEC);

        Assert.assertEquals(0xFFECECEC, stops[0]);
        Assert.assertEquals(stops[0], stops[2]);
        Assert.assertEquals(stops[0], stops[3]);
    }

    @Test
    public void useALightBandOnLightText() {
        Assert.assertEquals(0xFF8EC5FF, WaveColors.gradient(NEAR_WHITE)[1]);
    }

    @Test
    public void useADeepBlueBandOnDarkText() {
        Assert.assertEquals(0xFF4D6BFE, WaveColors.gradient(NEAR_BLACK)[1]);
    }

    @Test
    public void giveEveryStopAPosition() {
        Assert.assertEquals(WaveColors.gradient(NEAR_BLACK).length, WaveColors.STOPS.length);
    }

}
