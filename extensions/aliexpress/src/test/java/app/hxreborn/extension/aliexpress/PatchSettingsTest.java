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
package app.hxreborn.extension.aliexpress;

import java.util.List;

import android.content.Context;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.settings.FakeHostStyle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, shadows = FakeHostStyle.class)
@SuppressWarnings({ "deprecation", "resource" })
public class PatchSettingsTest {

    @Before
    public void initializePreferences() {
        Context application = RuntimeEnvironment.getApplication();
        application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
        PatchSettings.initialize(application);
    }

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    private static final List<String> REWARD_KEYS = List.of(AppliedPatches.COLLECT_DAILY_COINS,
            AppliedPatches.USE_DAILY_SPIN, AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN);

    private static final List<String> OFF_BY_DEFAULT_KEYS = List.of(AppliedPatches.COLLECT_DAILY_COINS,
            AppliedPatches.USE_DAILY_SPIN, AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN, AppliedPatches.HIDE_SUPER_DEALS);

    @Test
    public void enableAppliedFeaturesExceptOptInOnesByDefault() {
        for (String key : AppliedPatches.SWITCH_KEYS) {
            Assert.assertEquals(key, !OFF_BY_DEFAULT_KEYS.contains(key), PatchSettings.isFeatureEnabled(true, key));
            Assert.assertFalse(PatchSettings.isFeatureEnabled(false, key));
        }
    }

    @Test
    public void runRewardFeaturesOnlyWhileTurnedOn() {
        for (String key : REWARD_KEYS) {
            PatchSettings.setEnabled(key, true);
            Assert.assertTrue(PatchSettings.isFeatureEnabled(true, key));

            PatchSettings.setEnabled(key, false);
            Assert.assertFalse(PatchSettings.isFeatureEnabled(true, key));
        }
    }

    @Test
    public void resetTurnsRewardFeaturesOff() {
        for (String key : REWARD_KEYS) {
            PatchSettings.setEnabled(key, true);
        }

        PatchSettings.resetToDefaults();

        for (String key : REWARD_KEYS) {
            Assert.assertFalse(PatchSettings.isEnabled(key));
        }
        Assert.assertTrue(PatchSettings.isEnabled(AppliedPatches.REMOVE_SPONSORED_ITEMS));
    }

    @Test
    public void applyChangesWithoutRestart() {
        PatchSettings.setEnabled(AppliedPatches.REMOVE_PROMOTIONAL_POPUPS, false);

        Assert.assertFalse(PatchSettings.isFeatureEnabled(true, AppliedPatches.REMOVE_PROMOTIONAL_POPUPS));
        Assert.assertTrue(PatchSettings.isFeatureEnabled(true, AppliedPatches.SKIP_SPLASH_PROMOTIONS));
    }

}
