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
package hx.debuginfo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;
import hx.platform.AssetMarker;
import hx.platform.Notices;
import hx.util.Logs;
import org.json.JSONException;
import org.json.JSONObject;

public final class DebugReport {

    public static final String LABEL = "Copy debug info";

    static final String MARKER = "hxreborn/moviebox debug info";

    private static final String EXIT_COUNTRY_URL = "https://ipinfo.io/country";

    private static final int EXIT_COUNTRY_TIMEOUT_MS = 4000;

    private static final Pattern COUNTRY_CODE = Pattern.compile("[A-Z]{2}");

    private static final int MAX_LINE_LENGTH = 8192;

    private static final int JSON_INDENT = 2;

    private static final String ESCAPED_SLASH = "\\/";

    private static final String UNKNOWN = "unknown";

    private static final String PRIVATE_DNS_MODE = "private_dns_mode";

    private static final AtomicBoolean BUILDING = new AtomicBoolean();

    private DebugReport() {
    }

    public static void copyAndShare(Activity activity) {
        if (!BUILDING.compareAndSet(false, true)) {
            return;
        }
        Context context = activity.getApplicationContext();
        new Thread(() -> {
            try {
                String report = build(context);
                activity.runOnUiThread(() -> share(activity, report));
            } finally {
                BUILDING.set(false);
            }
        }, "moviebox-debug").start();
    }

    private static String build(Context context) {
        try {
            JSONObject report = new JSONObject().put("report", MARKER).put("app", app(context)).put("device", device());
            JSONObject network = new JSONObject();
            report.put("network", network);
            addLogSummary(report);
            addNetwork(context, network);
            return format(report);
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "Cannot build the debug report");
            return MARKER + "\nreport failed";
        }
    }

    static String format(JSONObject report) throws JSONException {
        return report.toString(JSON_INDENT).replace(ESCAPED_SLASH, "/");
    }

    private static JSONObject app(Context context) throws JSONException {
        JSONObject app = new JSONObject();
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            app.put("version", (info.versionName != null) ? info.versionName : UNKNOWN)
                .put("versionCode", versionCode(info));
        } catch (PackageManager.NameNotFoundException ex) {
            app.put("version", UNKNOWN);
        }
        return app.put("patches", DebugInfo.patchesVersion())
            .put("premiumUnlocked", AssetMarker.exists(AssetMarker.PREMIUM))
            .put("installer", installer(context));
    }

    @SuppressWarnings("deprecation")
    private static int versionCode(PackageInfo info) {
        return info.versionCode;
    }

    @SuppressWarnings("deprecation")
    private static String installer(Context context) {
        try {
            String installer = context.getPackageManager().getInstallerPackageName(context.getPackageName());
            return (installer != null) ? installer : "none";
        } catch (IllegalArgumentException ex) {
            return UNKNOWN;
        }
    }

    private static JSONObject device() throws JSONException {
        return new JSONObject().put("android", Build.VERSION.RELEASE)
            .put("sdk", Build.VERSION.SDK_INT)
            .put("manufacturer", Build.MANUFACTURER)
            .put("model", Build.MODEL)
            .put("abi", Build.SUPPORTED_ABIS[0])
            .put("locale", Locale.getDefault().toString())
            .put("timeZone", TimeZone.getDefault().getID());
    }

    @SuppressLint("MissingPermission")
    private static void addNetwork(Context context, JSONObject network) throws JSONException {
        ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
        try {
            Network active = manager.getActiveNetwork();
            NetworkCapabilities capabilities = manager.getNetworkCapabilities(active);
            if (capabilities == null) {
                network.put("transport", "offline");
            } else {
                network.put("transport", transport(capabilities))
                    .put("vpn", capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN))
                    .put("metered", !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED))
                    .put("validated", capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED));
            }
        } catch (SecurityException ex) {
            network.put("transport", UNKNOWN);
        }
        String privateDns = Settings.Global.getString(context.getContentResolver(), PRIVATE_DNS_MODE);
        network.put("privateDns", (privateDns != null) ? privateDns : "default");
        TelephonyManager telephony = context.getSystemService(TelephonyManager.class);
        if (telephony != null) {
            network.put("simOperator", telephony.getSimOperatorName())
                .put("simCountry", telephony.getSimCountryIso())
                .put("mobileNetworkCountry", telephony.getNetworkCountryIso());
        }
        network.put("exitCountry", exitCountry());
    }

    private static String transport(NetworkCapabilities capabilities) {
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            return "Wi-Fi";
        }
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            return "mobile";
        }
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            return "ethernet";
        }
        return UNKNOWN;
    }

    private static String exitCountry() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(EXIT_COUNTRY_URL).openConnection();
            connection.setConnectTimeout(EXIT_COUNTRY_TIMEOUT_MS);
            connection.setReadTimeout(EXIT_COUNTRY_TIMEOUT_MS);
            try (InputStream in = connection.getInputStream()) {
                byte[] body = new byte[8];
                int length = in.read(body);
                String country = (length > 0) ? new String(body, 0, length, StandardCharsets.US_ASCII).trim() : "";
                return COUNTRY_CODE.matcher(country).matches() ? country : UNKNOWN;
            }
        } catch (IOException ex) {
            Log.w(Logs.TAG, "Cannot look up the exit country");
            return UNKNOWN;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static void addLogSummary(JSONObject report) throws JSONException {
        try {
            Process process = new ProcessBuilder("logcat", "-d", "--pid=" + android.os.Process.myPid(), "-v", "raw",
                    "-s", Logs.TAG)
                .start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                summarize(reader, report);
            } finally {
                process.destroy();
            }
        } catch (IOException | SecurityException ex) {
            Log.w(Logs.TAG, "Cannot read MovieBox logs");
            report.put("log", "unavailable");
        }
    }

    static void summarize(BufferedReader reader, JSONObject report) throws IOException, JSONException {
        LogSummary summary = new LogSummary();
        for (String line = reader.readLine(); line != null; line = reader.readLine()) {
            if (line.length() <= MAX_LINE_LENGTH) {
                summary.add(line);
            }
        }
        report.put("log", summary.isEmpty() ? "empty" : "read");
        summary.writeTo(report);
    }

    static void share(Activity activity, String report) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            activity.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText(LABEL, report));
        } catch (SecurityException ex) {
            Notices.show("Cannot copy debug info");
        }
        Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, report);
        try {
            activity.startActivity(Intent.createChooser(send, LABEL));
        } catch (ActivityNotFoundException | SecurityException ex) {
            Notices.show("Cannot open share sheet");
        }
    }

}
