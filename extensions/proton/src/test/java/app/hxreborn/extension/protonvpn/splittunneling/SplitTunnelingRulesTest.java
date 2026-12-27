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
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowPackageManager;

@RunWith(RobolectricTestRunner.class)
public final class SplitTunnelingRulesTest {

    private static final String PICKED_APP = "com.example.picked";

    private static final String BANK_APP = "com.example.bank";

    private static final String GAME_APP = "com.example.game";

    private static final String INCLUDE = "INCLUDE_ONLY";

    private static final String EXCLUDE = "EXCLUDE_ONLY";

    private static final long WAIT_SECONDS = 5;

    private static final long MILLIS_PER_SECOND = 1000;

    private Context context;

    private ShadowPackageManager packages;

    @Before
    public void installTheApps() {
        this.context = PatchedBuild.useApplicationContext();
        this.context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
        this.packages = shadowOf(this.context.getPackageManager());
        install(PICKED_APP, ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        install(BANK_APP, ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        install(GAME_APP, ApplicationInfo.CATEGORY_GAME, true, true);
    }

    @After
    public void clearTheFailures() {
        FailingDetailsPackageManager.failingPackage = null;
        FailingDetailsPackageManager.failingSigner = null;
    }

    private void install(String packageName, int category, boolean launchable, boolean internet) {
        install(packageName, packageName, category, launchable, internet);
    }

    private void install(String packageName, String label, int category, boolean launchable, boolean internet) {
        install(packageName, label, category, launchable, internet, 0);
    }

    private void install(String packageName, String label, int category, boolean launchable, boolean internet,
            int flags) {
        install(packageName, label, category, launchable, internet, flags, null);
    }

    private void install(String packageName, String label, int category, boolean launchable, boolean internet,
            int flags, String sourceDir) {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.applicationInfo.nonLocalizedLabel = label;
        info.applicationInfo.category = category;
        info.applicationInfo.flags = flags;
        info.applicationInfo.sourceDir = sourceDir;
        if (internet) {
            info.requestedPermissions = new String[] { Manifest.permission.INTERNET };
            info.requestedPermissionsFlags = new int[] { PackageInfo.REQUESTED_PERMISSION_GRANTED };
        }
        this.packages.installPackage(info);
        if (launchable) {
            final ComponentName activity = new ComponentName(packageName, packageName + ".Main");
            this.packages.addActivityIfNotPresent(activity);
            final IntentFilter filter = new IntentFilter(Intent.ACTION_MAIN);
            filter.addCategory(Intent.CATEGORY_LAUNCHER);
            this.packages.addIntentFilterForActivity(activity, filter);
        }
    }

    private void installMainOnly(String packageName, String label, boolean internet, int flags) {
        install(packageName, label, ApplicationInfo.CATEGORY_UNDEFINED, false, internet, flags);
        final ComponentName activity = new ComponentName(packageName, packageName + ".Main");
        this.packages.addActivityIfNotPresent(activity);
        this.packages.addIntentFilterForActivity(activity, new IntentFilter(Intent.ACTION_MAIN));
    }

    private void installBrowser(String packageName, String label) {
        install(packageName, label, ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        final ComponentName activity = new ComponentName(packageName, packageName + ".Browse");
        this.packages.addActivityIfNotPresent(activity);
        final IntentFilter filter = new IntentFilter(Intent.ACTION_VIEW);
        filter.addCategory(Intent.CATEGORY_DEFAULT);
        filter.addCategory(Intent.CATEGORY_BROWSABLE);
        filter.addDataScheme("https");
        this.packages.addIntentFilterForActivity(activity, filter);
    }

    private void installTypedBrowser(String packageName, String label) {
        install(packageName, label, ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        final ComponentName activity = new ComponentName(packageName, packageName + ".Browse");
        this.packages.addActivityIfNotPresent(activity);
        final IntentFilter filter = new IntentFilter(Intent.ACTION_VIEW);
        filter.addCategory(Intent.CATEGORY_DEFAULT);
        filter.addCategory(Intent.CATEGORY_BROWSABLE);
        filter.addDataScheme("https");
        filter.addDataAuthority("*", null);
        try {
            filter.addDataType("text/html");
        } catch (IntentFilter.MalformedMimeTypeException ex) {
            throw new IllegalStateException(ex);
        }
        this.packages.addIntentFilterForActivity(activity, filter);
    }

    private static List<String> list(String... values) {
        return Arrays.asList(values);
    }

    @Test
    public void keepsTheSelectedAppsWhenNoRuleIsSet() {
        final List<String> selected = list(PICKED_APP);

        assertSame(selected, SplitTunnelingRules.withMatchingApps(selected));
    }

    @Test
    public void rulesRouteDifferentlyWhenTheSwitchOrTheModeChanges() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");

        assertTrue(SplitTunnelingRules.routingDiffers(true, false, INCLUDE, INCLUDE));
        assertTrue(SplitTunnelingRules.routingDiffers(false, true, INCLUDE, INCLUDE));
        assertTrue(SplitTunnelingRules.routingDiffers(true, true, INCLUDE, EXCLUDE));
        assertFalse(SplitTunnelingRules.routingDiffers(true, true, INCLUDE, INCLUDE));
        assertFalse(SplitTunnelingRules.routingDiffers(false, false, INCLUDE, EXCLUDE));
    }

    @Test
    public void withoutRulesTheSwitchAndTheModeMakeNoDifference() {
        assertFalse(SplitTunnelingRules.routingDiffers(true, false, INCLUDE, INCLUDE));
        assertFalse(SplitTunnelingRules.routingDiffers(true, true, INCLUDE, EXCLUDE));
    }

    @Test
    public void addsEveryAppInASelectedCategory() {
        SplitTunnelingRuleSettings.saveCategories(EnumSet.of(SplitTunnelingCategory.GAME));

        assertEquals(list(PICKED_APP, GAME_APP), SplitTunnelingRules.withMatchingApps(list(PICKED_APP)));
    }

    @Test
    public void addsEveryAppMatchingAKeyword() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");

        assertEquals(list(PICKED_APP, BANK_APP), SplitTunnelingRules.withMatchingApps(list(PICKED_APP)));
    }

    @Test
    public void listsAnAppOnceWhenPickedAndMatched() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");

        assertEquals(list(BANK_APP), SplitTunnelingRules.withMatchingApps(list(BANK_APP)));
    }

    @Test
    public void givesMatchesWithNoPickedApps() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");

        assertEquals(list(BANK_APP), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void picksUpAnAppInstalledAfterTheRuleWasSaved() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        install("com.later.bank", ApplicationInfo.CATEGORY_UNDEFINED, true, true);

        assertEquals(list(BANK_APP, "com.later.bank"), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void servesTheSavedMatchesWhileTheBackgroundRefreshIsHeld() throws InterruptedException {
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingRules.withMatchingApps(Collections.emptyList());
        install("com.later.bank", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        final RefreshGate gate = new RefreshGate(this.context);

        final List<String> served = SplitTunnelingRules.withMatchingApps(gate, Collections.emptyList());
        assertTrue(gate.entered.await(WAIT_SECONDS, TimeUnit.SECONDS));
        assertEquals(list(BANK_APP), served);
        gate.release();
        awaitRefreshEnd();

        assertEquals(list(BANK_APP, "com.later.bank"), SplitTunnelingRuleSettings.matchedApps());
    }

    @Test
    public void dropsARefreshOfRulesThatChangedMeanwhile() throws InterruptedException {
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingRules.withMatchingApps(Collections.emptyList());
        final RefreshGate gate = new RefreshGate(this.context);
        SplitTunnelingRules.withMatchingApps(gate, Collections.emptyList());
        assertTrue(gate.entered.await(WAIT_SECONDS, TimeUnit.SECONDS));

        SplitTunnelingRuleSettings.saveKeywordText("game");
        SplitTunnelingRuleSettings.saveMatches(EnumSet.noneOf(SplitTunnelingCategory.class), list("game"),
                Collections.singletonList(new SplitTunnelingApp(GAME_APP, GAME_APP, ApplicationInfo.CATEGORY_GAME,
                        EnumSet.noneOf(SplitTunnelingCategory.class))));
        gate.release();
        awaitRefreshEnd();

        assertTrue(SplitTunnelingRuleSettings.hasCurrentMatches());
        assertEquals(list(GAME_APP), SplitTunnelingRuleSettings.matchedApps());
    }

    private static void awaitRefreshEnd() throws InterruptedException {
        for (Thread thread : Thread.getAllStackTraces().keySet()) {
            if (SplitTunnelingRules.REFRESH_THREAD_NAME.equals(thread.getName())) {
                thread.join(WAIT_SECONDS * MILLIS_PER_SECOND);
                assertFalse(thread.isAlive());
            }
        }
    }

    private static final class RefreshGate extends ContextWrapper {

        private final Thread caller = Thread.currentThread();

        private final CountDownLatch entered = new CountDownLatch(1);

        private final CountDownLatch released = new CountDownLatch(1);

        RefreshGate(Context base) {
            super(base);
        }

        @Override
        public Context getApplicationContext() {
            return this;
        }

        @Override
        public PackageManager getPackageManager() {
            if (Thread.currentThread() != this.caller) {
                this.entered.countDown();
                try {
                    assertTrue(this.released.await(WAIT_SECONDS, TimeUnit.SECONDS));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while the refresh was held", ex);
                }
            }
            return super.getPackageManager();
        }

        void release() {
            this.released.countDown();
        }

    }

    @Test
    public void leavesOutASavedMatchThatWasUninstalled() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingRules.withMatchingApps(Collections.emptyList());
        this.packages.removePackage(BANK_APP);

        assertEquals(Collections.emptyList(), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void selectsAnEmailAppWithTheEmailGroup() {
        SplitTunnelingRuleSettings.saveCategories(EnumSet.of(SplitTunnelingCategory.EMAIL));
        install("com.example.mail", "Mail", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        final ComponentName compose = new ComponentName("com.example.mail", "com.example.mail.Compose");
        this.packages.addActivityIfNotPresent(compose);
        final IntentFilter filter = new IntentFilter(Intent.ACTION_SENDTO);
        filter.addCategory(Intent.CATEGORY_DEFAULT);
        filter.addDataScheme("mailto");
        this.packages.addIntentFilterForActivity(compose, filter);

        assertEquals(list("com.example.mail"), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void selectsLauncherAppsOutsideEveryOtherGroupWithTheNoCategoryGroup() {
        SplitTunnelingRuleSettings.saveCategories(EnumSet.of(SplitTunnelingCategory.UNCATEGORIZED));

        assertEquals(list(BANK_APP, PICKED_APP), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void skipsAppsWithoutALauncherEntry() {
        SplitTunnelingRuleSettings.saveKeywordText("service");
        install("com.example.service", ApplicationInfo.CATEGORY_UNDEFINED, false, true);

        assertEquals(Collections.emptyList(), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void skipsAppsWithoutInternetAccess() {
        SplitTunnelingRuleSettings.saveKeywordText("offline");
        install("com.example.offline", ApplicationInfo.CATEGORY_UNDEFINED, true, false);

        assertEquals(Collections.emptyList(), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void includesLaunchableSystemAppsWithoutInternet() {
        install("com.example.clock", "Clock", ApplicationInfo.CATEGORY_UNDEFINED, true, false,
                ApplicationInfo.FLAG_SYSTEM);
        install("com.example.offlineuser", "Offline User", ApplicationInfo.CATEGORY_UNDEFINED, true, false, 0);
        install("com.example.systemservice", "System Service", ApplicationInfo.CATEGORY_UNDEFINED, false, false,
                ApplicationInfo.FLAG_SYSTEM);

        final Map<String, SplitTunnelingApp> apps = byPackage(SplitTunnelingRules.installedApps(this.context));
        assertTrue(apps.containsKey("com.example.clock"));
        assertTrue(apps.get("com.example.clock").detected.contains(SplitTunnelingCategory.SYSTEM));
        assertFalse(apps.containsKey("com.example.offlineuser"));
        assertFalse(apps.containsKey("com.example.systemservice"));
    }

    @Test
    public void clockOnASystemPartitionIsSystemWithoutTheFlagBit() {
        install("com.example.clock", "Clock", ApplicationInfo.CATEGORY_UNDEFINED, true, false, 0,
                "/product/app/Clock/Clock.apk");

        final Map<String, SplitTunnelingApp> apps = byPackage(SplitTunnelingRules.installedApps(this.context));
        assertTrue(apps.containsKey("com.example.clock"));
        assertTrue(apps.get("com.example.clock").detected.contains(SplitTunnelingCategory.SYSTEM));
        assertFalse(SplitTunnelingCategory.UNCATEGORIZED.contains(apps.get("com.example.clock")));
    }

    @Test
    public void mainOnlyComponentsAreNotSelectable() {
        installMainOnly("com.example.nolaunchsystem", "No Launch System", false, ApplicationInfo.FLAG_SYSTEM);
        installMainOnly("com.example.nolaunchuser", "No Launch User", true, 0);

        final Map<String, SplitTunnelingApp> apps = byPackage(SplitTunnelingRules.installedApps(this.context));
        assertFalse(apps.containsKey("com.example.nolaunchsystem"));
        assertFalse(apps.containsKey("com.example.nolaunchuser"));
    }

    @Test
    public void skipsTheHostApp() {
        SplitTunnelingRuleSettings.saveKeywordText(this.context.getPackageName());
        install(this.context.getPackageName(), ApplicationInfo.CATEGORY_UNDEFINED, true, true);

        assertEquals(Collections.emptyList(), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void matchesKeywordsAgainstTheAppLabel() {
        SplitTunnelingRuleSettings.saveKeywordText("northwind");
        install("com.example.pay", "Northwind Pay", ApplicationInfo.CATEGORY_UNDEFINED, true, true);

        assertEquals(list("com.example.pay"), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void addsEveryBrowserAndNoOtherApp() {
        SplitTunnelingRuleSettings.saveCategories(EnumSet.of(SplitTunnelingCategory.BROWSER));
        installBrowser("com.example.browser.one", "Browser One");
        installBrowser("com.example.browser.two", "Browser Two");

        assertEquals(list("com.example.browser.one", "com.example.browser.two"),
                SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void addsBrowsersWhoseFiltersDeclareAMimeType() {
        SplitTunnelingRuleSettings.saveCategories(EnumSet.of(SplitTunnelingCategory.BROWSER));
        installBrowser("com.example.browser.plain", "Plain Browser");
        installTypedBrowser("com.example.browser.typed", "Typed Browser");
        install("com.example.mailer", "Mailer", ApplicationInfo.CATEGORY_UNDEFINED, true, true);

        assertEquals(list("com.example.browser.plain", "com.example.browser.typed"),
                SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void matchesChromeAndNotGoogleHomeByKeyword() {
        SplitTunnelingRuleSettings.saveKeywordText("chrome");
        installBrowser("com.android.chrome", "Chrome");
        install("com.google.android.apps.chromecast.app", "Home", ApplicationInfo.CATEGORY_UNDEFINED, true, true);

        assertEquals(list("com.android.chrome"), SplitTunnelingRules.withMatchingApps(Collections.emptyList()));
    }

    @Test
    public void readsTheInstalledAppsSortedByLabel() {
        install("com.example.zeta", "Zeta", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        install("com.example.alpha", "alpha", ApplicationInfo.CATEGORY_UNDEFINED, true, true);

        final List<String> labels = new ArrayList<>();
        for (SplitTunnelingApp app : SplitTunnelingRules.installedApps(this.context)) {
            labels.add(app.label);
        }

        assertEquals(list("alpha", BANK_APP, GAME_APP, PICKED_APP, "Zeta"), labels);
    }

    @Test
    public void recordsHowManyAppsTheRulesMatched() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");

        SplitTunnelingRules.withMatchingApps(Collections.emptyList());

        assertEquals(1, SplitTunnelingRuleSettings.matchCount());
    }

    @Test
    public void forgetsTheMatchCountWhenTheAppLookupFails() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingRuleSettings.saveMatchCount(4);

        SplitTunnelingRules.withMatchingApps(failingPackageManager(), list(PICKED_APP));

        assertEquals(SplitTunnelingRuleSettings.UNKNOWN_MATCH_COUNT, SplitTunnelingRuleSettings.matchCount());
    }

    @Test
    public void keepsTheAppsTheRulesMatchedBeforeWhenTheAppLookupFails() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingRules.withMatchingApps(this.context, list(PICKED_APP));

        assertEquals(list(PICKED_APP, BANK_APP),
                SplitTunnelingRules.withMatchingApps(failingPackageManager(), list(PICKED_APP)));
    }

    @Test
    public void dropsTheAppsOfChangedRulesWhenTheAppLookupFails() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingRules.withMatchingApps(this.context, list(PICKED_APP));
        SplitTunnelingRuleSettings.saveKeywordText("game");

        assertEquals(list(PICKED_APP), SplitTunnelingRules.withMatchingApps(failingPackageManager(), list(PICKED_APP)));
    }

    @Test
    public void routesOnlyTheSelectedAppsWhenNoRuleMatchedBeforeTheAppLookupFails() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");

        assertEquals(list(PICKED_APP), SplitTunnelingRules.withMatchingApps(failingPackageManager(), list(PICKED_APP)));
    }

    @Test
    public void fingerprintIsStableWithNoAppChanges() {
        final String first = SplitTunnelingRules.appFingerprint(this.context.getPackageManager());

        assertEquals(first, SplitTunnelingRules.appFingerprint(this.context.getPackageManager()));
    }

    @Test
    public void repeatOpenWithNoAppChangesReusesTheSnapshot() {
        final List<SplitTunnelingApp> first = SplitTunnelingRules.installedApps(this.context);

        assertSame(first, SplitTunnelingRules.installedApps(this.context));
    }

    @Test
    public void ignoresMatchesSavedByAnotherDetectionVersion() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingRules.withMatchingApps(this.context, Collections.emptyList());
        assertTrue(SplitTunnelingRuleSettings.hasCurrentMatches());
        final String saved = PatchSettings.getString("split_tunneling_rule_matches", "");

        PatchSettings.setString("split_tunneling_rule_matches", saved.substring(saved.indexOf('\n') + 1));

        assertFalse(SplitTunnelingRuleSettings.hasCurrentMatches());
    }

    @Test
    @Config(shadows = FailingDetailsPackageManager.class)
    public void failedSignerLookupIsRetriedOnTheNextLookup() {
        installBrowser("com.example.unsigned", "Unsigned");
        FailingDetailsPackageManager.failingSigner = "com.example.unsigned";
        final SplitTunnelingApp partial = byPackage(SplitTunnelingRules.installedApps(this.context))
            .get("com.example.unsigned");
        FailingDetailsPackageManager.failingSigner = null;

        assertNotSame(partial, byPackage(SplitTunnelingRules.installedApps(this.context)).get("com.example.unsigned"));
    }

    @Test
    @Config(shadows = FailingDetailsPackageManager.class)
    public void failedSignerLookupKeepsTheOtherSignals() {
        install("com.example.unsigned", "Unsigned", ApplicationInfo.CATEGORY_UNDEFINED, true, true,
                ApplicationInfo.FLAG_SYSTEM);
        FailingDetailsPackageManager.failingSigner = "com.example.unsigned";

        final SplitTunnelingApp app = byPackage(SplitTunnelingRules.installedApps(this.context))
            .get("com.example.unsigned");

        assertFalse(app.fullyRead);
        assertTrue(app.detected.contains(SplitTunnelingCategory.SYSTEM));
        assertTrue(app.words.contains("example"));
    }

    @Test
    @Config(shadows = FailingDetailsPackageManager.class)
    public void failedHostSignerLookupKeepsTheOtherSignalsAndIsRetried() {
        install("com.example.hostless", "Hostless", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        FailingDetailsPackageManager.failingSigner = this.context.getPackageName();
        final SplitTunnelingApp partial = byPackage(SplitTunnelingRules.installedApps(this.context))
            .get("com.example.hostless");
        FailingDetailsPackageManager.failingSigner = null;

        assertFalse(partial.fullyRead);
        assertTrue(partial.words.contains("example"));
        assertTrue(byPackage(SplitTunnelingRules.installedApps(this.context)).get("com.example.hostless").fullyRead);
    }

    @Test
    @Config(shadows = FailingDetailsPackageManager.class)
    public void unreadAppIsNotMatchedAsUncategorized() {
        install("com.example.plain", "Plain", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        SplitTunnelingRuleSettings.saveCategories(EnumSet.of(SplitTunnelingCategory.UNCATEGORIZED));
        FailingDetailsPackageManager.failingPackage = "com.example.plain";
        assertFalse(SplitTunnelingRules.withMatchingApps(this.context, Collections.emptyList())
            .contains("com.example.plain"));
        FailingDetailsPackageManager.failingPackage = null;

        assertTrue(SplitTunnelingRules.withMatchingApps(this.context, Collections.emptyList())
            .contains("com.example.plain"));
    }

    @Test
    @Config(shadows = FailingDetailsPackageManager.class)
    public void incompleteFirstScanLeavesTheMatchesUnknown() {
        install("com.example.flaky", "Flaky", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        SplitTunnelingRuleSettings.saveKeywordText("example");
        FailingDetailsPackageManager.failingPackage = "com.example.flaky";

        assertEquals(list(BANK_APP, GAME_APP, PICKED_APP),
                SplitTunnelingRules.withMatchingApps(this.context, Collections.emptyList()));
        assertFalse(SplitTunnelingRuleSettings.hasCurrentMatches());
        assertEquals(SplitTunnelingRuleSettings.UNKNOWN_MATCH_COUNT, SplitTunnelingRuleSettings.matchCount());
        FailingDetailsPackageManager.failingPackage = null;

        assertTrue(SplitTunnelingRules.withMatchingApps(this.context, Collections.emptyList())
            .contains("com.example.flaky"));
        assertEquals(4, SplitTunnelingRuleSettings.matchCount());
    }

    @Test
    @Config(shadows = FailingDetailsPackageManager.class)
    public void incompleteRefreshKeepsTheUnreadableMatchAndAddsNewApps() throws InterruptedException {
        install("com.example.flaky", "Flaky", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        SplitTunnelingRuleSettings.saveKeywordText("flaky, later");
        SplitTunnelingRules.withMatchingApps(this.context, Collections.emptyList());
        final PackageInfo updated = this.packages.getInternalMutablePackageInfo("com.example.flaky");
        updated.versionCode = 2;
        updated.applicationInfo.nonLocalizedLabel = "Renamed";
        install("com.later.bank", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        FailingDetailsPackageManager.failingPackage = "com.example.flaky";

        SplitTunnelingRules.withMatchingApps(this.context, Collections.emptyList());
        awaitRefreshEnd();

        assertEquals(list("com.later.bank", "com.example.flaky"), SplitTunnelingRuleSettings.matchedApps());
    }

    @Test
    public void readsTheAppCacheFromItsBackup() {
        final File cache = new File(this.context.getFilesDir(), "split_tunneling_keywords_cache.txt");
        SplitTunnelingRules.installedApps(this.context);
        final File backup = new File(cache.getPath() + ".bak");
        assertTrue(cache.renameTo(backup));

        assertFalse(SplitTunnelingRules.readAppCache(this.context).isEmpty());
        assertTrue(cache.isFile());
    }

    @Test
    @Config(shadows = FailingDetailsPackageManager.class)
    public void failedDetectionIsRetriedOnTheNextLookup() {
        installBrowser("com.example.flaky", "Flaky");
        FailingDetailsPackageManager.failingPackage = "com.example.flaky";
        final SplitTunnelingApp partial = byPackage(SplitTunnelingRules.installedApps(this.context))
            .get("com.example.flaky");
        FailingDetailsPackageManager.failingPackage = null;

        final SplitTunnelingApp complete = byPackage(SplitTunnelingRules.installedApps(this.context))
            .get("com.example.flaky");

        assertFalse(partial.words.contains("example"));
        assertTrue(complete.words.contains("example"));
    }

    @Test
    public void installingAnAppChangesTheFingerprintAndRefreshes() {
        final String before = SplitTunnelingRules.appFingerprint(this.context.getPackageManager());
        SplitTunnelingRules.installedApps(this.context);
        install("com.example.newapp", "New App", ApplicationInfo.CATEGORY_UNDEFINED, true, true);

        assertFalse(before.equals(SplitTunnelingRules.appFingerprint(this.context.getPackageManager())));
        final List<String> labels = new ArrayList<>();
        for (SplitTunnelingApp app : SplitTunnelingRules.installedApps(this.context)) {
            labels.add(app.label);
        }
        assertTrue(labels.contains("New App"));
    }

    @Test
    public void removingAnAppChangesTheFingerprint() {
        install("com.example.removed", "Removed", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        final String before = SplitTunnelingRules.appFingerprint(this.context.getPackageManager());
        this.packages.removePackage("com.example.removed");

        assertFalse(before.equals(SplitTunnelingRules.appFingerprint(this.context.getPackageManager())));
    }

    @Test
    public void updatingAnAppChangesTheFingerprint() {
        final String before = SplitTunnelingRules.appFingerprint(this.context.getPackageManager());
        final PackageInfo updated = new PackageInfo();
        updated.packageName = BANK_APP;
        updated.versionCode = 2;
        updated.lastUpdateTime = 123456789L;
        updated.applicationInfo = new ApplicationInfo();
        updated.applicationInfo.packageName = BANK_APP;
        this.packages.installPackage(updated);

        assertFalse(before.equals(SplitTunnelingRules.appFingerprint(this.context.getPackageManager())));
    }

    @Test
    public void cachedSnapshotKeepsCategoriesAndWords() {
        installBrowser("com.example.cachedbrowser", "Cached Browser");
        SplitTunnelingRules.installedApps(this.context);

        for (SplitTunnelingApp app : SplitTunnelingRules.installedApps(this.context)) {
            if ("com.example.cachedbrowser".equals(app.packageName)) {
                assertTrue(app.detected.contains(SplitTunnelingCategory.BROWSER));
                assertTrue(app.words.contains("cachedbrowser") || app.words.contains("cached"));
                return;
            }
        }
        throw new AssertionError("Cached browser app missing from snapshot");
    }

    @Test
    public void updatingOneAppRebuildsOnlyThatCacheEntry() {
        final Map<String, SplitTunnelingApp> before = byPackage(SplitTunnelingRules.installedApps(this.context));
        final PackageInfo updated = new PackageInfo();
        updated.packageName = BANK_APP;
        updated.versionCode = 2;
        updated.lastUpdateTime = 123456789L;
        updated.applicationInfo = new ApplicationInfo();
        updated.applicationInfo.packageName = BANK_APP;
        updated.applicationInfo.nonLocalizedLabel = BANK_APP;
        updated.requestedPermissions = new String[] { Manifest.permission.INTERNET };
        updated.requestedPermissionsFlags = new int[] { PackageInfo.REQUESTED_PERMISSION_GRANTED };
        this.packages.installPackage(updated);

        final Map<String, SplitTunnelingApp> after = byPackage(SplitTunnelingRules.installedApps(this.context));
        assertNotSame(before.get(BANK_APP), after.get(BANK_APP));
        assertSame(before.get(PICKED_APP), after.get(PICKED_APP));
        assertSame(before.get(GAME_APP), after.get(GAME_APP));
    }

    @Test
    public void removingAnAppDropsItsCacheEntry() {
        install("com.example.dropped", "Dropped", ApplicationInfo.CATEGORY_UNDEFINED, true, true);
        final Map<String, SplitTunnelingApp> before = byPackage(SplitTunnelingRules.installedApps(this.context));
        this.packages.removePackage("com.example.dropped");

        final Map<String, SplitTunnelingApp> after = byPackage(SplitTunnelingRules.installedApps(this.context));
        assertFalse(after.containsKey("com.example.dropped"));
        assertSame(before.get(PICKED_APP), after.get(PICKED_APP));
    }

    private static Map<String, SplitTunnelingApp> byPackage(List<SplitTunnelingApp> apps) {
        final Map<String, SplitTunnelingApp> byPackage = new HashMap<>();
        for (SplitTunnelingApp app : apps) {
            byPackage.put(app.packageName, app);
        }
        return byPackage;
    }

    private Context failingPackageManager() {
        return new ContextWrapper(this.context) {

            @Override
            public PackageManager getPackageManager() {
                throw new IllegalStateException("The package manager is down");
            }

        };
    }

}
