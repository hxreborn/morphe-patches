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
package app.hxreborn.extension.deepseek.bubble;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class UserBubbleColorTest {

    private static final long STOCK_LIGHT_FILL = 0xFFEDF3FE00000000L;

    private static final long STOCK_DARK_FILL = 0xFF33333300000000L;

    private static final long STOCK_DARK_TEXT = 0xFF0F0F0F00000000L;

    private static final long STOCK_LIGHT_TEXT = 0xFFF0F0F000000000L;

    private static final long NEAR_BLACK = 0xFF0F0F0F00000000L;

    private static final long WHITE = 0xFFFFFFFF00000000L;

    private static final long CUSTOM_ORANGE = 0xFFFFE0B200000000L;

    private static final long CUSTOM_GREEN = 0xFF1B5E2000000000L;

    private static final long DISPLAY_P3_FILL = 0xFFEDF3FE00000005L;

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void keepStockFillsWhenNothingIsSaved() {
        Assert.assertEquals(STOCK_LIGHT_FILL, UserBubbleColor.fill(STOCK_LIGHT_FILL));
        Assert.assertEquals(STOCK_DARK_FILL, UserBubbleColor.fill(STOCK_DARK_FILL));
    }

    @Test
    public void keepStockTextWhenNothingIsSaved() {
        Assert.assertEquals(STOCK_DARK_TEXT, UserBubbleColor.text(STOCK_DARK_TEXT));
        Assert.assertEquals(STOCK_LIGHT_TEXT, UserBubbleColor.text(STOCK_LIGHT_TEXT));
    }

    @Test
    public void paintTheLightFillWithTheSavedLightColor() {
        UserBubbleColor.save("FFE0B2", "1B5E20");

        Assert.assertEquals(CUSTOM_ORANGE, UserBubbleColor.fill(STOCK_LIGHT_FILL));
    }

    @Test
    public void paintTheDarkFillWithTheSavedDarkColor() {
        UserBubbleColor.save("FFE0B2", "1B5E20");

        Assert.assertEquals(CUSTOM_GREEN, UserBubbleColor.fill(STOCK_DARK_FILL));
    }

    @Test
    public void keepTheStockFillOfAModeWithNoSavedColor() {
        UserBubbleColor.save("FFE0B2", "");

        Assert.assertEquals(STOCK_DARK_FILL, UserBubbleColor.fill(STOCK_DARK_FILL));
    }

    @Test
    public void pickDarkTextOnTheSavedLightColorWhenTheStockTextIsDark() {
        UserBubbleColor.save("FFE0B2", "1B5E20");

        Assert.assertEquals(NEAR_BLACK, UserBubbleColor.text(STOCK_DARK_TEXT));
    }

    @Test
    public void pickWhiteTextOnTheSavedDarkColorWhenTheStockTextIsLight() {
        UserBubbleColor.save("FFE0B2", "1B5E20");

        Assert.assertEquals(WHITE, UserBubbleColor.text(STOCK_LIGHT_TEXT));
    }

    @Test
    public void pickWhiteTextOnADarkColorSavedForLightMode() {
        UserBubbleColor.save("1B5E20", "");

        Assert.assertEquals(WHITE, UserBubbleColor.text(STOCK_DARK_TEXT));
    }

    @Test
    public void pickDarkTextOnALightColorSavedForDarkMode() {
        UserBubbleColor.save("", "FFE0B2");

        Assert.assertEquals(NEAR_BLACK, UserBubbleColor.text(STOCK_LIGHT_TEXT));
    }

    @Test
    public void keepTheStockTextOfAModeWithNoSavedColor() {
        UserBubbleColor.save("", "1B5E20");

        Assert.assertEquals(STOCK_DARK_TEXT, UserBubbleColor.text(STOCK_DARK_TEXT));
    }

    @Test
    public void keepColorsOutsideSrgbUnchanged() {
        UserBubbleColor.save("FFE0B2", "1B5E20");

        Assert.assertEquals(DISPLAY_P3_FILL, UserBubbleColor.fill(DISPLAY_P3_FILL));
        Assert.assertEquals(DISPLAY_P3_FILL, UserBubbleColor.text(DISPLAY_P3_FILL));
    }

    @Test
    public void keepStockAfterClearingTheSavedColors() {
        UserBubbleColor.save("FFE0B2", "1B5E20");
        UserBubbleColor.save("", "");

        Assert.assertEquals(STOCK_LIGHT_FILL, UserBubbleColor.fill(STOCK_LIGHT_FILL));
        Assert.assertEquals(STOCK_DARK_FILL, UserBubbleColor.fill(STOCK_DARK_FILL));
    }

    @Test
    public void keepStockAfterReset() {
        UserBubbleColor.save("FFE0B2", "1B5E20");
        PatchSettings.resetToDefaults();

        Assert.assertEquals(STOCK_LIGHT_FILL, UserBubbleColor.fill(STOCK_LIGHT_FILL));
    }

    @Test
    public void keepStockWhenTheSavedValueIsCorrupt() {
        PatchSettings.setText(PatchSettings.USER_BUBBLE_COLOR_LIGHT, "not a color");

        Assert.assertEquals(STOCK_LIGHT_FILL, UserBubbleColor.fill(STOCK_LIGHT_FILL));
    }

    @Test
    public void rejectInvalidValuesWithoutChangingSavedColors() {
        UserBubbleColor.save("FFE0B2", "1B5E20");

        Assert.assertFalse(UserBubbleColor.save("FFE0B2", "12345"));
        Assert.assertEquals("1B5E20", UserBubbleColor.savedDark());
    }

    @Test
    public void saveColorsInUppercase() {
        UserBubbleColor.save("ffe0b2", " 1b5e20 ");

        Assert.assertEquals("FFE0B2", UserBubbleColor.savedLight());
        Assert.assertEquals("1B5E20", UserBubbleColor.savedDark());
    }

    @Test
    public void normalizeAcceptsSixHexDigits() {
        Assert.assertEquals("0A1B2C", UserBubbleColor.normalize("0a1b2c"));
    }

    @Test
    public void normalizeTurnsBlankIntoAnEmptyColor() {
        Assert.assertEquals("", UserBubbleColor.normalize("   "));
    }

    @Test
    public void normalizeRejectsShortAndLongValues() {
        Assert.assertNull(UserBubbleColor.normalize("FFF"));
        Assert.assertNull(UserBubbleColor.normalize("FFE0B2A"));
    }

    @Test
    public void normalizeRejectsNonHexAndHashPrefix() {
        Assert.assertNull(UserBubbleColor.normalize("GGGGGG"));
        Assert.assertNull(UserBubbleColor.normalize("#FFE0B2"));
    }

    @Test
    public void keepHexDigitsDropsOtherCharacters() {
        Assert.assertEquals("1aF", UserBubbleColor.keepHexDigits("#1 a-F١"));
    }

    @Test
    public void classifyStockPaletteColorsAsLightOrDark() {
        Assert.assertTrue(UserBubbleColor.isLight(0xEDF3FE));
        Assert.assertFalse(UserBubbleColor.isLight(0x333333));
    }

    @Test
    public void classifyMidColorsByContrastAgainstBlackAndWhite() {
        Assert.assertTrue(UserBubbleColor.isLight(0xFFE0B2));
        Assert.assertFalse(UserBubbleColor.isLight(0x1B5E20));
        Assert.assertTrue(UserBubbleColor.isLight(0xFFFFFF));
        Assert.assertFalse(UserBubbleColor.isLight(0x000000));
    }

    @Test
    public void summaryNamesOnlyTheSavedModes() {
        Assert.assertEquals("", UserBubbleColor.summary("", "", "Light", "Dark"));
        Assert.assertEquals("Light EDF3FE", UserBubbleColor.summary("EDF3FE", "", "Light", "Dark"));
        Assert.assertEquals("Dark 333333", UserBubbleColor.summary("", "333333", "Light", "Dark"));
        Assert.assertEquals("Light EDF3FE, Dark 333333",
                UserBubbleColor.summary("EDF3FE", "333333", "Light", "Dark"));
    }

}
