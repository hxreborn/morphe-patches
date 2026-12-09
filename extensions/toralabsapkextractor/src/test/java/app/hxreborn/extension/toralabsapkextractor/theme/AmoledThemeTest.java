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
package app.hxreborn.extension.toralabsapkextractor.theme;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class AmoledThemeTest {

    private static final String PREFERENCES = "PREF";

    private static final String AMOLED_KEY = "hx_amoled";

    private final Activity activity = Robolectric.buildActivity(Activity.class).create().get();

    @After
    public void clearPreferences() {
        activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void keepsTheStockResourcesWhileDisabled() {
        AmoledTheme.selectBlackResources(activity);

        assertEquals(Configuration.UI_MODE_TYPE_NORMAL, uiModeType());
    }

    @Test
    public void selectsTheBlackResourcesWhileEnabled() {
        activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(AMOLED_KEY, true).commit();

        AmoledTheme.selectBlackResources(activity);

        assertEquals(Configuration.UI_MODE_TYPE_DESK, uiModeType());
    }

    @Test
    public void restoresTheStockResourcesAfterTheSwitchIsTurnedOff() {
        final SharedPreferences preferences = activity.getSharedPreferences(PREFERENCES,
                Context.MODE_PRIVATE);
        preferences.edit().putBoolean(AMOLED_KEY, true).commit();
        AmoledTheme.selectBlackResources(activity);

        preferences.edit().putBoolean(AMOLED_KEY, false).commit();
        AmoledTheme.selectBlackResources(activity);

        assertEquals(Configuration.UI_MODE_TYPE_NORMAL, uiModeType());
    }

    private int uiModeType() {
        return activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_TYPE_MASK;
    }

}
