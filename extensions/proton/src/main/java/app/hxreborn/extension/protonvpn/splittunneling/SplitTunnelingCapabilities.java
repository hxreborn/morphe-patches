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

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import android.Manifest;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.Signature;
import android.content.res.XmlResourceParser;
import android.net.Uri;
import android.os.Build;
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

    private static final String ASSIST_ACTION = "android.intent.action.ASSIST";

    private static final String VOICE_COMMAND_ACTION = "android.intent.action.VOICE_COMMAND";

    private static final String VOICE_INTERACTION_SERVICE_ACTION =
            "android.service.voice.VoiceInteractionService";

    private static final String RECOGNITION_SERVICE_ACTION = "android.speech.RecognitionService";

    private static final String HOST_APDU_ACTION = "android.nfc.cardemulation.action.HOST_APDU_SERVICE";

    private static final String HOST_APDU_METADATA = "android.nfc.cardemulation.host_apdu_service";

    private static final String AID_GROUP_TAG = "aid-group";

    private static final String ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android";

    private static final String CATEGORY_ATTRIBUTE = "category";

    private static final String PAYMENT_AID_CATEGORY = "payment";

    private static final String TAP_AND_PAY_ISSUER_ACTION = "com.google.android.gms.tapandpay.issuer"
            + ".GENERATE_PAYMENT_CREDENTIALS";

    private static final String SAMSUNG_PAY_ISSUER_METADATA = "spay_sdk_api_level";

    private static final String MFOUNDRY_PACKAGE_PREFIX = "com.mfoundry.mb.";

    private static final String HEALTH_CONNECT_PERMISSION_PREFIX = "android.permission.health.";

    private static final String MORPHE_MANAGER_PACKAGE = "app.morphe.manager";

    private static final String MORPHE_EXTENSION_PREFIX = "app.morphe.extension.";

    private static final String CAST_OPTIONS_PROVIDER_METADATA =
            "com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME";

    // Partitions a preinstalled app can live on. Clock showed in
    // No category on a Samsung phone while selectable, so the
    // FLAG_SYSTEM/FLAG_UPDATED_SYSTEM_APP bits alone are not a
    // reliable system read there; the install path backs them up.
    // A MATCH_SYSTEM_ONLY query is not used: it cannot be trusted
    // to filter in every environment, and an unfiltered result
    // would mark every app System.
    private static final String[] SYSTEM_PARTITION_PREFIXES = {
        "/system/", "/system_ext/", "/product/", "/vendor/", "/odm/", "/apex/"
    };

    private static final String[] AGGREGATOR_SDK_PREFIXES = {
        "com.plaid.link.",
        "com.yodlee.",
        "com.finicity.",
        "com.akoya.",
        "com.flinks."
    };

    private static final String[] FINANCE_SDK_PREFIXES = {
        "com.miteksystems.",
        "com.ensenta.",
        "com.alogent.",
        "com.vertifi.",
        "com.flinks.",
        "com.ondotsystems.",
        "com.zellepay.",
        "com.zerohash.",
        "xyz.connect.sdk.",
        "com.q2ebanking.",
        "com.alkami.",
        "com.fiserv.",
        "com.jackhenry.",
        "com.banno.",
        "com.narmi.",
        "com.apiture.",
        "com.lumin.",
        "com.bankjoy.",
        "com.tyfone.",
        "com.accesssoftek.",
        "com.backbase.",
        "com.temenos.",
        "com.finastra."
    };

    private static final int FLAG_SUPPORTS_PICTURE_IN_PICTURE = 0x400000;



    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "activity", "analytics", "android", "androidx", "app", "application", "com", "crashlytics",
            "firebase", "google", "gms", "internal", "kotlin", "main", "net", "org",
            "permission", "provider", "receiver", "service"));

    private SplitTunnelingCapabilities() {

    }



    static Map<String, Set<SplitTunnelingCategory>> read(PackageManager packageManager,
            List<ApplicationInfo> selectableApps) {
        return readDetection(packageManager, selectableApps).categories;
    }

    static Detection readDetection(PackageManager packageManager, List<ApplicationInfo> selectableApps) {
        return readDetection(packageManager, selectableApps, true);
    }

    // harvestWords false when cached keywords are current: word harvesting
    // is skipped, category detection still reads live package state.
    static Detection readDetection(PackageManager packageManager, List<ApplicationInfo> selectableApps,
            boolean harvestWords) {
        return readDetection(packageManager, selectableApps, harvestWords, null);
    }

    static Detection readDetection(PackageManager packageManager, List<ApplicationInfo> selectableApps,
            boolean harvestWords, String hostPackage) {
        final Map<String, Set<SplitTunnelingCategory>> detected = new HashMap<>();
        final Map<String, Set<String>> words = new HashMap<>();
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
        markAssistantApps(detected, packageManager);
        markBankingApps(detected, packageManager, selectableApps);
        markHealthAndVideoApps(detected, words, packageManager, selectableApps, harvestWords, hostPackage);
        return new Detection(detected, words);
    }

    static void addWords(Set<String> words, String text) {
        if (text == null) {
            return;
        }
        final String spaced = text.replaceAll("(?<=[a-z0-9])(?=[A-Z])", " ")
                .replaceAll("(?<=[A-Z])(?=[A-Z][a-z])", " ");
        for (String word : spaced.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            if (word.length() >= 3 && !STOP_WORDS.contains(word)) {
                words.add(word);
            }
        }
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

    // Assistant signal only, not generic AI: assist/voice-command handlers,
    // voice interaction and speech recognition services. Service component
    // names and bind permissions are checked in the per-app pass.
    // No keywords at all: no assistant/copilot/AI label or package word,
    // no ML Kit or TensorFlow alone.
    private static void markAssistantApps(Map<String, Set<SplitTunnelingCategory>> detected,
            PackageManager packageManager) {
        markOpeners(detected, packageManager, SplitTunnelingCategory.ASSISTANT,
                Arrays.asList(new Intent(ASSIST_ACTION), new Intent(VOICE_COMMAND_ACTION)));
        for (String action : Arrays.asList(VOICE_INTERACTION_SERVICE_ACTION, RECOGNITION_SERVICE_ACTION)) {
            for (ResolveInfo resolved : packageManager.queryIntentServices(new Intent(action),
                    PackageManager.MATCH_ALL)) {
                if (resolved.serviceInfo != null) {
                    mark(detected, resolved.serviceInfo.packageName, SplitTunnelingCategory.ASSISTANT);
                }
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

    private static void markBankingApps(Map<String, Set<SplitTunnelingCategory>> detected,
            PackageManager packageManager, List<ApplicationInfo> selectableApps) {
        final Set<String> issuers = new HashSet<>();
        for (ResolveInfo resolved : packageManager.queryIntentServices(new Intent(TAP_AND_PAY_ISSUER_ACTION),
                PackageManager.MATCH_ALL)) {
            issuers.add(resolved.serviceInfo.packageName);
        }

        for (ApplicationInfo info : selectableApps) {
            if (issuers.contains(info.packageName) || info.packageName.startsWith(MFOUNDRY_PACKAGE_PREFIX)
                    || (info.metaData != null && info.metaData.containsKey(SAMSUNG_PAY_ISSUER_METADATA))) {
                mark(detected, info.packageName, SplitTunnelingCategory.BANKING);
            }
        }
    }

    // System read, robust to a missing flag bit: either system
    // flag, or an install path on a system partition.
    static boolean isSystemApp(ApplicationInfo info) {
        if ((info.flags & (ApplicationInfo.FLAG_SYSTEM
                | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0) {
            return true;
        }
        return isSystemPath(info.sourceDir) || isSystemPath(info.publicSourceDir);
    }

    private static boolean isSystemPath(String path) {
        if (path == null) {
            return false;
        }
        for (String prefix : SYSTEM_PARTITION_PREFIXES) {
            if (path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static void markHealthAndVideoApps(Map<String, Set<SplitTunnelingCategory>> detected,
            Map<String, Set<String>> wordsByPackage, PackageManager packageManager,
            List<ApplicationInfo> selectableApps, boolean harvestWords, String hostPackage) {
        final Set<String> hostSigners = (hostPackage != null)
                ? signersOf(packageManager, hostPackage) : new HashSet<>();
        for (ApplicationInfo info : selectableApps) {
            try {
                final PackageInfo packageInfo = packageManager.getPackageInfo(info.packageName,
                        PackageManager.GET_PERMISSIONS | PackageManager.GET_ACTIVITIES
                                | PackageManager.GET_SERVICES | PackageManager.GET_RECEIVERS
                                | PackageManager.GET_PROVIDERS
                                | PackageManager.GET_DISABLED_COMPONENTS);
                if (packageInfo.requestedPermissions != null) {
                    for (String permission : packageInfo.requestedPermissions) {
                        if (permission.startsWith(HEALTH_CONNECT_PERMISSION_PREFIX)) {
                            mark(detected, info.packageName, SplitTunnelingCategory.HEALTH);
                            break;
                        }
                    }
                }
                if (info.metaData != null && info.metaData.containsKey(CAST_OPTIONS_PROVIDER_METADATA)
                        && supportsPictureInPicture(packageInfo)) {
                    mark(detected, info.packageName, SplitTunnelingCategory.VIDEO);
                }
                if (isSystemApp(info)) {
                    mark(detected, info.packageName, SplitTunnelingCategory.SYSTEM);
                }
                if (hasFinanceSdk(info, packageInfo)) {
                    mark(detected, info.packageName, SplitTunnelingCategory.BANKING);
                }
                if (!info.packageName.equals(hostPackage)
                        && isMorphedApp(packageManager, info, packageInfo, hostSigners)) {
                    mark(detected, info.packageName, SplitTunnelingCategory.MORPHED);
                }
                if (isAssistantApp(packageInfo)) {
                    mark(detected, info.packageName, SplitTunnelingCategory.ASSISTANT);
                }
                if (harvestWords) {
                    wordsByPackage.put(info.packageName, wordsOf(info, packageInfo));
                }
            } catch (PackageManager.NameNotFoundException ex) {
                Log.w(VpnSettings.LOG_TAG, "An installed app could not be checked for health or video", ex);
            }
        }
    }


    // Morphed, generic signals only: signing certificate shared
    // with the host app (Morphe signs patched apps with one
    // reusable keystore), installed by Morphe Manager, or an
    // app.morphe.extension. component or meta-data name. No
    // patch-bundle-specific namespaces.
    private static boolean isMorphedApp(PackageManager packageManager, ApplicationInfo info,
            PackageInfo packageInfo, Set<String> hostSigners) {
        return morphedBy(hostSigners, signersOf(packageManager, info.packageName),
                installerOf(packageManager, info.packageName),
                initiatingInstallerOf(packageManager, info.packageName),
                morpheNamesOf(info, packageInfo));
    }

    static boolean morphedBy(Set<String> hostSigners, Set<String> appSigners, String installer,
            String initiatingInstaller, Collection<String> names) {
        if (MORPHE_MANAGER_PACKAGE.equals(installer)
                || MORPHE_MANAGER_PACKAGE.equals(initiatingInstaller)) {
            return true;
        }
        for (String signer : appSigners) {
            if (hostSigners.contains(signer)) {
                return true;
            }
        }
        for (String name : names) {
            if (name != null && name.startsWith(MORPHE_EXTENSION_PREFIX)) {
                return true;
            }
        }
        return false;
    }

    private static Collection<String> morpheNamesOf(ApplicationInfo info,
            PackageInfo packageInfo) {
        final List<String> names = new ArrayList<>();
        if (info.metaData != null) {
            names.addAll(info.metaData.keySet());
        }
        addComponentNames(names, packageInfo.activities);
        addComponentNames(names, packageInfo.services);
        addComponentNames(names, packageInfo.receivers);
        addComponentNames(names, packageInfo.providers);
        return names;
    }

    private static void addComponentNames(List<String> names, ComponentInfo[] components) {
        if (components != null) {
            for (ComponentInfo component : components) {
                names.add(component.name);
            }
        }
    }

    private static Set<String> signersOf(PackageManager packageManager, String packageName) {
        final Set<String> signers = new HashSet<>();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                final PackageInfo info = packageManager.getPackageInfo(packageName,
                        PackageManager.GET_SIGNING_CERTIFICATES);
                if (info.signingInfo != null) {
                    final Signature[] certificates = info.signingInfo.hasMultipleSigners()
                            ? info.signingInfo.getApkContentsSigners()
                            : info.signingInfo.getSigningCertificateHistory();
                    if (certificates != null) {
                        for (Signature certificate : certificates) {
                            signers.add(certificate.toCharsString());
                        }
                    }
                }
            } else {
                @SuppressWarnings("deprecation")
                final PackageInfo info = packageManager.getPackageInfo(packageName,
                        PackageManager.GET_SIGNATURES);
                if (info.signatures != null) {
                    for (Signature signature : info.signatures) {
                        signers.add(signature.toCharsString());
                    }
                }
            }
        } catch (PackageManager.NameNotFoundException | RuntimeException ex) {
            Log.w(VpnSettings.LOG_TAG, "An app signer could not be read", ex);
        }
        return signers;
    }

    private static String installerOf(PackageManager packageManager, String packageName) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                return packageManager.getInstallSourceInfo(packageName).getInstallingPackageName();
            }
            @SuppressWarnings("deprecation")
            final String installer = packageManager.getInstallerPackageName(packageName);
            return installer;
        } catch (PackageManager.NameNotFoundException | RuntimeException ex) {
            return null;
        }
    }

    private static String initiatingInstallerOf(PackageManager packageManager, String packageName) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                return packageManager.getInstallSourceInfo(packageName).getInitiatingPackageName();
            }
        } catch (PackageManager.NameNotFoundException | RuntimeException ex) {
            return null;
        }
        return null;
    }

    private static boolean isAssistantApp(PackageInfo packageInfo) {
        return hasComponentNameContaining(packageInfo.services, "voiceinteractionservice")
                || hasComponentNameContaining(packageInfo.services, "recognitionservice")
                || hasServicePermission(packageInfo.services,
                        "android.permission.BIND_VOICE_INTERACTION")
                || hasServicePermission(packageInfo.services,
                        "android.permission.BIND_SPEECH_RECOGNITION_SERVICE");
    }

    private static boolean hasComponentNameContaining(ComponentInfo[] components, String needle) {
        if (components != null) {
            for (ComponentInfo component : components) {
                if (component.name != null
                        && component.name.toLowerCase(Locale.ROOT).contains(needle)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasServicePermission(ServiceInfo[] services, String permission) {
        if (services != null) {
            for (ServiceInfo service : services) {
                if (permission.equals(service.permission)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Set<String> wordsOf(ApplicationInfo info, PackageInfo packageInfo) {
        final Set<String> words = new HashSet<>();
        addWords(words, info.packageName);
        if (info.metaData != null) {
            for (String key : info.metaData.keySet()) {
                addWords(words, key);
            }
        }
        if (packageInfo.requestedPermissions != null) {
            for (String permission : packageInfo.requestedPermissions) {
                addWords(words, permission);
            }
        }
        addComponentWords(words, packageInfo.activities);
        addComponentWords(words, packageInfo.services);
        addComponentWords(words, packageInfo.receivers);
        addComponentWords(words, packageInfo.providers);
        return words;
    }

    private static void addComponentWords(Set<String> words, ComponentInfo[] components) {
        if (components != null) {
            for (ComponentInfo component : components) {
                addWords(words, component.name);
            }
        }
    }

    private static boolean hasFinanceSdk(ApplicationInfo info, PackageInfo packageInfo) {
        if (matchesAnyPrefix(info, packageInfo, FINANCE_SDK_PREFIXES)) {
            return true;
        }
        return matchesAnyPrefix(info, packageInfo, AGGREGATOR_SDK_PREFIXES)
                && hasBiometric(packageInfo);
    }

    private static boolean hasBiometric(PackageInfo packageInfo) {
        if (packageInfo.requestedPermissions != null) {
            for (String permission : packageInfo.requestedPermissions) {
                if ("android.permission.USE_BIOMETRIC".equals(permission)
                        || "android.permission.USE_FINGERPRINT".equals(permission)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesAnyPrefix(ApplicationInfo info, PackageInfo packageInfo, String[] prefixes) {
        if (matchesPrefix(info.packageName, prefixes)) {
            return true;
        }
        if (info.metaData != null) {
            for (String key : info.metaData.keySet()) {
                if (matchesPrefix(key, prefixes)) {
                    return true;
                }
            }
        }
        if (packageInfo.requestedPermissions != null) {
            for (String permission : packageInfo.requestedPermissions) {
                if (matchesPrefix(permission, prefixes)) {
                    return true;
                }
            }
        }
        return hasComponent(packageInfo.activities, prefixes)
                || hasComponent(packageInfo.services, prefixes)
                || hasComponent(packageInfo.receivers, prefixes)
                || hasComponent(packageInfo.providers, prefixes);
    }

    private static boolean hasComponent(ComponentInfo[] components, String[] prefixes) {
        if (components != null) {
            for (ComponentInfo component : components) {
                if (component.name != null && matchesPrefix(component.name, prefixes)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesPrefix(String value, String[] prefixes) {
        for (String prefix : prefixes) {
            if (value.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static boolean supportsPictureInPicture(PackageInfo packageInfo) {
        if (packageInfo.activities == null) {
            return false;
        }
        for (ActivityInfo activity : packageInfo.activities) {
            if ((activity.flags & FLAG_SUPPORTS_PICTURE_IN_PICTURE) != 0) {
                return true;
            }
        }
        return false;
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

    static final class Detection {

        final Map<String, Set<SplitTunnelingCategory>> categories;

        final Map<String, Set<String>> words;

        Detection(Map<String, Set<SplitTunnelingCategory>> categories, Map<String, Set<String>> words) {
            this.categories = categories;
            this.words = words;
        }
    }
}
