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
package app.hxreborn.extension.castle.device;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public final class DeviceGuidTest {

    private static final String RESPONSE_WITHOUT_ADDRESS = "Response{}";

    private SharedPreferences store;

    @Before
    public void openStore() {
        store = RuntimeEnvironment.getApplication().getSharedPreferences("PhoneDataConfig", Context.MODE_PRIVATE);
    }

    @After
    public void clearStore() {
        store.edit().clear().commit();
    }

    @Test
    public void keepsTheHostGuidWhileNoneIsRegistered() {
        assertNull(DeviceGuid.registeredGuid(store));
    }

    @Test
    public void usesTheRegisteredGuid() {
        store.edit().putString("hx_registered_device_guid", "registered-guid").commit();

        assertEquals("registered-guid", DeviceGuid.registeredGuid(store));
    }

    @Test
    public void doesNotRetryAnUnflaggedResponse() {
        DeviceGuid.observeResponse("{\"inBlacklist\":false}");

        assertFalse(DeviceGuid.shouldRetry(RESPONSE_WITHOUT_ADDRESS, "1", ""));
    }

    @Test
    public void doesNotRetryWhenRegistrationFails() {
        DeviceGuid.observeResponse("{\"inBlacklist\":true}");

        assertFalse(DeviceGuid.shouldRetry(RESPONSE_WITHOUT_ADDRESS, "1", ""));
    }

}
