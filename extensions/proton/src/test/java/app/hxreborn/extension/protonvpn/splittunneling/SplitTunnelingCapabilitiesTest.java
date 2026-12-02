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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import java.io.IOException;
import java.io.StringReader;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.util.Xml;

import app.hxreborn.extension.proton.PatchedBuild;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowPackageManager;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

@RunWith(RobolectricTestRunner.class)
public final class SplitTunnelingCapabilitiesTest {

    private static final String MAIL_APP = "com.example.mail";

    private static final String MESSAGES_APP = "com.example.messages";

    private static final String MAPS_APP = "com.example.places";

    private static final String WALLET_APP = "com.example.wallet";

    private static final String PLAIN_APP = "com.example.plain";

    private static final String HOST_APDU_ACTION = "android.nfc.cardemulation.action.HOST_APDU_SERVICE";

    private static final String BIND_NFC_SERVICE = "android.permission.BIND_NFC_SERVICE";

    private static final String PAYMENT_DESCRIPTION = "<host-apdu-service xmlns:android=\"http://schemas.android.com/apk/res/android\">"
            + "<aid-group android:category=\"payment\"><aid-filter android:name=\"A0000000041010\"/></aid-group>"
            + "</host-apdu-service>";

    private static final String OTHER_DESCRIPTION = "<host-apdu-service xmlns:android=\"http://schemas.android.com/apk/res/android\">"
            + "<aid-group android:category=\"other\"><aid-filter android:name=\"F0010203040506\"/></aid-group>"
            + "</host-apdu-service>";

    private static final String EMPTY_DESCRIPTION = "<host-apdu-service xmlns:android=\"http://schemas.android.com/apk/res/android\"/>";

    private ShadowPackageManager packages;

    private PackageManager packageManager;

    @Before
    public void installNothing() {
        final Context context = PatchedBuild.useApplicationContext();
        this.packageManager = context.getPackageManager();
        this.packages = shadowOf(this.packageManager);
    }

    private void installOpener(String packageName, String action, String scheme) {
        install(packageName);
        addOpener(packageName, action, scheme);
    }

    private void addOpener(String packageName, String action, String scheme) {
        final ComponentName activity = new ComponentName(packageName, packageName + ".Open");
        this.packages.addActivityIfNotPresent(activity);
        final IntentFilter filter = new IntentFilter(action);
        filter.addCategory(Intent.CATEGORY_DEFAULT);
        filter.addDataScheme(scheme);
        this.packages.addIntentFilterForActivity(activity, filter);
    }

    private void installCardService(String packageName, String permission) throws PackageManager.NameNotFoundException {
        install(packageName);
        final ServiceInfo service = new ServiceInfo();
        service.packageName = packageName;
        service.name = packageName + ".Card";
        service.permission = permission;
        service.applicationInfo = this.packageManager.getApplicationInfo(packageName, 0);
        this.packages.addOrUpdateService(service);
        this.packages.addIntentFilterForService(new ComponentName(packageName, service.name),
                new IntentFilter(HOST_APDU_ACTION));
    }

    private void install(String packageName) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        this.packages.installPackage(info);
    }

    private static XmlPullParser parser(String xml) throws XmlPullParserException {
        final XmlPullParser parser = Xml.newPullParser();
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
        parser.setInput(new StringReader(xml));
        return parser;
    }

    @Test
    public void detectsAnEmailAppByItsMailtoHandler() {
        installOpener(MAIL_APP, Intent.ACTION_SENDTO, "mailto");
        installOpener(PLAIN_APP, Intent.ACTION_SENDTO, "tel");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager);

        assertEquals(EnumSet.of(SplitTunnelingCategory.EMAIL), detected.get(MAIL_APP));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void detectsAMessagingAppByItsSmsAndSmstoHandlers() {
        installOpener(MESSAGES_APP, Intent.ACTION_SENDTO, "smsto");
        installOpener("com.example.dialer", Intent.ACTION_VIEW, "sms");
        installOpener(MAIL_APP, Intent.ACTION_SENDTO, "mailto");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager);

        assertEquals(EnumSet.of(SplitTunnelingCategory.MESSAGING), detected.get(MESSAGES_APP));
        assertEquals(EnumSet.of(SplitTunnelingCategory.MESSAGING), detected.get("com.example.dialer"));
        assertFalse(detected.get(MAIL_APP).contains(SplitTunnelingCategory.MESSAGING));
    }

    @Test
    public void detectsAMapsAppByItsGeoHandler() {
        installOpener(MAPS_APP, Intent.ACTION_VIEW, "geo");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager);

        assertEquals(EnumSet.of(SplitTunnelingCategory.MAPS), detected.get(MAPS_APP));
    }

    @Test
    public void keepsEveryCategoryOfAnAppThatOpensSeveralLinkTypes() {
        installOpener(MAIL_APP, Intent.ACTION_SENDTO, "mailto");
        addOpener(MAIL_APP, Intent.ACTION_SENDTO, "smsto");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager);

        assertEquals(EnumSet.of(SplitTunnelingCategory.EMAIL, SplitTunnelingCategory.MESSAGING),
                detected.get(MAIL_APP));
    }

    @Test
    public void ignoresACardServiceThatDoesNotRequireTheNfcBindPermission()
            throws PackageManager.NameNotFoundException {
        installCardService(WALLET_APP, null);

        assertNull(SplitTunnelingCapabilities.read(this.packageManager).get(WALLET_APP));
    }

    @Test
    public void ignoresACardServiceWithoutADescription() throws PackageManager.NameNotFoundException {
        installCardService(WALLET_APP, BIND_NFC_SERVICE);

        assertNull(SplitTunnelingCapabilities.read(this.packageManager).get(WALLET_APP));
    }

    @Test
    public void acceptsAServiceDescriptionWithAPaymentAidGroup() throws XmlPullParserException, IOException {
        assertTrue(SplitTunnelingCapabilities.registersPaymentGroup(parser(PAYMENT_DESCRIPTION)));
    }

    @Test
    public void rejectsAServiceDescriptionWithOnlyAnotherAidGroup() throws XmlPullParserException, IOException {
        assertFalse(SplitTunnelingCapabilities.registersPaymentGroup(parser(OTHER_DESCRIPTION)));
    }

    @Test
    public void rejectsAServiceDescriptionWithoutAidGroups() throws XmlPullParserException, IOException {
        assertFalse(SplitTunnelingCapabilities.registersPaymentGroup(parser(EMPTY_DESCRIPTION)));
    }

}
