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
package app.hxreborn.extension.aliexpress.navigation;

import android.app.Activity;
import android.content.Context;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE,
        shadows = { BackNavigationTest.AppliedPatch.class, BackNavigationTest.RaisedPages.class })
public class BackNavigationTest {

    private static final String PRODUCT_PAGE = "host.ProductActivity";

    private static final String OTHER_PAGE = "host.WebActivity";

    private Activity activity;

    @Before
    public void openPageAboveAnother() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        this.activity = Robolectric.buildActivity(Activity.class).get();
        Shadows.shadowOf(this.activity).setIsTaskRoot(false);
    }

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void onlyLivePageAboveStoppedPagesIsNotTheLastPage() {
        Assert.assertEquals(2, BackNavigation.reachablePages(1, this.activity));
    }

    @Test
    public void onlyPageOfTheTaskStaysTheLastPage() {
        Shadows.shadowOf(this.activity).setIsTaskRoot(true);

        Assert.assertEquals(1, BackNavigation.reachablePages(1, this.activity));
    }

    @Test
    public void lowHostLimitsAreRaised() {
        Assert.assertEquals(BackNavigation.MIN_PAGES_PER_TYPE, BackNavigation.pagesPerType(2));
        Assert.assertEquals(BackNavigation.MIN_PAGES_IN_TOTAL, BackNavigation.pagesInTotal(4));
    }

    @Test
    public void higherHostLimitsAreKept() {
        Assert.assertEquals(20, BackNavigation.pagesPerType(20));
        Assert.assertEquals(20, BackNavigation.pagesInTotal(20));
    }

    @Test
    public void lowServerLimitIsRaisedForRaisedPagesOnly() {
        Assert.assertEquals(BackNavigation.MIN_PAGES_PER_TYPE, BackNavigation.serverPagesPerType(1, PRODUCT_PAGE));
        Assert.assertEquals(20, BackNavigation.serverPagesPerType(20, PRODUCT_PAGE));
        Assert.assertEquals(1, BackNavigation.serverPagesPerType(1, OTHER_PAGE));
    }

    @Test
    public void switchedOffKeepsHostBehavior() {
        PatchSettings.setEnabled(AppliedPatches.FIX_BACK_NAVIGATION, false);

        Assert.assertEquals(1, BackNavigation.reachablePages(1, this.activity));
        Assert.assertEquals(2, BackNavigation.pagesPerType(2));
        Assert.assertEquals(4, BackNavigation.pagesInTotal(4));
        Assert.assertEquals(1, BackNavigation.serverPagesPerType(1, PRODUCT_PAGE));
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class AppliedPatch {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "fixBackNavigation".equals(key) ? key : null;
        }

    }

    @Implements(value = BackNavigation.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class RaisedPages {

        @Implementation
        protected static boolean hasRaisedLimit(String activityName) {
            return PRODUCT_PAGE.equals(activityName);
        }

    }

}
