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

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.widget.LinearLayout;

import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowActivity;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.accounts.AccountsRow;
import app.hxreborn.extension.deepseek.attachments.AttachmentRows;
import app.hxreborn.extension.deepseek.avatar.AvatarRow;
import app.hxreborn.extension.deepseek.background.BackgroundRepliesRow;
import app.hxreborn.extension.deepseek.backup.ChatBackupRow;
import app.hxreborn.extension.deepseek.behavior.BehaviorRows;
import app.hxreborn.extension.deepseek.bubble.BubbleColorRow;
import app.hxreborn.extension.deepseek.cache.CacheRow;
import app.hxreborn.extension.deepseek.greeting.GreetingRow;
import app.hxreborn.extension.deepseek.instructions.InstructionsRow;
import app.hxreborn.extension.deepseek.keywordrain.KeywordRainRow;
import app.hxreborn.extension.deepseek.launchericon.LauncherIconRow;
import app.hxreborn.extension.deepseek.localapi.settings.LocalApiRow;
import app.hxreborn.extension.deepseek.statistics.StatisticsRow;
import app.hxreborn.extension.deepseek.textwave.WaveRows;
import app.hxreborn.extension.deepseek.theme.AccentRow;
import app.hxreborn.extension.deepseek.voice.VoiceRows;
import app.hxreborn.extension.deepseek.wallpaper.WallpaperRows;
import app.hxreborn.extension.deepseek.whale.WhaleRows;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = { LoginEntryTest.HostAccent.class,
        PatchCombinationsTest.SelectedPatches.class, PatchCombinationsTest.PatchedMenu.class })
public final class PatchCombinationsTest {

    private static final Set<String> WITHOUT_OWN_ROW = Set.of(AppliedPatches.CHAT_BEHAVIOR_OPTIONS,
            AppliedPatches.GMS_CORE_SUPPORT, AppliedPatches.VOICE_RECORDING_TIMING);

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
    }

    @After
    public void resetState() {
        PatchSettings.resetToDefaults();
        SelectedPatches.applied = Collections.emptySet();
    }

    private static List<String> menuTexts(Set<String> applied) {
        SelectedPatches.applied = applied;
        try (ActivityController<PatchesSettingsActivity> controller = Robolectric
            .buildActivity(PatchesSettingsActivity.class)) {
            return ViewTexts.texts(controller.setup().get());
        }
    }

    @Test
    public void openWithTheStandardGreetingAndWithoutTheCustomGreeting() {
        List<String> texts = menuTexts(Set.of(AppliedPatches.STANDARD_HOME_GREETING));

        Assert.assertTrue(texts.contains(AppliedPatches.STANDARD_HOME_GREETING));
    }

    @Test
    public void openWithEachPatchAlone() {
        for (String patch : AppliedPatches.keys()) {
            List<String> texts = menuTexts(Set.of(patch));

            Assert.assertTrue(patch, WITHOUT_OWN_ROW.contains(patch) || texts.contains(patch));
        }
    }

    @Test
    public void openWithEachPatchLeftOut() {
        for (String patch : AppliedPatches.keys()) {
            Set<String> others = new HashSet<>(AppliedPatches.keys());
            others.remove(patch);

            Assert.assertFalse(patch, menuTexts(others).contains(patch));
        }
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class SelectedPatches {

        static Set<String> applied = Collections.emptySet();

        @Implementation
        protected static String metadata(String key, boolean description) {
            return applied.contains(key) ? key : null;
        }

    }

    @Implements(value = PatchesSettingsActivity.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class PatchedMenu extends ShadowActivity {

        @Implementation
        protected static void addAccountsRow(LinearLayout card, PatchesMenuScreen menu) {
            AccountsRow.add(card, menu);
        }

        @Implementation
        protected static void addAttachmentRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            AttachmentRows.add(card, menu, refresh);
        }

        @Implementation
        protected static void addBackgroundRepliesRow(LinearLayout card, PatchesMenuScreen menu) {
            BackgroundRepliesRow.add(card, menu);
        }

        @Implementation
        protected static void addCacheRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            CacheRow.add(card, menu, refresh);
        }

        @Implementation
        protected static void addChatBackupRow(LinearLayout card, PatchesMenuScreen menu) {
            ChatBackupRow.add(card, menu);
        }

        @Implementation
        protected static void addChatBehaviorRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            BehaviorRows.add(card, menu, refresh);
        }

        @Implementation
        protected static void addChatStatisticsRow(LinearLayout card, PatchesMenuScreen menu) {
            StatisticsRow.add(card, menu);
        }

        @Implementation
        protected static void addChatWallpaperRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            WallpaperRows.add(card, menu, refresh);
        }

        @Implementation
        protected static void addCustomAccentRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            AccentRow.add(card, menu, refresh);
        }

        @Implementation
        protected static void addCustomAssistantAvatarRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            AvatarRow.add(card, menu, refresh);
        }

        @Implementation
        protected static void addCustomGreetingRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            GreetingRow.add(card, menu, refresh);
        }

        @Implementation
        protected static void addCustomInstructionsRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            InstructionsRow.add(card, menu, refresh);
        }

        @Implementation
        protected static void addKeywordRainRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            KeywordRainRow.add(card, menu, refresh);
        }

        @Implementation
        protected static void addLauncherIconRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            LauncherIconRow.add(card, menu, refresh);
        }

        @Implementation
        protected static void addLocalApiRow(LinearLayout card, PatchesMenuScreen menu) {
            LocalApiRow.add(card, menu);
        }

        @Implementation
        protected static void addUserBubbleColorRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            BubbleColorRow.add(card, menu, refresh);
        }

        @Implementation
        protected static void addVoiceRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            VoiceRows.add(card, menu, refresh);
        }

        @Implementation
        protected static void addWaveSpeedRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            WaveRows.add(card, menu, refresh);
        }

        @Implementation
        protected static void addWhaleRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
            WhaleRows.add(card, menu, refresh);
        }

    }

}
