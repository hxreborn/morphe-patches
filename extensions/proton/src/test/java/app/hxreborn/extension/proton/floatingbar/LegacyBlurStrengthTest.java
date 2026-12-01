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
package app.hxreborn.extension.proton.floatingbar;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class LegacyBlurStrengthTest {

    private static final String RADIUS_KEY = "floating_navigation_bar_blur_radius";

    private static final int MAX_RADIUS = 25;

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("hx_protonmail_patches", Context.MODE_PRIVATE);

    @After
    public void clearPreferences() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void savedStrengthBecomesTheRadius() {
        this.preferences.edit().putString("floating_navigation_bar_blur_strength", "12").commit();

        migrate();

        Assert.assertEquals(12, radius());
    }

    @Test
    public void strengthAboveTheMaximumIsClamped() {
        this.preferences.edit().putString("floating_navigation_bar_blur_strength", "40").commit();

        migrate();

        Assert.assertEquals(MAX_RADIUS, radius());
    }

    @Test
    public void legacyBlurSwitchBecomesTheOldDefault() {
        this.preferences.edit().putBoolean("floating_navigation_bar_blur", true).commit();

        migrate();

        Assert.assertEquals(7, radius());
    }

    @Test
    public void invalidStrengthFallsBackToTheLegacySwitch() {
        this.preferences.edit()
            .putString("floating_navigation_bar_blur_strength", "strong")
            .putBoolean("floating_navigation_bar_blur", true)
            .commit();

        migrate();

        Assert.assertEquals(7, radius());
    }

    @Test
    public void glassWithoutBlurUsesTheOldDefault() {
        this.preferences.edit()
            .putString("floating_navigation_bar_blur_strength", "0")
            .putBoolean("floating_navigation_bar_glass", true)
            .commit();

        migrate();

        Assert.assertEquals(7, radius());
    }

    @Test
    public void disabledBlurMigratesAsZero() {
        this.preferences.edit().putBoolean("floating_navigation_bar_blur", false).commit();

        migrate();

        Assert.assertEquals(0, radius());
    }

    @Test
    public void noLegacyKeysWritesNothing() {
        migrate();

        Assert.assertFalse(this.preferences.contains(RADIUS_KEY));
    }

    @Test
    public void existingRadiusIsKept() {
        this.preferences.edit()
            .putInt(RADIUS_KEY, 3)
            .putString("floating_navigation_bar_blur_strength", "12")
            .commit();

        migrate();

        Assert.assertEquals(3, radius());
    }

    private void migrate() {
        LegacyBlurStrength.migrate(this.preferences, RADIUS_KEY, MAX_RADIUS);
    }

    private int radius() {
        return this.preferences.getInt(RADIUS_KEY, -1);
    }

}
