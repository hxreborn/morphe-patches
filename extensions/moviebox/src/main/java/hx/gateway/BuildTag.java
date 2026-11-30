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
package hx.gateway;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

import android.content.Context;
import android.util.Log;
import hx.platform.HostConfig;
import hx.platform.InstalledApp;
import hx.util.Logs;
import hx.util.Streams;
import org.json.JSONException;
import org.json.JSONObject;

public final class BuildTag {

    static final String HEADER = "X-Client-Build";

    private static final String CERTIFICATE_ASSET = "hx.cer";

    private static final String CERTIFICATE_RESOURCE = "assets/" + CERTIFICATE_ASSET;

    private final String certificateSha256;

    private final BuildTagFormat format;

    private final MillisClock clock;

    private final Random random;

    private BuildTag(String certificateSha256, BuildTagFormat format, MillisClock clock, Random random) {
        this.certificateSha256 = certificateSha256;
        this.format = format;
        this.clock = clock;
        this.random = random;
    }

    public static BuildTag fromInstalledApp() {
        BuildTagFormat format = readFormat();
        return (format != null) ? fromInstalledApp(format) : null;
    }

    public static BuildTag fromInstalledApp(BuildTagFormat format) {
        byte[] certificate = readCertificate(BuildTag.class.getClassLoader());
        return (certificate != null) ? fromCertificate(certificate, format) : null;
    }

    private static BuildTagFormat readFormat() {
        try {
            Context context = InstalledApp.context();
            return (context != null) ? HostConfig.read(context).buildTagFormat() : null;
        } catch (IOException | ReflectiveOperationException ex) {
            Log.e(Logs.TAG, "cannot read the build tag format", ex);
            return null;
        }
    }

    static byte[] readCertificate(ClassLoader loader) {
        byte[] packaged = readPackagedCertificate(loader);
        return (packaged != null) ? packaged : readCertificateAsset();
    }

    private static byte[] readPackagedCertificate(ClassLoader loader) {
        try (InputStream resource = loader.getResourceAsStream(CERTIFICATE_RESOURCE)) {
            return (resource != null) ? Streams.readAll(resource) : null;
        } catch (IOException ex) {
            Log.w(Logs.TAG, "cannot read " + CERTIFICATE_RESOURCE + " from the class path", ex);
            return null;
        }
    }

    private static byte[] readCertificateAsset() {
        try (InputStream asset = InstalledApp.context().getAssets().open(CERTIFICATE_ASSET)) {
            return Streams.readAll(asset);
        } catch (Exception ex) {
            Log.e(Logs.TAG, "cannot read " + CERTIFICATE_ASSET, ex);
            return null;
        }
    }

    static BuildTag fromCertificate(byte[] certificate, BuildTagFormat format) {
        return fromCertificate(certificate, format, System::currentTimeMillis, new Random());
    }

    static BuildTag fromCertificate(byte[] certificate, BuildTagFormat format, MillisClock clock, Random random) {
        try {
            return new BuildTag(Digests.sha256Hex(certificate), format, clock, random);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    static String addTo(String clientInfo, String tag) {
        try {
            return new JSONObject(clientInfo).put(HEADER, tag).toString();
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "client info not tagged: " + ex.getMessage());
            return clientInfo;
        }
    }

    String next() {
        String timestamp = this.format.timestamp(this.clock.nowMillis(), this.random);
        String seed = this.certificateSha256 + this.format.salt() + timestamp;
        try {
            return timestamp + "." + Digests.md5Hex(seed.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

}
