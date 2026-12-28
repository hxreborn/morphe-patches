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
package app.hxreborn.extension.protonpass.autofill;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowPackageManager;

import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class InstalledAppsTest {

    private static final String BANK = "com.example.bank";

    private static final String BROWSER = "com.example.browser";

    private static final String SHOP = "com.example.shop";

    private Context context;

    private ShadowPackageManager packages;

    @Before
    public void installApps() throws Exception {
        this.context = PatchedBuild.useApplicationContext();
        this.packages = Shadows.shadowOf(this.context.getPackageManager());
        final IntentFilter websites = new IntentFilter(Intent.ACTION_VIEW);
        websites.addCategory(Intent.CATEGORY_BROWSABLE);
        websites.addDataScheme("https");
        install(SHOP, "shop");
        install(BROWSER, "Browser");
        this.packages.addIntentFilterForActivity(new ComponentName(BROWSER, BROWSER + ".Main"), websites);
        install(BANK, "Bank");
        install(this.context.getPackageName(), "Pass");
    }

    @Test
    public void listsAppsByNameWithoutBrowsersAndPass() {
        assertEquals(Arrays.asList("Bank", "shop"), labels(Collections.emptySet()));
    }

    @Test
    public void listsChosenAppsFirst() {
        assertEquals(Arrays.asList("shop", "Bank"), labels(Collections.singleton(SHOP)));
    }

    @Test
    public void keepsChosenAppsThatAreNoLongerInstalled() {
        assertEquals(Arrays.asList("com.example.removed", "Bank", "shop"),
                labels(Collections.singleton("com.example.removed")));
    }

    private void install(String packageName, String label) throws Exception {
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.applicationInfo.nonLocalizedLabel = label;
        this.packages.installPackage(info);
        final ComponentName activity = new ComponentName(packageName, packageName + ".Main");
        this.packages.addActivityIfNotPresent(activity);
        final IntentFilter launcher = new IntentFilter(Intent.ACTION_MAIN);
        launcher.addCategory(Intent.CATEGORY_LAUNCHER);
        this.packages.addIntentFilterForActivity(activity, launcher);
    }

    private List<String> labels(Set<String> chosen) {
        final List<String> labels = new ArrayList<>();
        for (InstalledApp app : new InstalledApps(this.context).selectable(chosen)) {
            labels.add(app.label);
        }
        return labels;
    }

}
