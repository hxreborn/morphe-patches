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
package app.hxreborn.extension.deepseek.theme;

import org.junit.Assert;
import org.junit.Test;

public final class AccentColorsTest {

    private static final int VIOLET = 0x7C4DFF;

    private static final long TIMESTAMP_LIKE = 1_765_700_000_000L;

    @Test
    public void recognizeEveryStockAccentValue() {
        Assert.assertTrue(AccentColors.isStock(0xFF426EFEL));
        Assert.assertTrue(AccentColors.isStock(0xFF507BF2L));
        Assert.assertTrue(AccentColors.isStock(0xFF6799FEL));
        Assert.assertTrue(AccentColors.isStock(0xFFDEEAFFL));
        Assert.assertTrue(AccentColors.isStock(0xFFD3E2FFL));
        Assert.assertTrue(AccentColors.isStock(0xFF283142L));
        Assert.assertTrue(AccentColors.isStock(0xFF33436BL));
    }

    @Test
    public void ignoreValuesThatAreNotStockAccents() {
        Assert.assertFalse(AccentColors.isStock(TIMESTAMP_LIKE));
        Assert.assertFalse(AccentColors.isStock(0xFFEDF3FEL));
        Assert.assertFalse(AccentColors.isStock(0L));
        Assert.assertFalse(AccentColors.isStock(0xFF426EFE00000000L));
    }

    @Test
    public void passNonStockValuesThrough() {
        Assert.assertEquals(TIMESTAMP_LIKE, AccentColors.remap(TIMESTAMP_LIKE, VIOLET));
        Assert.assertEquals(0xFFEDF3FEL, AccentColors.remap(0xFFEDF3FEL, VIOLET));
    }

    @Test
    public void replaceSolidAccentsWithTheChosenColor() {
        Assert.assertEquals(0xFF7C4DFFL, AccentColors.remap(0xFF426EFEL, VIOLET));
        Assert.assertEquals(0xFF7C4DFFL, AccentColors.remap(0xFF507BF2L, VIOLET));
    }

    @Test
    public void lightenTheDarkAccentTextTowardWhite() {
        Assert.assertEquals(0xFF936DFFL, AccentColors.remap(0xFF6799FEL, VIOLET));
    }

    @Test
    public void tintLightContainersFromWhite() {
        Assert.assertEquals(0xFFF1EDFFL, AccentColors.remap(0xFFDEEAFFL, VIOLET));
        Assert.assertEquals(0xFFE8E0FFL, AccentColors.remap(0xFFD3E2FFL, VIOLET));
    }

    @Test
    public void tintDarkContainersFromTheDarkBase() {
        Assert.assertEquals(0xFF29223DL, AccentColors.remap(0xFF283142L, VIOLET));
        Assert.assertEquals(0xFF30264DL, AccentColors.remap(0xFF33436BL, VIOLET));
    }

    @Test
    public void blendKeepsTheBaseAtZeroPercentAndTheOverlayAtFullPercent() {
        Assert.assertEquals(0x123456, AccentColors.blend(0x123456, 0xABCDEF, 0));
        Assert.assertEquals(0xABCDEF, AccentColors.blend(0x123456, 0xABCDEF, 100));
    }

    @Test
    public void everyPresetKeepsWhiteTextReadable() {
        for (AccentPreset preset : AccentPreset.values()) {
            if (!preset.isStock() && !preset.usesSystemColors()) {
                Assert.assertTrue(preset.name(), contrastAgainstWhite(preset.rgb()) >= 4.5);
            }
        }
    }

    private static double contrastAgainstWhite(int rgb) {
        double luminance = 0.2126 * linear((rgb >> 16) & 0xFF) + 0.7152 * linear((rgb >> 8) & 0xFF)
                + 0.0722 * linear(rgb & 0xFF);
        return 1.05 / (luminance + 0.05);
    }

    private static double linear(int channel) {
        double value = channel / 255.0;
        return (value <= 0.03928) ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

}
