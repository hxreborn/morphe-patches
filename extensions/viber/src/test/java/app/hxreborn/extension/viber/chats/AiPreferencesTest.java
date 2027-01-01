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
package app.hxreborn.extension.viber.chats;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.viber.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AiPreferencesTest.EnabledSettings.class,
        instrumentedPackages = "app.hxreborn.extension.viber")
@SuppressWarnings("deprecation")
public class AiPreferencesTest {

    @After
    public void resetSetting() {
        EnabledSettings.enabled = true;
    }

    @Test
    public void redirectsPreferenceKeyWhenEnabled() {
        Assert.assertEquals(PatchSettings.DISABLED_KEY_PREFIX + "some_key", AiPreferences.preferenceKey("some_key"));
    }

    @Test
    public void hidesFeatureWhenEnabled() {
        Assert.assertFalse(AiPreferences.showImageRemix(true));
        Assert.assertFalse(AiPreferences.showFeature(true));
    }

    @Test
    public void disablesSyncedFeaturesOnlyWhenEnabled() {
        Assert.assertTrue(AiPreferences.isDisabledFeature("isAiReplyEnabled"));
        Assert.assertTrue(AiPreferences.isDisabledFeature("isChatSummaryEnabled"));
        Assert.assertTrue(AiPreferences.isDisabledFeature("isAiInChatEnabled"));
        Assert.assertFalse(AiPreferences.isDisabledFeature("isPolishMessagesEnabled"));
        EnabledSettings.enabled = false;
        Assert.assertFalse(AiPreferences.isDisabledFeature("isAiReplyEnabled"));
    }

    @Test
    public void marksBannerDismissedWhenEnabled() {
        Assert.assertTrue(AiPreferences.markDismissed(false));
    }

    @Test
    public void preservesHostValuesWhenDisabled() {
        EnabledSettings.enabled = false;
        Assert.assertEquals("some_key", AiPreferences.preferenceKey("some_key"));
        Assert.assertTrue(AiPreferences.showImageRemix(true));
        Assert.assertFalse(AiPreferences.showImageRemix(false));
        Assert.assertTrue(AiPreferences.showFeature(true));
        Assert.assertFalse(AiPreferences.showFeature(false));
        Assert.assertFalse(AiPreferences.markDismissed(false));
        Assert.assertTrue(AiPreferences.markDismissed(true));
    }

    @Implements(value = PatchSettings.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static class EnabledSettings {

        static boolean enabled = true;

        static boolean compactReplies = false;

        @Implementation
        public static boolean disableAiFeatures() {
            return enabled;
        }

        @Implementation
        public static boolean compactChatGptReplies() {
            return compactReplies;
        }

    }

}
