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
package app.hxreborn.extension.shared.glass;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class BarStyleSettingTest {

    private static final String PREFERENCES = "bar_style_setting_test";

    private static final String UNKNOWN_STYLE = "neon";

    private SharedPreferences preferences;

    private Activity activity;

    @Before
    public void openPreferences() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.preferences = this.activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    @After
    public void clearPreferences() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void unpatchedBuildDoesNotOfferAStyle() {
        Assert.assertFalse(FloatingBarSetting.offersStyle());
    }

    @Test
    public void unpatchedBuildAlwaysUsesLiquidGlass() {
        Assert.assertEquals(BarStyle.LIQUID_GLASS, BarStyleSetting.style(this.activity));
    }

    @Test
    public void styleDefaultsToLiquidGlass() {
        Assert.assertEquals(BarStyle.LIQUID_GLASS, BarStyleSetting.style(this.preferences, true));
    }

    @Test
    public void storedStyleIsReadWhileOffered() {
        BarStyleSetting.setStyle(this.preferences, BarStyle.MATERIAL_3);

        Assert.assertEquals(BarStyle.MATERIAL_3, BarStyleSetting.style(this.preferences, true));
    }

    @Test
    public void storedStyleIsIgnoredWhileNotOffered() {
        BarStyleSetting.setStyle(this.preferences, BarStyle.MATERIAL_3);

        Assert.assertEquals(BarStyle.LIQUID_GLASS, BarStyleSetting.style(this.preferences, false));
    }

    @Test
    public void unknownStoredValueGivesLiquidGlass() {
        this.preferences.edit().putString(BarStyleSetting.key(), UNKNOWN_STYLE).commit();

        Assert.assertEquals(BarStyle.LIQUID_GLASS, BarStyleSetting.style(this.preferences, true));
    }

    @Test
    public void missingPreferencesGiveLiquidGlass() {
        Assert.assertEquals(BarStyle.LIQUID_GLASS, BarStyleSetting.style(null, true));
    }

    @Test
    public void resetGivesLiquidGlass() {
        BarStyleSetting.setStyle(this.preferences, BarStyle.MATERIAL_3);

        BarStyleSetting.reset(this.preferences);

        Assert.assertEquals(BarStyle.LIQUID_GLASS, BarStyleSetting.style(this.preferences, true));
    }

    @Test
    public void keyAndIconNameUseThePrefixes() {
        Assert.assertEquals(FloatingBarSetting.keyPrefix() + "style", BarStyleSetting.key());
        Assert.assertEquals(FloatingBarSetting.iconPrefix() + "style", BarStyleSetting.iconName());
    }

    @Test
    public void storedValueIsTheStyleKey() {
        BarStyleSetting.setStyle(this.preferences, BarStyle.MATERIAL_3);

        Assert.assertEquals("material_3", this.preferences.getString(BarStyleSetting.key(), null));
    }

    @Test
    public void unknownKeyFallsBackToLiquidGlass() {
        Assert.assertEquals(BarStyle.LIQUID_GLASS, BarStyle.fromKey(null));
        Assert.assertEquals(BarStyle.LIQUID_GLASS, BarStyle.fromKey(UNKNOWN_STYLE));
        Assert.assertEquals(BarStyle.MATERIAL_3, BarStyle.fromKey("material_3"));
    }

    @Test
    public void labelsNameBothStyles() {
        Assert.assertEquals("Liquid glass", BarStyle.LIQUID_GLASS.label(this.activity));
        Assert.assertEquals("Material 3", BarStyle.MATERIAL_3.label(this.activity));
    }

}
