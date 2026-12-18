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
package app.hxreborn.extension.deepseek.theme;

import java.util.HashSet;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public final class AccentPresetTest {

    @Test
    public void resolveEveryPresetFromItsId() {
        for (AccentPreset preset : AccentPreset.values()) {
            Assert.assertEquals(preset, AccentPreset.fromId(preset.id(), 31));
        }
    }

    @Test
    public void fallBackToStockBlueForAnUnknownOrEmptyId() {
        Assert.assertEquals(AccentPreset.STOCK_BLUE, AccentPreset.fromId("", 31));
        Assert.assertEquals(AccentPreset.STOCK_BLUE, AccentPreset.fromId("magenta", 31));
        Assert.assertEquals(AccentPreset.STOCK_BLUE, AccentPreset.fromId(null, 31));
    }

    @Test
    public void giveEveryPresetAUniqueIdAndColor() {
        Set<String> ids = new HashSet<>();
        Set<Integer> colors = new HashSet<>();
        for (AccentPreset preset : AccentPreset.values()) {
            Assert.assertTrue(ids.add(preset.id()));
            Assert.assertTrue(colors.add(preset.rgb()));
        }
    }

    @Test
    public void keepEveryStockValueWhenStockBlueIsChosen() {
        Assert.assertEquals(0xFF426EFEL, AccentPreset.STOCK_BLUE.recolor(0xFF426EFEL));
        Assert.assertEquals(0xFF33436BL, AccentPreset.STOCK_BLUE.recolor(0xFF33436BL));
    }

    @Test
    public void recolorStockValuesWhenAnotherPresetIsChosen() {
        Assert.assertEquals(0xFF2E7D32L, AccentPreset.GREEN.recolor(0xFF426EFEL));
    }

    @Test
    public void showTheStockSolidAsTheStockBlueSwatch() {
        Assert.assertEquals(0xFF426EFE, AccentPreset.STOCK_BLUE.swatchColor());
    }

    @Test
    public void showThePresetColorAsItsSwatch() {
        Assert.assertEquals(0xFF2E7D32, AccentPreset.GREEN.swatchColor());
    }

    @Test
    public void keepTheStockSwatchForMaterialYouWithoutASystemPalette() {
        Assert.assertEquals(0xFF426EFE, AccentPreset.MATERIAL_YOU.swatchColor());
    }

    @Test
    public void nameEachLabelResourceAfterThePresetId() {
        Assert.assertEquals("hx_deepseek_accent_graphite", AccentPreset.GRAPHITE.labelResource());
    }

    @Test
    public void offerMaterialYouOnlyFromApi31() {
        Assert.assertFalse(AccentPreset.available(30).contains(AccentPreset.MATERIAL_YOU));
        Assert.assertTrue(AccentPreset.available(31).contains(AccentPreset.MATERIAL_YOU));
        Assert.assertEquals(AccentPreset.values().length - 1, AccentPreset.available(30).size());
        Assert.assertEquals(AccentPreset.values().length, AccentPreset.available(31).size());
    }

    @Test
    public void ignoreASavedMaterialYouChoiceBelowApi31() {
        Assert.assertEquals(AccentPreset.STOCK_BLUE, AccentPreset.fromId("material_you", 30));
        Assert.assertEquals(AccentPreset.MATERIAL_YOU, AccentPreset.fromId("material_you", 31));
    }

    @Test
    public void mapEachStockToneToASystemAccentTone() {
        Assert.assertEquals(android.R.color.system_accent1_600, AccentColors.systemTone(0xFF426EFEL));
        Assert.assertEquals(android.R.color.system_accent1_600, AccentColors.systemTone(0xFF507BF2L));
        Assert.assertEquals(android.R.color.system_accent1_200, AccentColors.systemTone(0xFF6799FEL));
        Assert.assertEquals(android.R.color.system_accent1_100, AccentColors.systemTone(0xFFDEEAFFL));
        Assert.assertEquals(android.R.color.system_accent1_200, AccentColors.systemTone(0xFFD3E2FFL));
        Assert.assertEquals(android.R.color.system_accent1_800, AccentColors.systemTone(0xFF283142L));
        Assert.assertEquals(android.R.color.system_accent1_700, AccentColors.systemTone(0xFF33436BL));
    }

    @Test
    public void leaveTheUserBubbleFillAndOtherValuesAlone() {
        Assert.assertEquals(0, AccentColors.systemTone(0xFFEDF3FEL));
        Assert.assertEquals(0xFFEDF3FEL, AccentPreset.systemRecolor(0xFFEDF3FEL, null, 34));
        Assert.assertEquals(0xFF426EFEL, AccentPreset.systemRecolor(0xFF426EFEL, null, 34));
    }

    @Test
    public void keepStockValuesBelowApi31() {
        Assert.assertEquals(0xFF426EFEL, AccentPreset.systemRecolor(0xFF426EFEL, null, 30));
    }

}
