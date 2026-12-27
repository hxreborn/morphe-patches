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
package app.hxreborn.extension.deepseek;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class PatchSettingsTest {

    private static final String UNKNOWN_KEY = "unknown_key";

    private static final String LOCAL_API_KEY = "sk-hx-test";

    private static final String OWNED_SESSION = "account-1/session-1\n";

    private static final int FEATURE_GETTER_COUNT = 15;

    private static final List<String> NOT_FEATURES = Arrays.asList("paused", "resetToDefaults");

    @After
    public void resetPreferences() throws ReflectiveOperationException {
        Field paused = PatchSettings.class.getDeclaredField("paused");
        paused.setAccessible(true);
        paused.setBoolean(null, false);
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @Test
    public void enableEverySettingByDefault() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.isEnabled(UNKNOWN_KEY));
    }

    @Test
    public void keepSavedSwitchAfterInitializingAgain() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.DISABLE_ROOT_CHECKS, false);

        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.isEnabled(PatchSettings.DISABLE_ROOT_CHECKS));
    }

    @Test
    public void reportSavedSwitchAsSaved() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.setEnabled(PatchSettings.DISABLE_ROOT_CHECKS, false));
    }

    @Test
    public void reportSwitchAsNotSavedWhenCommitFails() throws ReflectiveOperationException {
        Field preferences = PatchSettings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        preferences.set(null, failingPreferences());

        Assert.assertFalse(PatchSettings.setEnabled(PatchSettings.DISABLE_ROOT_CHECKS, false));
    }

    private static SharedPreferences failingPreferences() {
        InvocationHandler editor = (proxy, method, args) -> {
            if (method.getName().equals("commit")) {
                return false;
            }
            return method.getReturnType().isInstance(proxy) ? proxy : null;
        };
        SharedPreferences.Editor failingEditor = (SharedPreferences.Editor) Proxy.newProxyInstance(
                PatchSettingsTest.class.getClassLoader(), new Class<?>[] { SharedPreferences.Editor.class }, editor);
        return (SharedPreferences) Proxy.newProxyInstance(PatchSettingsTest.class.getClassLoader(),
                new Class<?>[] { SharedPreferences.class }, (proxy, method, args) -> {
                    if (method.getName().equals("edit")) {
                        return failingEditor;
                    }
                    return method.getReturnType() == boolean.class ? args[1] : null;
                });
    }

    @Test
    public void restoreDefaultsAfterReset() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.DISABLE_ROOT_CHECKS, false);

        Assert.assertTrue(PatchSettings.resetToDefaults());

        Assert.assertTrue(PatchSettings.isEnabled(PatchSettings.DISABLE_ROOT_CHECKS));
    }

    @Test
    public void keepTheLocalApiKeyAfterReset() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setText(PatchSettings.LOCAL_API_KEY, LOCAL_API_KEY);

        Assert.assertTrue(PatchSettings.resetToDefaults());

        Assert.assertEquals(LOCAL_API_KEY, PatchSettings.text(PatchSettings.LOCAL_API_KEY));
    }

    @Test
    public void keepStoredLocalApiChatsAfterReset() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setText(PatchSettings.LOCAL_API_OWNED_SESSIONS, OWNED_SESSION);

        Assert.assertTrue(PatchSettings.resetToDefaults());

        Assert.assertEquals(OWNED_SESSION, PatchSettings.text(PatchSettings.LOCAL_API_OWNED_SESSIONS));
    }

    @Test
    public void keepLocalApiOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.LOCAL_API, true);

        Assert.assertFalse(PatchSettings.localApi());
    }

    @Test
    @Config(shadows = AppliedEveryPatch.class)
    public void keepLocalApiOffUntilTheSwitchIsTurnedOn() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.localApi());
    }

    @Test
    @Config(shadows = AppliedEveryPatch.class)
    public void runLocalApiWhenTheSwitchIsOn() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.LOCAL_API, true);

        Assert.assertTrue(PatchSettings.localApi());
    }

    @Test
    public void keepRootChecksOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.disableRootChecks());
    }

    @Test
    @Config(shadows = AppliedDisableRootChecks.class)
    public void disableRootChecksWhenThePatchIsAppliedByDefault() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.disableRootChecks());
    }

    @Test
    @Config(shadows = AppliedDisableRootChecks.class)
    public void showRootTracesWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.DISABLE_ROOT_CHECKS, false);

        Assert.assertFalse(PatchSettings.disableRootChecks());
    }

    @Test
    @Config(shadows = AppliedDisableRootChecks.class)
    public void disableRootChecksBeforeInitialization() {
        Assert.assertTrue(PatchSettings.disableRootChecks());
    }

    @Test
    public void returnTheFallbackForAMissingNumber() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals(-1, PatchSettings.integer(UNKNOWN_KEY, -1));
    }

    @Test
    public void keepASavedNumberAcrossInitializing() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        Assert.assertTrue(PatchSettings.setInteger(UNKNOWN_KEY, 0));

        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals(0, PatchSettings.integer(UNKNOWN_KEY, -1));
    }

    @Test
    public void forgetASavedNumberAfterReset() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setInteger(UNKNOWN_KEY, 250);
        PatchSettings.resetToDefaults();

        Assert.assertEquals(-1, PatchSettings.integer(UNKNOWN_KEY, -1));
    }

    @Test
    public void runTheUpdateCheckWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.disableUpdatePrompts());
    }

    @Test
    @Config(shadows = AppliedDisableUpdatePrompts.class)
    public void skipTheUpdateCheckWhenThePatchIsAppliedByDefault() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.disableUpdatePrompts());
    }

    @Test
    @Config(shadows = AppliedDisableUpdatePrompts.class)
    public void runTheUpdateCheckWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.DISABLE_UPDATE_PROMPTS, false);

        Assert.assertFalse(PatchSettings.disableUpdatePrompts());
    }

    @Test
    @Config(shadows = AppliedDisableUpdatePrompts.class)
    public void skipTheUpdateCheckAfterResettingDefaults() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.DISABLE_UPDATE_PROMPTS, false);

        Assert.assertTrue(PatchSettings.resetToDefaults());

        Assert.assertTrue(PatchSettings.disableUpdatePrompts());
    }

    @Test
    public void keepChatWallpaperOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.chatWallpaper());
    }

    @Test
    public void keepTrackingOnWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.disableTracking());
    }

    @Test
    @Config(shadows = AppliedDisableTracking.class)
    public void disableTrackingWhenThePatchIsAppliedByDefault() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.disableTracking());
    }

    @Test
    @Config(shadows = AppliedDisableTracking.class)
    public void allowTrackingWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.DISABLE_TRACKING, false);

        Assert.assertFalse(PatchSettings.disableTracking());
    }

    @Test
    @Config(shadows = AppliedDisableTracking.class)
    public void keepTrackingSwitchIndependentOfRootChecks() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.DISABLE_ROOT_CHECKS, false);

        Assert.assertTrue(PatchSettings.disableTracking());
    }

    @Test
    public void keepAmoledThemeOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.amoledTheme());
    }

    @Test
    @Config(shadows = AppliedAmoledTheme.class)
    public void applyAmoledThemeWhenThePatchIsAppliedByDefault() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.amoledTheme());
    }

    @Test
    @Config(shadows = AppliedAmoledTheme.class)
    public void keepStockThemeWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.AMOLED_THEME, false);

        Assert.assertFalse(PatchSettings.amoledTheme());
    }

    @Test
    public void keepAutoContinueOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.autoContinue());
    }

    @Test
    @Config(shadows = AppliedAutoContinue.class)
    public void applyAutoContinueWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.autoContinue());
    }

    @Test
    @Config(shadows = AppliedAutoContinue.class)
    public void keepAutoContinueOffWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.AUTO_CONTINUE, false);

        Assert.assertFalse(PatchSettings.autoContinue());
    }

    @Test
    public void keepLoginScreenButtonOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.loginScreenButton());
    }

    @Test
    @Config(shadows = AppliedLoginScreenButton.class)
    public void showLoginScreenButtonWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.loginScreenButton());
    }

    @Test
    @Config(shadows = AppliedLoginScreenButton.class)
    public void removeLoginScreenButtonWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.LOGIN_SCREEN_BUTTON, false);

        Assert.assertFalse(PatchSettings.loginScreenButton());
    }

    @Test
    public void keepReplyCopyAsMarkdownOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.copyReplyAsMarkdown());
    }

    @Test
    @Config(shadows = AppliedCopyReplyAsMarkdown.class)
    public void addReplyCopyAsMarkdownWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.copyReplyAsMarkdown());
    }

    @Test
    @Config(shadows = AppliedCopyReplyAsMarkdown.class)
    public void removeReplyCopyAsMarkdownWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.COPY_REPLY_AS_MARKDOWN, false);

        Assert.assertFalse(PatchSettings.copyReplyAsMarkdown());
    }

    @Test
    @Config(shadows = AppliedAmoledTheme.class)
    public void keepStockThemeWhilePaused() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.pause();

        Assert.assertFalse(PatchSettings.amoledTheme());
    }

    @Test
    @Config(shadows = AppliedDisableTracking.class)
    public void allowTrackingWhilePaused() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.pause();

        Assert.assertFalse(PatchSettings.disableTracking());
    }

    @Test
    @Config(shadows = AppliedDisableRootChecks.class)
    public void showRootTracesWhilePaused() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.pause();

        Assert.assertFalse(PatchSettings.disableRootChecks());
    }

    @Test
    public void keepSavedSwitchValueWhilePaused() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.pause();

        Assert.assertTrue(PatchSettings.isEnabled(PatchSettings.AMOLED_THEME));
    }

    @Test
    @Config(shadows = AppliedEveryPatch.class)
    public void switchEveryFeatureOffWhilePaused() throws ReflectiveOperationException {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setText(PatchSettings.ACCENT_COLOR, "violet");
        PatchSettings.setEnabled(PatchSettings.LOCAL_API, true);
        List<Method> getters = featureGetters();
        Assert.assertTrue(getters.size() >= FEATURE_GETTER_COUNT);
        for (Method getter : getters) {
            Assert.assertTrue(getter.getName(), isActive(getter.invoke(null)));
        }

        PatchSettings.pause();

        for (Method getter : getters) {
            Assert.assertFalse(getter.getName(), isActive(getter.invoke(null)));
        }
    }

    @Test
    public void keepPatchesRunningWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.paused());
    }

    private static List<Method> featureGetters() {
        List<Method> getters = new ArrayList<>();
        for (Method method : PatchSettings.class.getDeclaredMethods()) {
            boolean feature = Modifier.isPublic(method.getModifiers()) && Modifier.isStatic(method.getModifiers())
                    && method.getParameterTypes().length == 0 && !NOT_FEATURES.contains(method.getName());
            Class<?> type = method.getReturnType();
            if (feature && (type == boolean.class || type == String.class)) {
                getters.add(method);
            }
        }
        return getters;
    }

    private static boolean isActive(Object value) {
        return (value instanceof Boolean) ? (Boolean) value : !((String) value).isEmpty();
    }

    @Test
    public void keepMessageDetailsOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.messageDetails());
    }

    @Test
    @Config(shadows = AppliedMessageDetails.class)
    public void addMessageDetailsWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.messageDetails());
    }

    @Test
    @Config(shadows = AppliedMessageDetails.class)
    public void removeMessageDetailsWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.MESSAGE_DETAILS, false);

        Assert.assertFalse(PatchSettings.messageDetails());
    }

    @Test
    public void keepReplyReasoningCopyOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.copyReplyReasoning());
    }

    @Test
    @Config(shadows = AppliedCopyReplyReasoning.class)
    public void addReplyReasoningCopyWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.copyReplyReasoning());
    }

    @Test
    @Config(shadows = AppliedCopyReplyReasoning.class)
    public void removeReplyReasoningCopyWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.COPY_REPLY_REASONING, false);

        Assert.assertFalse(PatchSettings.copyReplyReasoning());
    }

    @Test
    public void keepSaveChatOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.saveChatAsMarkdown());
    }

    @Test
    @Config(shadows = AppliedSaveChatAsMarkdown.class)
    public void addSaveChatWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.saveChatAsMarkdown());
    }

    @Test
    @Config(shadows = AppliedSaveChatAsMarkdown.class)
    public void removeSaveChatWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.SAVE_CHAT_AS_MARKDOWN, false);

        Assert.assertFalse(PatchSettings.saveChatAsMarkdown());
    }

    @Test
    @Config(shadows = AppliedSaveChatAsMarkdown.class)
    public void keepSaveChatSwitchIndependentOfReplyCopy() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.COPY_REPLY_AS_MARKDOWN, false);

        Assert.assertTrue(PatchSettings.saveChatAsMarkdown());
    }

    @Test
    public void keepTextWaveOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.textWave());
    }

    @Test
    @Config(shadows = AppliedTextWave.class)
    public void waveTextWhenThePatchIsAppliedByDefault() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.textWave());
    }

    @Test
    @Config(shadows = AppliedTextWave.class)
    public void keepTextPlainWhenTheWaveSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.TEXT_WAVE, false);

        Assert.assertFalse(PatchSettings.textWave());
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedEveryPatch {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (List
                .of(AppliedPatches.BACKGROUND_REPLIES, AppliedPatches.LIFT_EDIT_AND_REGENERATE_LIMITS,
                        AppliedPatches.ANIMATED_REPLY_TEXT_WAVE, AppliedPatches.CHAT_WALLPAPER,
                        AppliedPatches.SAVE_CHAT_AS_MARKDOWN, AppliedPatches.COPY_REPLY_REASONING,
                        AppliedPatches.MESSAGE_DETAILS, AppliedPatches.SPIN_HOME_WHALE,
                        AppliedPatches.DISABLE_ROOT_CHECKS, AppliedPatches.DISABLE_UPDATE_PROMPTS,
                        AppliedPatches.DISABLE_TRACKING, AppliedPatches.KEEP_CHATS_OUT_OF_TRAINING,
                        AppliedPatches.REMOVE_MODEL_SWITCH_SUGGESTIONS, AppliedPatches.SHOW_EXPERT_AND_VISION_MODELS,
                        AppliedPatches.LIFT_ATTACHMENT_LIMITS, AppliedPatches.THINKING_CODE_COPY,
                        AppliedPatches.STANDARD_HOME_GREETING, AppliedPatches.REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS,
                        AppliedPatches.AMOLED_THEME, AppliedPatches.CUSTOM_ACCENT_COLOR, AppliedPatches.AUTO_CONTINUE,
                        AppliedPatches.LOGIN_SCREEN_PATCHES_BUTTON, AppliedPatches.ATTACH_LONG_PASTED_TEXT,
                        AppliedPatches.COPY_REPLY_AS_MARKDOWN, AppliedPatches.SWIPE_TO_OPEN_SETTINGS,
                        AppliedPatches.SWIPE_UP_FOR_NEW_CHAT, AppliedPatches.LOCAL_API)
                .contains(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedMessageDetails {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.MESSAGE_DETAILS.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedCopyReplyReasoning {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.COPY_REPLY_REASONING.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedSaveChatAsMarkdown {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.SAVE_CHAT_AS_MARKDOWN.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedCopyReplyAsMarkdown {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.COPY_REPLY_AS_MARKDOWN.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedLoginScreenButton {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.LOGIN_SCREEN_PATCHES_BUTTON.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedAutoContinue {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.AUTO_CONTINUE.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedTextWave {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.ANIMATED_REPLY_TEXT_WAVE.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedAmoledTheme {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.AMOLED_THEME.equals(key)) ? key : null;
        }

    }

    @Test
    public void keepAccentColorEmptyWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setText(PatchSettings.ACCENT_COLOR, "violet");

        Assert.assertEquals("", PatchSettings.accentColor());
    }

    @Test
    @Config(shadows = AppliedCustomAccentColor.class)
    public void returnTheSavedAccentColorWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setText(PatchSettings.ACCENT_COLOR, "violet");

        Assert.assertEquals("violet", PatchSettings.accentColor());
    }

    @Test
    @Config(shadows = AppliedCustomAccentColor.class)
    public void returnNoAccentColorWhenNothingIsSaved() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals("", PatchSettings.accentColor());
    }

    @Test
    public void keepSwipeToSettingsOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.swipeToSettings());
    }

    @Test
    @Config(shadows = AppliedSwipeToOpenSettings.class)
    public void swipeToSettingsFollowsTheSwitchWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.swipeToSettings());

        PatchSettings.setEnabled(PatchSettings.SWIPE_TO_SETTINGS, false);

        Assert.assertFalse(PatchSettings.swipeToSettings());
    }

    @Test
    public void keepSwipeUpForNewChatOffWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.swipeUpForNewChat());
    }

    @Test
    @Config(shadows = AppliedSwipeUpForNewChat.class)
    public void swipeUpForNewChatFollowsTheSwitchWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.swipeUpForNewChat());

        PatchSettings.setEnabled(PatchSettings.SWIPE_UP_FOR_NEW_CHAT, false);

        Assert.assertFalse(PatchSettings.swipeUpForNewChat());
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedCustomAccentColor {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.CUSTOM_ACCENT_COLOR.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedSwipeToOpenSettings {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.SWIPE_TO_OPEN_SETTINGS.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedSwipeUpForNewChat {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.SWIPE_UP_FOR_NEW_CHAT.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedDisableRootChecks {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.DISABLE_ROOT_CHECKS.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedDisableUpdatePrompts {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.DISABLE_UPDATE_PROMPTS.equals(key)) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedDisableTracking {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.DISABLE_TRACKING.equals(key)) ? key : null;
        }

    }

}
