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
package app.hxreborn.extension.deepseek.behavior;

import java.lang.reflect.Field;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class ChatBehaviorTest {

    private static final String HOST_KEY = "kv_settings_select_text_without_markdown_syntax";

    private static final String SEARCH_KEY = "kv_settings_search_state_on_launch";

    private static final int FIRST_CHOICE = 0;

    private static final int SECOND_CHOICE = 1;

    private static final int THIRD_CHOICE = 2;

    private SharedPreferences host;

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        this.host = RuntimeEnvironment.getApplication().getSharedPreferences("host", Context.MODE_PRIVATE);
        this.host.edit().clear().commit();
    }

    @After
    public void resetPreferences() throws ReflectiveOperationException {
        Field paused = PatchSettings.class.getDeclaredField("paused");
        paused.setAccessible(true);
        paused.setBoolean(null, false);
        PatchSettings.resetToDefaults();
        this.host.edit().clear().commit();
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void followTheHostWhilePatchesArePaused() {
        this.host.edit().putBoolean(HOST_KEY, true).commit();
        PatchSettings.setInteger(BehaviorSetting.SELECT_TEXT.preferenceKey, FIRST_CHOICE);
        PatchSettings.pause();

        Assert.assertTrue(ChatBehavior.readSelectText(this.host, HOST_KEY));
        Assert.assertFalse(ChatBehavior.containsSearchAtLaunch(this.host, SEARCH_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void followTheHostBooleanWhenNothingIsChosen() {
        this.host.edit().putBoolean(HOST_KEY, true).commit();

        Assert.assertTrue(ChatBehavior.containsSelectText(this.host, HOST_KEY));
        Assert.assertTrue(ChatBehavior.readSelectText(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void reportNoValueWhenNeitherSideHasOne() {
        Assert.assertFalse(ChatBehavior.containsSelectText(this.host, HOST_KEY));
        Assert.assertFalse(ChatBehavior.readSelectText(this.host, HOST_KEY));
        Assert.assertNull(ChatBehavior.readSearchAtLaunch(this.host, SEARCH_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void answerWithTheChosenBooleanOverTheHostValue() {
        this.host.edit().putBoolean(HOST_KEY, true).commit();
        BehaviorSetting.SELECT_TEXT.save(FIRST_CHOICE);

        Assert.assertTrue(ChatBehavior.containsSelectText(this.host, HOST_KEY));
        Assert.assertFalse(ChatBehavior.readSelectText(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void answerWithTheSecondBooleanChoice() {
        BehaviorSetting.SELECT_TEXT.save(SECOND_CHOICE);

        Assert.assertTrue(ChatBehavior.readSelectText(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void answerWithTheChosenSearchStateOverTheHostValue() {
        this.host.edit().putString(SEARCH_KEY, "on").commit();
        BehaviorSetting.SEARCH_AT_LAUNCH.save(THIRD_CHOICE);

        Assert.assertTrue(ChatBehavior.containsSearchAtLaunch(this.host, SEARCH_KEY));
        Assert.assertEquals("off", ChatBehavior.readSearchAtLaunch(this.host, SEARCH_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void answerWithKeepForTheSecondSearchChoice() {
        BehaviorSetting.SEARCH_IN_NEW_CHATS.save(SECOND_CHOICE);

        Assert.assertEquals("keep", ChatBehavior.readSearchInNewChats(this.host, SEARCH_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void followTheHostValueAfterChoosingTheDefault() {
        this.host.edit().putBoolean(HOST_KEY, true).commit();
        BehaviorSetting.SELECT_TEXT.save(FIRST_CHOICE);
        BehaviorSetting.SELECT_TEXT.save(BehaviorSetting.APP_DEFAULT);

        Assert.assertTrue(ChatBehavior.readSelectText(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void keepEachChoiceOnItsOwnSetting() {
        BehaviorSetting.HTML_PREVIEW.save(FIRST_CHOICE);

        Assert.assertTrue(ChatBehavior.readHtmlPreview(this.host, HOST_KEY));
        Assert.assertFalse(ChatBehavior.containsSingleDollarMath(this.host, HOST_KEY));
        Assert.assertFalse(ChatBehavior.containsSelectText(this.host, HOST_KEY));
    }

    @Test
    public void followTheHostValueWhenThePatchIsNotApplied() {
        this.host.edit().putBoolean(HOST_KEY, true).commit();
        BehaviorSetting.SELECT_TEXT.save(FIRST_CHOICE);

        Assert.assertTrue(ChatBehavior.readSelectText(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void writeNothingToTheHostStore() {
        BehaviorSetting.SELECT_TEXT.save(FIRST_CHOICE);
        BehaviorSetting.SEARCH_AT_LAUNCH.save(SECOND_CHOICE);
        ChatBehavior.containsSelectText(this.host, HOST_KEY);
        ChatBehavior.readSelectText(this.host, HOST_KEY);
        ChatBehavior.readSearchAtLaunch(this.host, SEARCH_KEY);

        Assert.assertTrue(this.host.getAll().isEmpty());
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void forgetEveryChoiceAfterReset() {
        BehaviorSetting.HTML_PREVIEW.save(SECOND_CHOICE);
        PatchSettings.resetToDefaults();

        Assert.assertFalse(BehaviorSetting.HTML_PREVIEW.isOverridden());
        Assert.assertFalse(ChatBehavior.containsHtmlPreview(this.host, HOST_KEY));
    }

    @Test
    @Config(shadows = AppliedChatBehaviorOptions.class)
    public void ignoreASavedChoiceThatNoLongerExists() {
        PatchSettings.setInteger(BehaviorSetting.SELECT_TEXT.preferenceKey, THIRD_CHOICE);

        Assert.assertEquals(BehaviorSetting.APP_DEFAULT, BehaviorSetting.SELECT_TEXT.saved());
        Assert.assertFalse(ChatBehavior.containsSelectText(this.host, HOST_KEY));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedChatBehaviorOptions {

        @Implementation
        protected static boolean chatBehaviorOptions() {
            return true;
        }

    }

}
