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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.io.IOException;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.res.XmlResourceParser;
import android.net.Uri;
import android.util.Log;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

final class SplitTunnelingCapabilities {

    private static final String BROWSER_PROBE_URL = "https://example.com";

    private static final String BROWSER_PROBE_MIME_TYPE = "text/html";

    private static final String EMAIL_PROBE_URL = "mailto:someone@example.com";

    private static final String SMS_PROBE_URL = "sms:+10000000000";

    private static final String SMSTO_PROBE_URL = "smsto:+10000000000";

    private static final String GEO_PROBE_URL = "geo:0,0?q=coffee";

    private static final String HOST_APDU_ACTION = "android.nfc.cardemulation.action.HOST_APDU_SERVICE";

    private static final String HOST_APDU_METADATA = "android.nfc.cardemulation.host_apdu_service";

    private static final String AID_GROUP_TAG = "aid-group";

    private static final String ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android";

    private static final String CATEGORY_ATTRIBUTE = "category";

    private static final String PAYMENT_AID_CATEGORY = "payment";

    private SplitTunnelingCapabilities() {

    }

    static Map<String, Set<SplitTunnelingCategory>> read(PackageManager packageManager) {
        final Map<String, Set<SplitTunnelingCategory>> detected = new HashMap<>();
        markOpeners(detected, packageManager, SplitTunnelingCategory.BROWSER, browserProbes());
        markOpeners(detected, packageManager, SplitTunnelingCategory.EMAIL,
                Arrays.asList(new Intent(Intent.ACTION_VIEW, Uri.parse(EMAIL_PROBE_URL)),
                        new Intent(Intent.ACTION_SENDTO, Uri.parse(EMAIL_PROBE_URL))));
        markOpeners(detected, packageManager, SplitTunnelingCategory.MESSAGING,
                Arrays.asList(new Intent(Intent.ACTION_VIEW, Uri.parse(SMS_PROBE_URL)),
                        new Intent(Intent.ACTION_VIEW, Uri.parse(SMSTO_PROBE_URL)),
                        new Intent(Intent.ACTION_SENDTO, Uri.parse(SMS_PROBE_URL)),
                        new Intent(Intent.ACTION_SENDTO, Uri.parse(SMSTO_PROBE_URL))));
        markOpeners(detected, packageManager, SplitTunnelingCategory.MAPS,
                Arrays.asList(new Intent(Intent.ACTION_VIEW, Uri.parse(GEO_PROBE_URL))));
        markPaymentApps(detected, packageManager);
        return detected;
    }

    static boolean registersPaymentGroup(XmlPullParser parser) throws XmlPullParserException, IOException {
        for (int event = parser.getEventType(); event != XmlPullParser.END_DOCUMENT; event = parser.next()) {
            if (event == XmlPullParser.START_TAG && AID_GROUP_TAG.equals(parser.getName())
                    && PAYMENT_AID_CATEGORY.equals(parser.getAttributeValue(ANDROID_NAMESPACE, CATEGORY_ATTRIBUTE))) {
                return true;
            }
        }
        return false;
    }

    private static List<Intent> browserProbes() {
        final Uri probeUri = Uri.parse(BROWSER_PROBE_URL);
        final Intent untypedProbe = new Intent(Intent.ACTION_VIEW, probeUri).addCategory(Intent.CATEGORY_BROWSABLE);
        final Intent typedProbe = new Intent(Intent.ACTION_VIEW).addCategory(Intent.CATEGORY_BROWSABLE)
            .setDataAndType(probeUri, BROWSER_PROBE_MIME_TYPE);
        return Arrays.asList(untypedProbe, typedProbe);
    }

    private static void markOpeners(Map<String, Set<SplitTunnelingCategory>> detected, PackageManager packageManager,
            SplitTunnelingCategory category, List<Intent> probes) {
        for (Intent probe : probes) {
            for (ResolveInfo resolved : packageManager.queryIntentActivities(probe, PackageManager.MATCH_ALL)) {
                mark(detected, resolved.activityInfo.packageName, category);
            }
        }
    }

    private static void markPaymentApps(Map<String, Set<SplitTunnelingCategory>> detected,
            PackageManager packageManager) {
        final Intent hostApduService = new Intent(HOST_APDU_ACTION);
        for (ResolveInfo resolved : packageManager.queryIntentServices(hostApduService,
                PackageManager.GET_META_DATA | PackageManager.MATCH_ALL)) {
            final ServiceInfo service = resolved.serviceInfo;
            if (Manifest.permission.BIND_NFC_SERVICE.equals(service.permission)
                    && registersPayment(packageManager, service)) {
                mark(detected, service.packageName, SplitTunnelingCategory.PAYMENTS);
            }
        }
    }

    private static boolean registersPayment(PackageManager packageManager, ServiceInfo service) {
        final XmlResourceParser parser = service.loadXmlMetaData(packageManager, HOST_APDU_METADATA);
        if (parser == null) {
            return false;
        }

        try {
            return registersPaymentGroup(parser);
        } catch (XmlPullParserException | IOException ex) {
            Log.w(VpnSettings.LOG_TAG, "A card emulation service description could not be read", ex);
            return false;
        } finally {
            parser.close();
        }
    }

    private static void mark(Map<String, Set<SplitTunnelingCategory>> detected, String packageName,
            SplitTunnelingCategory category) {
        Set<SplitTunnelingCategory> categories = detected.get(packageName);
        if (categories == null) {
            categories = EnumSet.noneOf(SplitTunnelingCategory.class);
            detected.put(packageName, categories);
        }
        categories.add(category);
    }

}
