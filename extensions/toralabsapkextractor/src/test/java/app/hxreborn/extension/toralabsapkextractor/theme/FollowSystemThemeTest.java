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

import android.app.Application;
import android.content.Context;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class FollowSystemThemeTest {

    private static final int FOLLOW_SYSTEM = -1;

    private static final int NIGHT_NO = 1;

    private static final int NIGHT_YES = 2;

    private static final String PREFERENCES = "PREF";

    private static final String FOLLOW_SYSTEM_KEY = "hx_follow_system_theme";

    private final Application context = RuntimeEnvironment.getApplication();

    @After
    public void clearPreferences() {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void startupKeepsTheStoredModeWhenNotFollowingTheSystem() {
        assertEquals(NIGHT_YES, FollowSystemTheme.startupNightMode(context, NIGHT_YES));
        assertEquals(NIGHT_NO, FollowSystemTheme.startupNightMode(context, NIGHT_NO));
    }

    @Test
    public void startupFollowsTheSystemAfterTheAutoChoice() {
        storeFollowSystem(true);

        assertEquals(FOLLOW_SYSTEM, FollowSystemTheme.startupNightMode(context, NIGHT_YES));
    }

    @Test
    public void chosenModeIsKeptAndFollowingIsCleared() {
        storeFollowSystem(true);

        assertEquals(NIGHT_YES, FollowSystemTheme.chosenNightMode(context, NIGHT_YES));
        assertEquals(NIGHT_YES, FollowSystemTheme.startupNightMode(context, NIGHT_YES));
    }

    private void storeFollowSystem(boolean value) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(FOLLOW_SYSTEM_KEY, value)
            .commit();
    }

}
