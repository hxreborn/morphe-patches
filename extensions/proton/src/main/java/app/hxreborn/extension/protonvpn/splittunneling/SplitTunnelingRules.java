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

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.text.TextUtils;
import android.util.AtomicFile;
import android.util.Log;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

@SuppressWarnings("unused")
public final class SplitTunnelingRules {

    static final String REFRESH_THREAD_NAME = "hxSplitTunnelingRules";

    static final int KEYWORD_CACHE_SCHEMA = 13;

    private static final AtomicBoolean REFRESHING = new AtomicBoolean();

    private static final AtomicBoolean WARMED = new AtomicBoolean();

    private static final String KEYWORD_CACHE_FILE = "split_tunneling_keywords_cache.txt";

    private static String cachedFingerprint;

    private static List<SplitTunnelingApp> cachedApps;

    private static Map<String, CachedEntry> cachedEntries;

    private SplitTunnelingRules() {

    }

    public static boolean routingDiffers(boolean enabled, boolean otherEnabled, Object mode, Object otherMode) {
        final boolean settingsDiffer = enabled != otherEnabled || (enabled && mode != otherMode);
        return settingsDiffer && SplitTunnelingRuleSettings.isActive();
    }

    public static List<String> withMatchingApps(List<String> selected) {
        if (!SplitTunnelingRuleSettings.isActive()) {
            return selected;
        }

        final Context context = Utils.getContext();
        if (context == null) {
            return selected;
        }
        return withMatchingApps(context, selected);
    }

    public static void warmCacheInBackground() {
        final Context context = Utils.getContext();
        if (context != null) {
            warmCacheInBackground(context.getApplicationContext());
        }
    }

    static void warmCacheInBackground(Context context) {
        if (!WARMED.compareAndSet(false, true)) {
            return;
        }
        new Thread(() -> {
            try {
                final List<SplitTunnelingApp> apps = installedApps(context);
                for (SplitTunnelingApp app : apps) {
                    SplitTunnelingIconCache.icon(context, app.packageName);
                }
            } catch (RuntimeException ex) {
                Log.w(VpnSettings.LOG_TAG, "Split tunneling cache warm failed", ex);
                WARMED.set(false);
            }
        }, REFRESH_THREAD_NAME).start();
    }

    static List<String> withMatchingApps(Context context, List<String> selected) {
        try {
            if (SplitTunnelingRuleSettings.hasCurrentMatches()) {
                refreshMatchesInBackground(context.getApplicationContext());
                return union(selected, installedPackages(context, SplitTunnelingRuleSettings.matchedApps()));
            }
            return union(selected, SplitTunnelingApp.packageNames(findAndSaveMatches(context)));
        } catch (RuntimeException ex) {
            Log.w(VpnSettings.LOG_TAG, "Installed app lookup failed, keeping the apps these rules matched last time",
                    ex);
            SplitTunnelingRuleSettings.saveMatchCount(SplitTunnelingRuleSettings.UNKNOWN_MATCH_COUNT);
            return union(selected, SplitTunnelingRuleSettings.matchedApps());
        }
    }

    private static List<SplitTunnelingApp> findAndSaveMatches(Context context) {
        final Set<SplitTunnelingCategory> categories = SplitTunnelingRuleSettings.categories();
        final List<String> keywords = SplitTunnelingRuleSettings.keywords();
        return SplitTunnelingRuleSettings.saveMatchesIfCurrent(categories, keywords, installedApps(context));
    }

    private static void refreshMatchesInBackground(Context context) {
        if (!REFRESHING.compareAndSet(false, true)) {
            return;
        }
        new Thread(() -> {
            try {
                findAndSaveMatches(context);
            } catch (RuntimeException ex) {
                Log.w(VpnSettings.LOG_TAG, "Installed app lookup failed, keeping the saved rule matches", ex);
            } finally {
                REFRESHING.set(false);
            }
        }, REFRESH_THREAD_NAME).start();
    }

    private static List<String> installedPackages(Context context, List<String> packageNames) {
        final PackageManager packageManager = context.getPackageManager();
        final List<String> installed = new ArrayList<>();
        for (String packageName : packageNames) {
            try {
                packageManager.getApplicationInfo(packageName, 0);
                installed.add(packageName);
            } catch (PackageManager.NameNotFoundException ex) {
                Log.i(VpnSettings.LOG_TAG, "A matched app is no longer installed, leaving it out", ex);
            }
        }
        return installed;
    }

    private static List<String> union(List<String> selected, List<String> matchedApps) {
        final Set<String> merged = new LinkedHashSet<>(selected);
        merged.addAll(matchedApps);
        return new ArrayList<>(merged);
    }

    static synchronized List<SplitTunnelingApp> installedApps(Context context) {
        final PackageManager packageManager = context.getPackageManager();
        final Map<String, String> keys = entryKeys(packageManager);
        final String fingerprint = fingerprintOf(keys);
        if (fingerprint.equals(cachedFingerprint) && cachedApps != null) {
            return cachedApps;
        }
        if (cachedEntries == null) {
            cachedEntries = readAppCache(context);
        }
        final Set<String> launcherPackages = launcherPackages(packageManager);
        final List<ApplicationInfo> selectable = new ArrayList<>();
        final List<ApplicationInfo> changed = new ArrayList<>();
        for (ApplicationInfo info : packageManager.getInstalledApplications(PackageManager.GET_META_DATA)) {
            if (isSelectable(context, packageManager, info, launcherPackages)) {
                selectable.add(info);
                final CachedEntry entry = cachedEntries.get(info.packageName);
                if (entry == null || !entry.key.equals(keys.get(info.packageName))) {
                    changed.add(info);
                }
            }
        }
        final SplitTunnelingCapabilities.Detection detection = changed.isEmpty()
                ? new SplitTunnelingCapabilities.Detection(Collections.emptyMap(), Collections.emptyMap(),
                        Collections.emptySet())
                : SplitTunnelingCapabilities.readDetection(packageManager, changed, true, context.getPackageName());
        final Map<String, String> selectableKeys = new HashMap<>();
        final Map<String, CachedEntry> entries = new HashMap<>();
        final List<SplitTunnelingApp> apps = new ArrayList<>();
        for (ApplicationInfo info : selectable) {
            final String key = keys.get(info.packageName);
            if (key != null) {
                selectableKeys.put(info.packageName, key);
            }
            final CachedEntry entry = cachedEntries.get(info.packageName);
            final SplitTunnelingApp app;
            if (entry != null && entry.key.equals(key)) {
                app = entry.app;
                entries.put(info.packageName, entry);
            } else {
                final String label = packageManager.getApplicationLabel(info).toString();
                final Set<String> words = new HashSet<>();
                final Set<String> detectedWords = detection.words.get(info.packageName);
                if (detectedWords != null) {
                    words.addAll(detectedWords);
                }
                SplitTunnelingCapabilities.addWords(words, label);
                app = new SplitTunnelingApp(info.packageName, label, applicationCategory(info),
                        detectedCategories(detection.categories, info.packageName), words,
                        !detection.unreadable.contains(info.packageName));
                if (app.fullyRead && key != null) {
                    entries.put(info.packageName, new CachedEntry(key, app));
                }
            }
            apps.add(app);
        }
        SplitTunnelingIconCache.useEntries(context, selectableKeys);
        Collections.sort(apps, (left, right) -> String.CASE_INSENSITIVE_ORDER.compare(left.label, right.label));
        writeAppCache(context, entries);
        cachedEntries = entries;
        cachedFingerprint = SplitTunnelingApp.allFullyRead(apps) ? fingerprint : null;
        cachedApps = apps;
        return apps;
    }

    private static Set<SplitTunnelingCategory> detectedCategories(Map<String, Set<SplitTunnelingCategory>> detected,
            String packageName) {
        final Set<SplitTunnelingCategory> categories = detected.get(packageName);
        return (categories != null) ? categories : EnumSet.noneOf(SplitTunnelingCategory.class);
    }

    static String appFingerprint(PackageManager packageManager) {
        return fingerprintOf(entryKeys(packageManager));
    }

    static Map<String, String> entryKeys(PackageManager packageManager) {
        final String locale = Locale.getDefault().toLanguageTag();
        final Map<String, String> keys = new HashMap<>();
        for (PackageInfo info : packageManager.getInstalledPackages(0)) {
            final long versionCode = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) ? info.getLongVersionCode()
                    : info.versionCode;
            final boolean enabled = info.applicationInfo == null || info.applicationInfo.enabled;
            keys.put(info.packageName, info.packageName + ':' + versionCode + ':' + info.lastUpdateTime + ':'
                    + (enabled ? 1 : 0) + ':' + locale);
        }
        return keys;
    }

    private static String fingerprintOf(Map<String, String> keys) {
        final List<String> sorted = new ArrayList<>(keys.values());
        Collections.sort(sorted);
        final StringBuilder fingerprint = new StringBuilder();
        for (String key : sorted) {
            fingerprint.append(key).append('\n');
        }
        return fingerprint.toString();
    }

    static Map<String, CachedEntry> readAppCache(Context context) {
        final Map<String, CachedEntry> entries = new HashMap<>();
        final AtomicFile file = appCacheFile(context);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.openRead(), StandardCharsets.UTF_8))) {
            if (!String.valueOf(KEYWORD_CACHE_SCHEMA).equals(reader.readLine())) {
                return entries;
            }
            String line;
            while ((line = reader.readLine()) != null) {
                final String[] fields = line.split("\t", -1);
                if (fields.length != 6) {
                    return new HashMap<>();
                }
                final Set<SplitTunnelingCategory> detected = EnumSet.noneOf(SplitTunnelingCategory.class);
                if (!fields[3].isEmpty()) {
                    for (String id : fields[3].split(",")) {
                        final SplitTunnelingCategory category = categoryById(id);
                        if (category == null) {
                            return new HashMap<>();
                        }
                        detected.add(category);
                    }
                }
                final Set<String> words = new HashSet<>();
                if (!fields[5].isEmpty()) {
                    Collections.addAll(words, fields[5].split(","));
                }
                final SplitTunnelingApp app = new SplitTunnelingApp(fields[1], fields[4], Integer.parseInt(fields[2]),
                        detected, words);
                entries.put(fields[1], new CachedEntry(fields[0], app));
            }
            return entries;
        } catch (FileNotFoundException ex) {
            return entries;
        } catch (IOException | NumberFormatException ex) {
            Log.w(VpnSettings.LOG_TAG, "App cache could not be read, detecting again", ex);
            return new HashMap<>();
        }
    }

    private static SplitTunnelingCategory categoryById(String id) {
        for (SplitTunnelingCategory category : SplitTunnelingCategory.values()) {
            if (category.id.equals(id)) {
                return category;
            }
        }
        return null;
    }

    private static AtomicFile appCacheFile(Context context) {
        return new AtomicFile(new File(context.getFilesDir(), KEYWORD_CACHE_FILE));
    }

    private static void writeAppCache(Context context, Map<String, CachedEntry> entries) {
        final AtomicFile file = appCacheFile(context);
        FileOutputStream output = null;
        try {
            output = file.startWrite();
            final BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8));
            writer.write(String.valueOf(KEYWORD_CACHE_SCHEMA));
            writer.newLine();
            for (CachedEntry entry : entries.values()) {
                final SplitTunnelingApp app = entry.app;
                final List<String> ids = new ArrayList<>();
                for (SplitTunnelingCategory category : app.detected) {
                    ids.add(category.id);
                }
                writer.write(entry.key);
                writer.write('\t');
                writer.write(app.packageName);
                writer.write('\t');
                writer.write(String.valueOf(app.category));
                writer.write('\t');
                writer.write(TextUtils.join(",", ids));
                writer.write('\t');
                writer.write(app.label.replace('\t', ' ').replace('\n', ' '));
                writer.write('\t');
                writer.write(TextUtils.join(",", app.words));
                writer.newLine();
            }
            writer.flush();
            file.finishWrite(output);
        } catch (IOException ex) {
            file.failWrite(output);
            Log.w(VpnSettings.LOG_TAG, "App cache could not be saved", ex);
        }
    }

    private static boolean isSelectable(Context context, PackageManager packageManager, ApplicationInfo info,
            Set<String> launcherPackages) {
        if (info.packageName.equals(context.getPackageName())) {
            return false;
        }
        final boolean launchable = launcherPackages.contains(info.packageName)
                || packageManager.getLaunchIntentForPackage(info.packageName) != null;
        if (!launchable) {
            return false;
        }
        return SplitTunnelingCapabilities.isSystemApp(info) || packageManager
            .checkPermission(Manifest.permission.INTERNET, info.packageName) == PackageManager.PERMISSION_GRANTED;
    }

    private static Set<String> launcherPackages(PackageManager packageManager) {
        final Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        return queryPackages(packageManager, intent);
    }

    private static Set<String> queryPackages(PackageManager packageManager, Intent intent) {
        try {
            return packagesOf(packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL));
        } catch (RuntimeException ex) {
            Log.w(VpnSettings.LOG_TAG, "Launcher query failed, falling back to launch intents", ex);
            return new HashSet<>();
        }
    }

    private static Set<String> packagesOf(List<ResolveInfo> resolved) {
        final Set<String> packages = new HashSet<>();
        if (resolved == null) {
            return packages;
        }
        for (ResolveInfo info : resolved) {
            if (info != null && info.activityInfo != null && info.activityInfo.packageName != null) {
                packages.add(info.activityInfo.packageName);
            }
        }
        return packages;
    }

    private static int applicationCategory(ApplicationInfo info) {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ? info.category : ApplicationInfo.CATEGORY_UNDEFINED;
    }

    static final class CachedEntry {

        private final String key;

        private final SplitTunnelingApp app;

        private CachedEntry(String key, SplitTunnelingApp app) {
            this.key = key;
            this.app = app;
        }

    }

}
