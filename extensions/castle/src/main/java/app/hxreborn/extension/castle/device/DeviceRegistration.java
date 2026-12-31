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

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import android.util.Base64;
import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.shared.streams.Streams;

final class DeviceRegistration {

    private static final String LOG_TAG = "hxCastle";

    private static final String REGISTRATION_PATH = "/share-init/v1.8.7/init/ainit?clientType=";

    private static final Pattern SERVER = Pattern.compile("url=(https://[^/]+)");

    private static final int TIMEOUT_MS = 10_000;

    private DeviceRegistration() {

    }

    static String register(String response, String clientType, String reportKey, byte[] responseKey) {
        Matcher server = SERVER.matcher(response);
        if (!server.find()) {
            Log.w(LOG_TAG, "Device registration found no server address");
            return null;
        }
        try {
            URL url = new URL(server.group(1) + REGISTRATION_PATH + clientType);
            return readGuid(post(url, createReport(reportKey.getBytes(StandardCharsets.UTF_8))), responseKey);
        } catch (IOException | GeneralSecurityException | JSONException | IllegalArgumentException ex) {
            Log.w(LOG_TAG, "Device registration failed: " + ex.getClass().getName());
            return null;
        }
    }

    static String createReport(byte[] key) throws GeneralSecurityException, JSONException {
        String device = new JSONObject().put("buildTime", String.valueOf(System.currentTimeMillis())).toString();
        byte[] encrypted = crypt(Cipher.ENCRYPT_MODE, key, device.getBytes(StandardCharsets.UTF_8));
        return new JSONObject().put("val", Base64.encodeToString(encrypted, Base64.NO_WRAP)).toString();
    }

    static String readGuid(String reply, byte[] key) throws GeneralSecurityException, JSONException {
        byte[] json = crypt(Cipher.DECRYPT_MODE, key, Base64.decode(reply, Base64.DEFAULT));
        return new JSONObject(new String(json, StandardCharsets.UTF_8)).getJSONObject("data").getString("guid");
    }

    static byte[] crypt(int mode, byte[] key, byte[] input) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(mode, new SecretKeySpec(key, "AES"), new IvParameterSpec(key));
        return cipher.doFinal(input);
    }

    private static String post(URL url, String body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body.getBytes(StandardCharsets.UTF_8));
            }
            try (InputStream input = connection.getInputStream()) {
                return new String(Streams.readAll(input), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

}
