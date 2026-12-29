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
package app.hxreborn.extension.deepseek.settings;

import java.util.List;

import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class PrivacySummaryTest {

    private static final String FULL_SUMMARY = "Root checks, tracking, training";

    private static final String DEFAULT_SUMMARY = "Tracking, training";

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    @Config(shadows = { LoginEntryTest.HostAccent.class, WithoutRootChecks.class })
    public void leaveOutRootChecksWhenThePatchIsNotApplied() {
        List<String> texts = menuTexts();

        Assert.assertTrue(texts.contains("Privacy"));
        Assert.assertTrue(texts.contains(DEFAULT_SUMMARY));
        Assert.assertFalse(texts.contains(FULL_SUMMARY));
    }

    @Test
    @Config(shadows = { LoginEntryTest.HostAccent.class, WithRootChecks.class })
    public void nameRootChecksWhenThePatchIsApplied() {
        List<String> texts = menuTexts();

        Assert.assertTrue(texts.contains("Privacy"));
        Assert.assertTrue(texts.contains(FULL_SUMMARY));
        Assert.assertFalse(texts.contains(DEFAULT_SUMMARY));
    }

    @SuppressWarnings("resource")
    private static List<String> menuTexts() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        return ViewTexts.texts(Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get());
    }

    private static boolean isInMenu(String key) {
        for (SwitchSetting setting : SwitchSetting.values()) {
            if (setting.patchKey.equals(key)) {
                return true;
            }
        }
        return AppliedPatches.CUSTOM_GREETING.equals(key);
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class WithoutRootChecks {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (isInMenu(key) && !AppliedPatches.DISABLE_ROOT_CHECKS.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class WithRootChecks {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return isInMenu(key) ? key : null;
        }

    }

}
