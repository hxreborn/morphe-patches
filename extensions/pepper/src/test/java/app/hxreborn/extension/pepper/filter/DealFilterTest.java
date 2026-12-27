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
package app.hxreborn.extension.pepper.filter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.pepper.PatchSettings;

@RunWith(RobolectricTestRunner.class)
public final class DealFilterTest {

    private static final long DEAL = 1;

    private static final long DISCUSSION = 3;

    private static final long HIDDEN_ID = 2108409;

    private static final long SHOWN_ID = 2108432;

    private static final String HIDDEN_PREFERENCES = "hx_pepper_filter_hidden";

    private static final String UNRELATED_KEY = "material_switches";

    private final Application application = RuntimeEnvironment.getApplication();

    private final SharedPreferences preferences = PatchSettings.preferences(this.application);

    @After
    public void clearPreferences() {
        this.preferences.edit().clear().commit();
        hiddenStore().edit().clear().commit();
    }

    @Test
    public void noRulesKeepEveryThread() {
        DealFilter.initialize(this.application);

        assertFalse(DealFilter.isActive());
        assertFalse(hides("Echo Show", "Amazon", DEAL));
    }

    @Test
    @Config(sdk = 28)
    public void resetToDefaultsDropsRulesBeforeAndroid11() {
        this.preferences.edit().putString(FilterRules.KEYWORDS, "echo").commit();
        DealFilter.initialize(this.application);

        PatchSettings.resetToDefaults(this.application);

        assertFalse(DealFilter.isActive());
        assertFalse(hides("Echo Show", "Amazon", DEAL));
    }

    @Test
    public void keywordHidesTitleInAnyCase() {
        this.preferences.edit().putString(FilterRules.KEYWORDS, "echo\n  \nRing").commit();
        DealFilter.initialize(this.application);

        assertTrue(DealFilter.isActive());
        assertTrue(hides("Amazon ECHO Show 8", "Amazon", DEAL));
        assertTrue(hides("Ring doorbell", null, DISCUSSION));
        assertFalse(hides("Kindle", "Amazon", DEAL));
    }

    @Test
    public void storeRuleSkipsDiscussions() {
        this.preferences.edit().putString(FilterRules.STORES, "amazon").commit();
        DealFilter.initialize(this.application);

        assertTrue(hides("Kindle", "Amazon", DEAL));
        assertFalse(hides("Kindle", "Amazon", DISCUSSION));
    }

    @Test
    public void numberRulesKeepThreadsWithoutAValue() {
        this.preferences.edit()
            .putString(FilterRules.MAX_PRICE, "50.0")
            .putInt(FilterRules.MIN_TEMPERATURE, 100)
            .commit();
        DealFilter.initialize(this.application);

        assertTrue(DealFilter.hides("Kindle", null, null, null, 60.0, 500, false, false, DEAL));
        assertTrue(DealFilter.hides("Kindle", null, null, null, 40.0, 50, false, false, DEAL));
        assertFalse(DealFilter.hides("Kindle", null, null, null, null, null, false, false, DEAL));
    }

    @Test
    public void switchesHideExpiredAndLocalDeals() {
        this.preferences.edit()
            .putBoolean(FilterRules.HIDE_EXPIRED, true)
            .putBoolean(FilterRules.ONLINE_ONLY, true)
            .commit();
        DealFilter.initialize(this.application);

        assertTrue(DealFilter.hides("Kindle", null, null, null, null, null, true, false, DEAL));
        assertTrue(DealFilter.hides("Kindle", null, null, null, null, null, false, true, DEAL));
        assertFalse(DealFilter.hides("Kindle", null, null, null, null, null, null, null, DEAL));
    }

    @Test
    public void savedRulesReloadWithoutRestart() {
        DealFilter.initialize(this.application);

        this.preferences.edit().putString(FilterRules.MEMBERS, "Pablera_s").commit();

        assertTrue(DealFilter.hides("Kindle", null, "pablera_s", null, null, null, false, false, DEAL));
    }

    @Test
    public void hiddenThreadIdsSurviveARestart() {
        this.preferences.edit().putString(FilterRules.STORES, "Amazon").commit();
        DealFilter.initialize(this.application);

        DealFilter.classifyThread(HIDDEN_ID, "Kindle", "Amazon", null, null, null, null, false, false, DEAL);
        DealFilter.classifyThread(SHOWN_ID, "Kindle", "Lidl", null, null, null, null, false, false, DEAL);
        DealFilter.saveHiddenThreads();
        HiddenThreads restored = new HiddenThreads(hiddenStore());

        assertTrue(restored.contains(HIDDEN_ID));
        assertFalse(restored.contains(SHOWN_ID));
    }

    @Test
    public void threadThatNoLongerMatchesIsShownAgain() {
        this.preferences.edit().putString(FilterRules.STORES, "Amazon").commit();
        DealFilter.initialize(this.application);
        HiddenThreads hidden = new HiddenThreads(hiddenStore());

        hidden.set(HIDDEN_ID, true);
        hidden.set(HIDDEN_ID, false);

        assertFalse(hidden.contains(HIDDEN_ID));
    }

    @Test
    public void changingARuleForgetsHiddenThreads() {
        this.preferences.edit().putString(FilterRules.STORES, "Amazon").commit();
        DealFilter.initialize(this.application);
        DealFilter.classifyThread(HIDDEN_ID, "Kindle", "Amazon", null, null, null, null, false, false, DEAL);
        DealFilter.saveHiddenThreads();

        this.preferences.edit().putString(FilterRules.STORES, "Lidl").commit();

        assertFalse(new HiddenThreads(hiddenStore()).contains(HIDDEN_ID));
    }

    @Test
    public void unrelatedSettingKeepsHiddenThreads() {
        this.preferences.edit().putString(FilterRules.STORES, "Amazon").commit();
        DealFilter.initialize(this.application);
        DealFilter.classifyThread(HIDDEN_ID, "Kindle", "Amazon", null, null, null, null, false, false, DEAL);
        DealFilter.saveHiddenThreads();

        this.preferences.edit().putBoolean(UNRELATED_KEY, true).commit();

        assertTrue(new HiddenThreads(hiddenStore()).contains(HIDDEN_ID));
    }

    private SharedPreferences hiddenStore() {
        return this.application.getSharedPreferences(HIDDEN_PREFERENCES, Context.MODE_PRIVATE);
    }

    private static boolean hides(String title, String store, long threadType) {
        return DealFilter.hides(title, store, null, null, null, null, false, false, threadType);
    }

}
