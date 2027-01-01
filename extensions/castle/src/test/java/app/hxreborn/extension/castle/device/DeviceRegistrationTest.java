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
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

import javax.crypto.Cipher;

import android.util.Base64;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public final class DeviceRegistrationTest {

    private static final byte[] KEY = "0123456789abcdef".getBytes(StandardCharsets.UTF_8);

    @Test
    public void reportsAnEncryptedBuildTime() throws Exception {
        String report = new JSONObject(DeviceRegistration.createReport(KEY)).getString("val");

        byte[] device = DeviceRegistration.crypt(Cipher.DECRYPT_MODE, KEY, Base64.decode(report, Base64.DEFAULT));

        assertTrue(new JSONObject(new String(device, StandardCharsets.UTF_8)).getLong("buildTime") > 0);
    }

    @Test
    public void readsTheRegisteredGuid() throws Exception {
        assertEquals("new-guid", DeviceRegistration.readGuid(encrypted("{\"data\":{\"guid\":\"new-guid\"}}"), KEY));
    }

    @Test
    public void refusesAReplyWithoutData() throws Exception {
        String reply = encrypted("{\"code\":500}");

        assertThrows(JSONException.class, () -> DeviceRegistration.readGuid(reply, KEY));
    }

    private static String encrypted(String json) throws GeneralSecurityException {
        byte[] reply = DeviceRegistration.crypt(Cipher.ENCRYPT_MODE, KEY, json.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeToString(reply, Base64.DEFAULT);
    }

}
