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
package app.hxreborn.extension.protonvpn.splittunneling;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.io.StringReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.XmlResourceParser;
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

    private static final String BANK_APP = "com.example.bankapp";

    private static final String SHOP_APP = "com.example.shopapp";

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
        if (scheme != null) {
            filter.addDataScheme(scheme);
        }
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

    private void installIssuerService(String packageName) throws PackageManager.NameNotFoundException {
        install(packageName);
        final ServiceInfo service = new ServiceInfo();
        service.packageName = packageName;
        service.name = packageName + ".Issuer";
        service.applicationInfo = this.packageManager.getApplicationInfo(packageName, 0);
        this.packages.addOrUpdateService(service);
        this.packages.addIntentFilterForService(new ComponentName(packageName, service.name),
                new IntentFilter("com.google.android.gms.tapandpay.issuer.GENERATE_PAYMENT_CREDENTIALS"));
    }

    private void installWithMetaData(String packageName, String key) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.applicationInfo.metaData = new android.os.Bundle();
        info.applicationInfo.metaData.putString(key, "2.20");
        this.packages.installPackage(info);
    }

    private void installWithBooleanMetaData(String packageName, String key, boolean value) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.applicationInfo.metaData = new android.os.Bundle();
        info.applicationInfo.metaData.putBoolean(key, value);
        this.packages.installPackage(info);
    }

    private void installCheckoutAppWithPermissions(String packageName, String... permissions) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.applicationInfo.metaData = new android.os.Bundle();
        info.applicationInfo.metaData.putBoolean("com.google.android.gms.wallet.api.enabled", true);
        info.requestedPermissions = permissions;
        this.packages.installPackage(info);
    }

    private void installWithPermissions(String packageName, String... permissions) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.requestedPermissions = permissions;
        this.packages.installPackage(info);
    }

    private void installStreamingApp(String packageName, boolean cast, boolean pictureInPicture) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        if (cast) {
            info.applicationInfo.metaData = new android.os.Bundle();
            info.applicationInfo.metaData.putString("com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME",
                    "com.example.CastOptionsProvider");
        }
        final android.content.pm.ActivityInfo activity = new android.content.pm.ActivityInfo();
        activity.packageName = packageName;
        activity.name = packageName + ".PlayerActivity";
        if (pictureInPicture) {
            activity.flags = 0x400000;
        }
        info.activities = new android.content.pm.ActivityInfo[] { activity };
        this.packages.installPackage(info);
    }

    private void installPlaidApp(String packageName, boolean activity, boolean metaData, String... permissions) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        if (metaData) {
            info.applicationInfo.metaData = new android.os.Bundle();
            info.applicationInfo.metaData.putString("com.plaid.link.public_key", "test");
        }
        info.requestedPermissions = permissions;
        if (activity) {
            final android.content.pm.ActivityInfo plaidActivity = new android.content.pm.ActivityInfo();
            plaidActivity.packageName = packageName;
            plaidActivity.name = "com.plaid.link.LinkActivity";
            info.activities = new android.content.pm.ActivityInfo[] { plaidActivity };
        }
        this.packages.installPackage(info);
    }

    private void installFinanceSdkApp(String packageName, String activityName) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        final android.content.pm.ActivityInfo activity = new android.content.pm.ActivityInfo();
        activity.packageName = packageName;
        activity.name = activityName;
        info.activities = new android.content.pm.ActivityInfo[] { activity };
        this.packages.installPackage(info);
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

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertEquals(EnumSet.of(SplitTunnelingCategory.EMAIL), detected.get(MAIL_APP));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void detectsAMessagingAppByItsSmsAndSmstoHandlers() {
        installOpener(MESSAGES_APP, Intent.ACTION_SENDTO, "smsto");
        installOpener("com.example.dialer", Intent.ACTION_VIEW, "sms");
        installOpener(MAIL_APP, Intent.ACTION_SENDTO, "mailto");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertEquals(EnumSet.of(SplitTunnelingCategory.MESSAGING), detected.get(MESSAGES_APP));
        assertEquals(EnumSet.of(SplitTunnelingCategory.MESSAGING), detected.get("com.example.dialer"));
        assertFalse(detected.get(MAIL_APP).contains(SplitTunnelingCategory.MESSAGING));
    }

    @Test
    public void ignoresTelOnlyHandlers() {
        installOpener("com.example.dialer", Intent.ACTION_DIAL, "tel");
        installOpener("com.example.voip", Intent.ACTION_VIEW, "tel");
        install(PLAIN_APP);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertNull(detected.get("com.example.dialer"));
        assertNull(detected.get("com.example.voip"));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void ignoresTelecomServiceAppsNoCallsCategory() throws PackageManager.NameNotFoundException {
        install("com.example.screening");
        final ServiceInfo service = new ServiceInfo();
        service.packageName = "com.example.screening";
        service.name = "com.example.screening.CallScreeningService";
        service.permission = "android.permission.BIND_SCREENING_SERVICE";
        service.applicationInfo = this.packageManager.getApplicationInfo("com.example.screening", 0);
        this.packages.addOrUpdateService(service);
        this.packages.addIntentFilterForService(new ComponentName("com.example.screening", service.name),
                new IntentFilter("android.telecom.CallScreeningService"));
        install(PLAIN_APP);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertNull(detected.get("com.example.screening"));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void ignoresLooseInCallComponentNames() throws PackageManager.NameNotFoundException {
        install("com.example.genericcalling");
        final ServiceInfo service = new ServiceInfo();
        service.packageName = "com.example.genericcalling";
        service.name = "com.example.genericcalling.InCallService";
        service.applicationInfo = this.packageManager.getApplicationInfo("com.example.genericcalling", 0);
        this.packages.addOrUpdateService(service);
        install(PLAIN_APP);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertNull(detected.get("com.example.genericcalling"));
    }

    @Test
    public void detectsAMapsAppByItsGeoHandler() {
        installOpener(MAPS_APP, Intent.ACTION_VIEW, "geo");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertEquals(EnumSet.of(SplitTunnelingCategory.MAPS), detected.get(MAPS_APP));
    }

    @Test
    public void keepsEveryCategoryOfAnAppThatOpensSeveralLinkTypes() {
        installOpener(MAIL_APP, Intent.ACTION_SENDTO, "mailto");
        addOpener(MAIL_APP, Intent.ACTION_SENDTO, "smsto");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertEquals(EnumSet.of(SplitTunnelingCategory.EMAIL, SplitTunnelingCategory.MESSAGING),
                detected.get(MAIL_APP));
    }

    @Test
    public void ignoresACardServiceThatDoesNotRequireTheNfcBindPermission()
            throws PackageManager.NameNotFoundException {
        installCardService(WALLET_APP, null);

        assertNull(SplitTunnelingCapabilities.read(this.packageManager, this.packageManager.getInstalledApplications(0))
            .get(WALLET_APP));
    }

    @Test
    public void ignoresACardServiceWithoutADescription() throws PackageManager.NameNotFoundException {
        installCardService(WALLET_APP, BIND_NFC_SERVICE);

        assertNull(SplitTunnelingCapabilities.read(this.packageManager, this.packageManager.getInstalledApplications(0))
            .get(WALLET_APP));
    }

    @Test
    public void acceptsAServiceDescriptionWithAPaymentAidGroup() throws XmlPullParserException, IOException {
        assertTrue(SplitTunnelingCapabilities.registersPaymentGroup(parser(PAYMENT_DESCRIPTION)));
    }

    @Test
    public void acceptsAPaymentAidGroupWithoutTheAttributeNamespace() throws XmlPullParserException, IOException {
        assertTrue(SplitTunnelingCapabilities
            .registersPaymentGroup(parser("<host-apdu-service><aid-group category=\"payment\"/></host-apdu-service>")));
    }

    @Test
    public void acceptsAPaymentAidGroupWithOnlyTheAttributeResource() throws XmlPullParserException, IOException {
        assertTrue(SplitTunnelingCapabilities.registersPaymentGroup(strippedNames(PAYMENT_DESCRIPTION)));
    }

    @Test
    public void rejectsAnotherAidGroupDescribedAsPayment() throws XmlPullParserException, IOException {
        assertFalse(SplitTunnelingCapabilities.registersPaymentGroup(parser(
                "<host-apdu-service><aid-group category=\"other\" description=\"payment\"/></host-apdu-service>")));
    }

    private static XmlPullParser strippedNames(String document) throws XmlPullParserException {
        final XmlPullParser named = parser(document);
        return (XmlPullParser) Proxy.newProxyInstance(XmlResourceParser.class.getClassLoader(),
                new Class<?>[] { XmlResourceParser.class }, (proxy, method, arguments) -> {
                    if ("getAttributeName".equals(method.getName())) {
                        return "";
                    }
                    if ("getAttributeNameResource".equals(method.getName())) {
                        return "category".equals(named.getAttributeName((int) arguments[0])) ? android.R.attr.category
                                : 0;
                    }
                    return XmlPullParser.class.getMethod(method.getName(), method.getParameterTypes())
                        .invoke(named, arguments);
                });
    }

    @Test
    public void rejectsAServiceDescriptionWithOnlyAnotherAidGroup() throws XmlPullParserException, IOException {
        assertFalse(SplitTunnelingCapabilities.registersPaymentGroup(parser(OTHER_DESCRIPTION)));
    }

    @Test
    public void rejectsAServiceDescriptionWithoutAidGroups() throws XmlPullParserException, IOException {
        assertFalse(SplitTunnelingCapabilities.registersPaymentGroup(parser(EMPTY_DESCRIPTION)));
    }

    @Test
    public void detectsAKnownBankingApp() {
        install("com.revolut.revolut");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertEquals(EnumSet.of(SplitTunnelingCategory.BANKING), detected.get("com.revolut.revolut"));
    }

    @Test
    public void leavesOutAnAppWithOnlyTheTapAndPayIssuerService() throws PackageManager.NameNotFoundException {
        installIssuerService(SHOP_APP);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertNull(detected.get(SHOP_APP));
    }

    @Test
    public void detectsABankingAppByItsSamsungPayIssuerMetaData() {
        installWithMetaData(BANK_APP, "spay_sdk_api_level");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(PackageManager.GET_META_DATA));

        assertEquals(EnumSet.of(SplitTunnelingCategory.BANKING), detected.get(BANK_APP));
    }

    @Test
    public void detectsAUnitedStatesBankByItsPackageName() {
        install("com.infonow.bofa");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertEquals(EnumSet.of(SplitTunnelingCategory.BANKING), detected.get("com.infonow.bofa"));
    }

    @Test
    public void detectsABankingAppByItsMfoundryPackagePrefix() {
        install("com.mfoundry.mb.android.mb_447_1");
        install(PLAIN_APP);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertEquals(EnumSet.of(SplitTunnelingCategory.BANKING), detected.get("com.mfoundry.mb.android.mb_447_1"));
        assertNull(detected.get(PLAIN_APP));
    }

    private void installCategorisedCheckoutApp(String packageName, int category, String... activityNames) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.applicationInfo.category = category;
        info.activities = new android.content.pm.ActivityInfo[activityNames.length];
        for (int index = 0; index < activityNames.length; index++) {
            final android.content.pm.ActivityInfo activity = new android.content.pm.ActivityInfo();
            activity.packageName = packageName;
            activity.name = activityNames[index];
            info.activities[index] = activity;
        }
        this.packages.installPackage(info);
    }

    @Test
    public void detectsSystemApps() {
        installSystemApp("com.example.camera", android.content.pm.ApplicationInfo.FLAG_SYSTEM);
        installSystemApp("com.example.updated", android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP);
        install("com.example.userapp");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(PackageManager.GET_META_DATA));

        assertEquals(EnumSet.of(SplitTunnelingCategory.SYSTEM), detected.get("com.example.camera"));
        assertEquals(EnumSet.of(SplitTunnelingCategory.SYSTEM), detected.get("com.example.updated"));
        assertNull(detected.get("com.example.userapp"));
    }

    private void installSystemApp(String packageName, int flags) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new android.content.pm.ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.applicationInfo.flags = flags;
        this.packages.installPackage(info);
    }

    @Test
    public void detectsAssistantBySignalNotAiKeyword() {
        installOpener("com.example.helper", "android.intent.action.ASSIST", null);
        install("com.example.copilotapp");
        install("com.example.aiapp");
        install(PLAIN_APP);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(PackageManager.GET_META_DATA));

        assertTrue(detected.get("com.example.helper").contains(SplitTunnelingCategory.ASSISTANT));
        assertNull(detected.get("com.example.copilotapp"));
        assertNull(detected.get("com.example.aiapp"));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void detectsAHealthAppByItsHealthConnectPermission() {
        installWithPermissions("com.example.healthapp", "android.permission.health.READ_STEPS");
        installWithPermissions(PLAIN_APP, "android.permission.INTERNET");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(0));

        assertEquals(EnumSet.of(SplitTunnelingCategory.HEALTH), detected.get("com.example.healthapp"));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void healthOnlyByHealthConnectPermission() {
        installWithPermissions("com.example.healthonly", "android.permission.health.READ_HEART_RATE");
        installWithPermissions("com.example.fitnessonly", "android.permission.ACTIVITY_RECOGNITION");
        installWithPermissions("com.example.bodyfitness", "android.permission.BODY_SENSORS");
        install(PLAIN_APP);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(PackageManager.GET_META_DATA));

        assertEquals(EnumSet.of(SplitTunnelingCategory.HEALTH), detected.get("com.example.healthonly"));
        assertNull(detected.get("com.example.fitnessonly"));
        assertNull(detected.get("com.example.bodyfitness"));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void detectsABankingAppByItsPlaidLinkSdk() {
        installPlaidApp("com.example.plaidactivity", true, false, "android.permission.USE_BIOMETRIC");
        installPlaidApp("com.example.plaidmetadata", false, true, "android.permission.USE_FINGERPRINT");
        installPlaidApp("com.example.plaidplain", true, false, "android.permission.CAMERA");
        install(PLAIN_APP);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(PackageManager.GET_META_DATA));

        assertEquals(EnumSet.of(SplitTunnelingCategory.BANKING), detected.get("com.example.plaidactivity"));
        assertEquals(EnumSet.of(SplitTunnelingCategory.BANKING), detected.get("com.example.plaidmetadata"));
        assertNull(detected.get("com.example.plaidplain"));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void detectsBankingAppsByFinanceSdkPrefixes() {
        installFinanceSdkApp("com.example.mitekapp", "com.miteksystems.misnap.workflow.MiSnapWorkflowActivity");
        installFinanceSdkApp("com.example.zerohashapp", "xyz.connect.sdk.CoinbaseLoginActivity");
        install("com.zellepay.zelle");
        install(PLAIN_APP);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(PackageManager.GET_META_DATA));

        assertEquals(EnumSet.of(SplitTunnelingCategory.BANKING), detected.get("com.example.mitekapp"));
        assertEquals(EnumSet.of(SplitTunnelingCategory.BANKING), detected.get("com.example.zerohashapp"));
        assertEquals(EnumSet.of(SplitTunnelingCategory.BANKING), detected.get("com.zellepay.zelle"));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void detectsAVideoAppByCastAndPictureInPicture() {
        installStreamingApp("com.example.streamingapp", true, true);
        installStreamingApp("com.example.castapp", true, false);
        installStreamingApp("com.example.pipapp", false, true);
        installStreamingApp(PLAIN_APP, false, false);

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(PackageManager.GET_META_DATA));

        assertEquals(EnumSet.of(SplitTunnelingCategory.VIDEO), detected.get("com.example.streamingapp"));
        assertNull(detected.get("com.example.castapp"));
        assertNull(detected.get("com.example.pipapp"));
        assertNull(detected.get(PLAIN_APP));
    }

    @Test
    public void manifestVideoIsInSingleVideoCategory() {
        installCategorisedCheckoutApp("com.example.manifestvideo", android.content.pm.ApplicationInfo.CATEGORY_VIDEO,
                "com.example.PlayerActivity");

        final Map<String, Set<SplitTunnelingCategory>> detected = SplitTunnelingCapabilities.read(this.packageManager,
                this.packageManager.getInstalledApplications(PackageManager.GET_META_DATA));

        final SplitTunnelingApp app = new SplitTunnelingApp("com.example.manifestvideo", "Manifest Video",
                android.content.pm.ApplicationInfo.CATEGORY_VIDEO,
                detected.containsKey("com.example.manifestvideo") ? detected.get("com.example.manifestvideo")
                        : java.util.Collections.<SplitTunnelingCategory>emptySet(),
                java.util.Collections.emptySet());
        assertTrue(SplitTunnelingCategory.VIDEO.contains(app));
    }

    @Test
    public void morphedBySignerMatchWithHost() {
        assertTrue(SplitTunnelingCapabilities.morphedBy(new HashSet<>(Arrays.asList("hostcert")),
                new HashSet<>(Arrays.asList("hostcert")), null, null, Collections.emptyList()));
    }

    @Test
    public void morphedByMorpheManagerInstaller() {
        assertTrue(SplitTunnelingCapabilities.morphedBy(Collections.emptySet(), Collections.emptySet(),
                "app.morphe.manager", null, Collections.emptyList()));
        assertTrue(SplitTunnelingCapabilities.morphedBy(Collections.emptySet(), Collections.emptySet(), null,
                "app.morphe.manager", Collections.emptyList()));
    }

    @Test
    public void morphedByMorpheExtensionNamespaceOnly() {
        assertTrue(SplitTunnelingCapabilities.morphedBy(Collections.emptySet(), Collections.emptySet(), null, null,
                Arrays.asList("app.morphe.extension.shared.Utils")));
        assertFalse(SplitTunnelingCapabilities.morphedBy(Collections.emptySet(), Collections.emptySet(), null, null,
                Arrays.asList("app.hxreborn.extension.protonvpn.Foo", "app.revanced.extension.shared.Utils")));
    }

    @Test
    public void notMorphedWithoutAnySignal() {
        assertFalse(SplitTunnelingCapabilities.morphedBy(new HashSet<>(Arrays.asList("hostcert")),
                new HashSet<>(Arrays.asList("othercert")), "com.android.vending", null,
                Arrays.asList("com.example.Main")));
    }

}
