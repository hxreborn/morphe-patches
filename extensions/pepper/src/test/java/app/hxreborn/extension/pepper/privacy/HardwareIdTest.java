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
package app.hxreborn.extension.pepper.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class HardwareIdTest {

    private static final String PREFERENCES_NAME = "morphe_pepper";

    private static final String PREFERENCE_KEY = "mock_hwid";

    private static final String HARDWARE_ID_PATTERN = "[0-9a-f]{32}";

    private static final String STORED_ID = "0123456789abcdef0123456789abcdef";

    private final Context context = RuntimeEnvironment.getApplication();

    private final SharedPreferences preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);

    @After
    public void clearPreferences() {
        preferences.edit().clear().commit();
    }

    @Test
    public void firstRunGeneratesAndPersistsARandomId() {
        preferences.edit().clear().commit();

        HardwareId.initialize(context);

        String persisted = preferences.getString(PREFERENCE_KEY, null);
        assertTrue(persisted.matches(HARDWARE_ID_PATTERN));
        assertEquals(persisted, HardwareId.getOrCreate());
    }

    @Test
    public void storedIdSurvivesASecondInitialize() {
        preferences.edit().putString(PREFERENCE_KEY, STORED_ID).commit();

        HardwareId.initialize(context);
        HardwareId.initialize(context);

        assertEquals(STORED_ID, HardwareId.getOrCreate());
        assertEquals(STORED_ID, preferences.getString(PREFERENCE_KEY, null));
    }

    @Test
    public void generatedIdIsNotReplacedByASecondInitialize() {
        preferences.edit().clear().commit();

        HardwareId.initialize(context);
        String first = HardwareId.getOrCreate();
        HardwareId.initialize(context);

        assertEquals(first, HardwareId.getOrCreate());
        assertEquals(first, preferences.getString(PREFERENCE_KEY, null));
    }

    @Test
    public void getOrCreateBeforeInitializeReturnsAStableIdThatInitializePersists() {
        preferences.edit().clear().commit();

        String early = HardwareId.getOrCreate();
        assertTrue(early.matches(HARDWARE_ID_PATTERN));
        assertEquals(early, HardwareId.getOrCreate());

        HardwareId.initialize(context);

        assertEquals(early, preferences.getString(PREFERENCE_KEY, null));
    }

}
