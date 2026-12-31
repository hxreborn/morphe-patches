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
package app.hxreborn.extension.outlook.summarize;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.chat.ChatFailure;
import app.hxreborn.extension.outlook.summarize.chat.ChatFixtures;
import app.hxreborn.extension.outlook.summarize.chat.Conversation;
import app.hxreborn.extension.outlook.summarize.chat.QueuedBackgroundExecutor;
import app.hxreborn.extension.outlook.summarize.chat.RecordingChatCalls;
import app.hxreborn.extension.outlook.summarize.chat.RequestKind;
import app.hxreborn.extension.outlook.summarize.chat.RequestLog;
import app.hxreborn.extension.outlook.summarize.chat.SavedTurn;
import app.hxreborn.extension.outlook.summarize.provider.ProviderFixtures;
import app.hxreborn.extension.outlook.summarize.provider.ProviderPreset;
import app.hxreborn.extension.outlook.summarize.provider.ProviderSettings;
import app.hxreborn.extension.outlook.summarize.provider.QuickPrompt;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ProviderRowsTest {

    private static final int SWITCH_ROW = 0;

    private static final int PRESET_ROW = 1;

    private static final int BASE_URL_ROW = 2;

    private static final int MODEL_ROW = 3;

    private static final int API_KEY_ROW = 4;

    private static final int SYSTEM_PROMPT_ROW = 5;

    private static final int INSTRUCTIONS_ROW = 6;

    private static final int QUICK_PROMPTS_ROW = 7;

    private static final int TEST_ROW = 8;

    private static final int LOG_ROW = 9;

    private static final int SAVED_ROW = 10;

    private static final String HOST = "llm.example.com";

    private static final String BASE_URL = "https://llm.example.com/v1";

    private static final String MODEL = "model-a";

    private static final String PLAIN_KEY = "sk-test-0123456789";

    private static final String MASKED_KEY = "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u20226789";

    private static final String REPLACEMENT_KEY = "sk-replacement-24680";

    private static final String REPLACEMENT_MASKED_KEY = "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u20224680";

    private SharedPreferences preferences;

    private ProviderSettings settings;

    private LinearLayout card;

    private Activity activity;

    private TestScreen screen;

    private ProviderRows rows;

    private RecordingChatCalls calls;

    private QueuedBackgroundExecutor backgroundExecutor;

    @Before
    public void openSettings() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setSummarizeMessagesWithAi(true);
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences(ProviderFixtures.PREFERENCES_NAME, Context.MODE_PRIVATE);
        this.settings = ProviderFixtures.readableSettings(this.preferences);
        this.calls = new RecordingChatCalls();
        this.backgroundExecutor = new QueuedBackgroundExecutor();
        ChatFixtures.requestLog().clear();
    }

    @After
    public void clearSettings() {
        this.preferences.edit().clear().commit();
        PatchSettings.setSummarizeMessagesWithAi(true);
        ChatFixtures.requestLog().clear();
        ChatFixtures.savedSummaries().clear();
    }

    @Test
    public void savesTheBaseUrlTrimmed() {
        // given
        givenRows();

        // when
        saveInRow(BASE_URL_ROW, "  " + BASE_URL + "  ");

        // then
        assertEquals(BASE_URL, this.settings.baseUrl());
    }

    @Test
    public void typedModelNameIsSavedFromThePicker() {
        // given
        givenProvider();
        this.calls.listModelsWith(ChatFixtures.models(Arrays.asList("listed-model")));
        givenRows();
        AlertDialog picker = openPicker();
        settle();

        // when
        TextView typeName = findText(picker.getWindow().getDecorView(), "Enter a model name");
        typeName.performClick();
        ShadowLooper.idleMainLooper();
        EditText editor = findEditor(ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView());
        String prefilled = editor.getText().toString();
        editor.setText("unlisted-model");
        ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertFalse(picker.isShowing());
        assertEquals(MODEL, prefilled);
        assertEquals("unlisted-model", this.settings.model());
        assertEquals("unlisted-model", summary(MODEL_ROW));
    }

    @Test
    public void showsThePresetNameForAPresetBaseUrl() {
        // given
        this.settings.setBaseUrl(ProviderPreset.GROQ.baseUrl());

        // when
        givenRows();

        // then
        assertEquals(ProviderPreset.GROQ.label(), summary(PRESET_ROW));
    }

    @Test
    public void showsCustomForAnotherBaseUrl() {
        // given
        givenRows();

        // when
        saveInRow(BASE_URL_ROW, BASE_URL);

        // then
        assertEquals("Custom", summary(PRESET_ROW));
    }

    @Test
    public void unsetRowsSayNotSet() {
        // when
        givenRows();

        // then
        assertEquals("Not set", summary(PRESET_ROW));
        assertEquals("Not set", summary(BASE_URL_ROW));
        assertEquals("Not set", summary(MODEL_ROW));
        assertEquals("None", summary(INSTRUCTIONS_ROW));
        assertEquals("Default", summary(SYSTEM_PROMPT_ROW));
    }

    @Test
    public void storesTheApiKeyThroughTheCipher() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        givenRows();

        // when
        saveInRow(API_KEY_ROW, PLAIN_KEY);

        // then
        assertEquals(PLAIN_KEY, this.settings.readConfig().apiKey());
        for (Map.Entry<String, ?> entry : this.preferences.getAll().entrySet()) {
            assertFalse(String.valueOf(entry.getValue()).contains(PLAIN_KEY));
        }
    }

    @Test
    public void keyRowShowsTheMaskedKeyEnding() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        givenRows();

        // when
        saveInRow(API_KEY_ROW, PLAIN_KEY);

        // then
        assertEquals(MASKED_KEY, summary(API_KEY_ROW));
    }

    @Test
    public void opensTheApiKeyEditorEmpty() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        this.settings.setApiKey(PLAIN_KEY, this.settings.baseUrl());
        givenRows();

        // when
        EditText editor = openEditor(API_KEY_ROW);

        // then
        assertEquals("", editor.getText().toString());
        assertEquals(MASKED_KEY, editor.getHint().toString());
    }

    @Test
    public void keyEditorOpenedForAnotherAddressSavesNothing() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        givenRows();
        EditText editor = openEditor(API_KEY_ROW);
        this.settings.setBaseUrl("https://other.example.com/v1");

        // when
        editor.setText(PLAIN_KEY);
        ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals("Could not store the API key on this device", ShadowToast.getTextOfLatestToast());
        assertFalse(this.settings.hasApiKey());
        this.settings.setBaseUrl(BASE_URL);
        assertFalse(this.settings.hasApiKey());
    }

    @Test
    public void savingAnEmptyKeyFieldKeepsTheSavedKey() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        this.settings.setApiKey(PLAIN_KEY, this.settings.baseUrl());
        givenRows();

        // when
        saveInRow(API_KEY_ROW, "");

        // then
        assertEquals(MASKED_KEY, summary(API_KEY_ROW));
        assertEquals(PLAIN_KEY, this.settings.readConfig().apiKey());
    }

    @Test
    public void removeClearsTheSavedKey() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        this.settings.setApiKey(PLAIN_KEY, this.settings.baseUrl());
        givenRows();
        openEditor(API_KEY_ROW);

        // when
        ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_NEUTRAL).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals("Not set", summary(API_KEY_ROW));
        assertFalse(this.settings.hasApiKey());
        assertTrue(this.settings.keyTail().isEmpty());
    }

    @Test
    public void removeIsATextButtonInTheErrorColor() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        this.settings.setApiKey(PLAIN_KEY, this.settings.baseUrl());
        givenRows();

        // when
        openEditor(API_KEY_ROW);

        // then
        Button remove = ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_NEUTRAL);
        assertEquals(new PanelStyle(this.activity).danger(), remove.getCurrentTextColor());
        assertTrue(remove.getBackground() instanceof RippleDrawable);
    }

    @Test
    public void cancelIsATextButtonInThePrimaryColor() {
        // given
        givenRows();

        // when
        openEditor(BASE_URL_ROW);

        // then
        Button cancel = ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_NEGATIVE);
        assertEquals(this.screen.style().accent, cancel.getCurrentTextColor());
        assertEquals(this.activity.getResources().getDisplayMetrics().density * 48, cancel.getMinimumHeight(), 0.5f);
    }

    @Test
    public void actionsAreRightAlignedWithRemoveCancelThenSave() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        this.settings.setApiKey(PLAIN_KEY, this.settings.baseUrl());
        givenRows();

        // when
        openEditor(API_KEY_ROW);

        // then
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        ViewGroup row = (ViewGroup) dialog.getButton(DialogInterface.BUTTON_POSITIVE).getParent();
        assertEquals(3, row.getChildCount());
        assertEquals(dialog.getButton(DialogInterface.BUTTON_NEUTRAL), row.getChildAt(0));
        assertEquals(dialog.getButton(DialogInterface.BUTTON_NEGATIVE), row.getChildAt(1));
        assertEquals(dialog.getButton(DialogInterface.BUTTON_POSITIVE), row.getChildAt(2));
        assertEquals(Gravity.END | Gravity.CENTER_VERTICAL, ((LinearLayout) row).getGravity());
    }

    @Test
    public void saveIsAFilledButtonThatFollowsTheAddressValidity() {
        // given
        givenRows();
        EditText editor = openEditor(BASE_URL_ROW);
        SettingsStyle style = this.screen.style();
        Button save = ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE);
        int filledLabel = SettingsStyle.contentColorOn(style.tonalContainer);
        int disabledLabel = SettingsStyle.colorWithAlpha(style.primaryText, 0x61);

        // when
        editor.setText("https://llm.example.com/v1");
        boolean validEnabled = save.isEnabled();
        int validLabel = save.getCurrentTextColor();
        editor.setText("ftp://bad host");

        // then
        assertTrue(validEnabled);
        assertEquals(filledLabel, validLabel);
        assertFalse(save.isEnabled());
        assertEquals(disabledLabel, save.getCurrentTextColor());
        assertTrue(save.getBackground() instanceof RippleDrawable);
    }

    @Test
    public void invalidAddressMarksTheOutlinedFieldAsAnError() {
        // given
        givenRows();
        EditText editor = openEditor(BASE_URL_ROW);
        View field = (View) editor.getParent().getParent();
        TextView label = (TextView) ((ViewGroup) field).getChildAt(1);

        // when
        editor.setText("ftp://bad host");
        boolean invalidActivated = field.isActivated();
        int invalidLabel = label.getCurrentTextColor();
        editor.setText("https://llm.example.com/v1");

        // then
        assertEquals("Base URL", label.getText().toString());
        assertTrue(invalidActivated);
        assertEquals(new PanelStyle(this.activity).danger(), invalidLabel);
        assertFalse(field.isActivated());
        assertEquals(null, editor.getBackground());
    }

    @Test
    public void keyDialogWithoutASavedKeyHasNoRemoveButton() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        givenRows();

        // when
        openEditor(API_KEY_ROW);

        // then
        Button remove = ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_NEUTRAL);
        assertTrue(remove == null || remove.getVisibility() != View.VISIBLE);
    }

    @Test
    public void keySavedBeforeTheEndingWasStoredIsBackfilledOnTheWorker() {
        // given
        givenProvider();
        SharedPreferences.Editor editor = this.preferences.edit();
        for (String name : this.preferences.getAll().keySet()) {
            if (name.startsWith("api_key_tail_origin_")) {
                editor.remove(name);
            }
        }
        editor.commit();
        givenRows();
        String beforeWorker = summary(API_KEY_ROW);

        // when
        settle();

        // then
        assertEquals("\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022", beforeWorker);
        assertEquals(MASKED_KEY, summary(API_KEY_ROW));
        assertEquals("6789", this.settings.keyTail());
    }

    @Test
    public void savingABaseUrlOnAnotherServerShowsThatServersKeyAndModel() {
        // given
        givenProvider();
        givenRows();

        // when
        saveInRow(BASE_URL_ROW, "https://other.example.com/v1");
        String otherKey = summary(API_KEY_ROW);
        String otherModel = summary(MODEL_ROW);
        saveInRow(BASE_URL_ROW, BASE_URL);

        // then
        assertEquals("Not set", otherKey);
        assertEquals("Not set", otherModel);
        assertEquals(MASKED_KEY, summary(API_KEY_ROW));
        assertEquals(MODEL, summary(MODEL_ROW));
        assertEquals(PLAIN_KEY, this.settings.readConfig().apiKey());
    }

    @Test
    public void pickingAPresetOnAnotherServerShowsThatServersKey() {
        // given
        givenProvider();
        givenRows();
        this.card.getChildAt(PRESET_ROW).performClick();

        // when
        Shadows.shadowOf(ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(ProviderPreset.GROQ.ordinal());
        ShadowLooper.idleMainLooper();

        // then
        assertEquals(ProviderPreset.GROQ.baseUrl(), this.settings.baseUrl());
        assertFalse(this.settings.hasApiKey());
        assertEquals("Not set", summary(API_KEY_ROW));
        assertEquals(ProviderPreset.GROQ.label(), summary(PRESET_ROW));
    }

    @Test
    public void providerPickerShowsHostsAndACustomEntryThatOpensTheBaseUrlDialog() {
        // given
        givenRows();
        this.card.getChildAt(PRESET_ROW).performClick();
        AlertDialog picker = ShadowAlertDialog.getLatestAlertDialog();
        ListView list = picker.getListView();
        List<String> texts = new ArrayList<>();
        for (int index = 0; index < list.getAdapter().getCount(); index++) {
            texts.addAll(ViewTexts.texts(list.getAdapter().getView(index, null, list)));
        }
        texts.removeAll(Collections.singleton(""));

        // when
        Shadows.shadowOf(picker).clickOnItem(ProviderPreset.values().length);
        ShadowLooper.idleMainLooper();

        // then
        assertTrue(texts.contains("openrouter.ai"));
        assertTrue(texts.indexOf("OpenCode Go") == texts.indexOf("openrouter.ai") + 1);
        assertTrue(texts.contains("opencode.ai"));
        assertTrue(texts.indexOf("AI/ML API") == texts.indexOf("opencode.ai") + 1);
        assertTrue(texts.contains("api.aimlapi.com"));
        assertTrue(texts.indexOf("AI API (aiapi.network)") == texts.indexOf("api.aimlapi.com") + 1);
        assertTrue(texts.contains("api.aiapi.network"));
        assertTrue(texts.contains("Custom"));
        assertEquals("Base URL", Shadows.shadowOf(ShadowAlertDialog.getLatestAlertDialog()).getTitle());
    }

    @Test
    public void savingAPathOnTheSameServerKeepsTheKeyQuietly() {
        // given
        givenProvider();
        givenRows();

        // when
        saveInRow(BASE_URL_ROW, "https://llm.example.com/v2");

        // then
        assertNull(ShadowToast.getLatestToast());
        assertEquals(MASKED_KEY, summary(API_KEY_ROW));
    }

    @Test
    public void baseUrlRowShowsTheBareAddress() {
        // given
        givenRows();

        // when
        saveInRow(BASE_URL_ROW, "llm.example.com/v1");

        // then
        assertEquals(BASE_URL, summary(BASE_URL_ROW));
        TextView summary = summaryView(BASE_URL_ROW);
        assertEquals(TextUtils.TruncateAt.MIDDLE, summary.getEllipsize());
        assertEquals(1, summary.getMaxLines());
    }

    @Test
    public void baseUrlRowFlagsAnInvalidStoredAddress() {
        // given
        this.settings.setBaseUrl("https://exa mple.com");

        // when
        givenRows();

        // then
        assertEquals("This address is not valid. Check it for typos", summary(BASE_URL_ROW));
    }

    @Test
    public void baseUrlSaveIsOnlyEnabledForAUsableAddress() {
        // given
        givenRows();
        EditText editor = openEditor(BASE_URL_ROW);
        Button save = ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE);

        // when
        editor.setText("ftp://bad host");
        boolean wrongScheme = save.isEnabled();
        editor.setText("http://8.8.8.8/v1");
        boolean publicHttp = save.isEnabled();
        List<String> publicHttpTexts = ViewTexts
            .texts(ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView());
        editor.setText("http://192.168.1.20:11434/v1");
        boolean privateHttp = save.isEnabled();
        editor.setText("http://nas.example.com/v1");
        boolean namedHttp = save.isEnabled();
        editor.setText("https://llm.example.com/v1");
        boolean https = save.isEnabled();

        // then
        assertFalse(wrongScheme);
        assertFalse(publicHttp);
        assertTrue(publicHttpTexts
            .contains("The base URL must use https. Plain http works only for addresses on your own network"));
        assertTrue(privateHttp);
        assertTrue(namedHttp);
        assertTrue(https);
    }

    @Test
    public void presetHostWithoutItsPathOffersTheFullAddress() {
        // given
        givenRows();
        EditText editor = openEditor(BASE_URL_ROW);
        View dialog = ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView();
        editor.setText("openrouter.ai");
        TextView suggestion = findText(dialog, "Use https://openrouter.ai/api/v1");
        TextView pathHelp = findText(dialog,
                "Enter the address without /chat/completions. The app adds it to each request");
        int pathHelpWithSuggestion = pathHelp.getVisibility();

        // when
        suggestion.performClick();

        // then
        assertEquals(ProviderPreset.OPENROUTER.baseUrl(), editor.getText().toString());
        assertEquals(View.GONE, suggestion.getVisibility());
        assertEquals(View.GONE, pathHelpWithSuggestion);
        assertEquals(View.VISIBLE, pathHelp.getVisibility());
    }

    @Test
    public void apiKeyDialogMasksTheKeyWithoutSecuringAnyWindow() {
        // given
        givenProvider();
        givenRows();

        // when
        this.card.getChildAt(API_KEY_ROW).performClick();
        AlertDialog keyDialog = ShadowAlertDialog.getLatestAlertDialog();
        int dialogFlags = keyDialog.getWindow().getAttributes().flags;
        EditText keyField = findEditor(keyDialog.getWindow().getDecorView());
        keyField.setText(PLAIN_KEY);
        keyDialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals(0, dialogFlags & WindowManager.LayoutParams.FLAG_SECURE);
        assertEquals(InputType.TYPE_TEXT_VARIATION_PASSWORD, keyField.getInputType() & InputType.TYPE_MASK_VARIATION);
        assertEquals(0, this.activity.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE);
        assertFalse(keyDialog.isShowing());
    }

    @Test
    public void customProviderShowsTheCurrentHost() {
        // given
        this.settings.setBaseUrl("http://192.168.1.10:11434/v1");
        givenRows();

        // when
        this.card.getChildAt(PRESET_ROW).performClick();
        ListView list = ShadowAlertDialog.getLatestAlertDialog().getListView();
        View custom = list.getAdapter().getView(ProviderPreset.values().length, null, list);

        // then
        assertTrue(ViewTexts.texts(custom).contains("192.168.1.10:11434"));
        assertTrue(findRadio(custom).isChecked());
    }

    @Test
    public void modelListShowsWholeRowsAtNormalFontScale() {
        assertModelListHoldsWholeRows(1.0f);
    }

    @Test
    public void modelListShowsWholeRowsAtLargeFontScale() {
        assertModelListHoldsWholeRows(1.3f);
    }

    @Test
    public void turningTheSwitchOffDisablesEveryViewInTheDependentRows() {
        // given
        givenRows();

        // when
        this.card.getChildAt(SWITCH_ROW).performClick();
        ShadowLooper.idleMainLooper();

        // then
        for (int row = PRESET_ROW; row <= TEST_ROW; row++) {
            assertAllDisabled(this.card.getChildAt(row));
        }
    }

    @Test
    public void requestLogCountFollowsEveryLoggedRequest() {
        // given
        givenMenu();
        this.rows.openPage();
        FrameLayout content = this.screen.menuDialog().findViewById(android.R.id.content);
        this.card = findCard(content);
        RequestLog log = ChatFixtures.requestLog();

        // when
        for (int index = 0; index < 3; index++) {
            ChatFixtures.recordSentRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 200);
        }
        ShadowLooper.idleMainLooper();

        // then
        assertEquals("3 requests logged", summary(LOG_ROW));
    }

    @Test
    public void localPresetBaseUrlDialogExplainsThatLocalhostIsThisPhone() {
        // given
        this.settings.setBaseUrl(ProviderPreset.OLLAMA.baseUrl());
        givenRows();

        // when
        openEditor(BASE_URL_ROW);

        // then
        assertTrue(ViewTexts.latestDialogTexts()
            .contains("localhost means this phone. For a server on a computer, use its network address"));
    }

    @Test
    public void keyRowExplainsAnUnreadableKey() {
        // given
        givenProvider();
        this.settings = ProviderFixtures.unreadableSettings(this.preferences);

        // when
        givenRows();
        settle();

        // then
        assertEquals("The key saved for llm.example.com can no longer be read on this device. Enter it again",
                summary(API_KEY_ROW));
    }

    @Test
    public void shortKeyShowsBulletsOnlyAndItsEndingIsNeverStored() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        givenRows();

        // when
        saveInRow(API_KEY_ROW, "sk-a1b2c");
        settle();

        // then
        assertEquals("\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022", summary(API_KEY_ROW));
        for (Map.Entry<String, ?> entry : this.preferences.getAll().entrySet()) {
            assertFalse(String.valueOf(entry.getValue()).contains("b2c"));
        }
    }

    @Test
    public void unreadableKeyStateFollowsTheBaseUrl() {
        // given
        givenProvider();
        this.settings.setBaseUrl("https://other.example.com/v1");
        this.settings.setApiKey(PLAIN_KEY, this.settings.baseUrl());
        this.settings.setBaseUrl("https://third.example.com/v1");
        this.settings = ProviderFixtures.unreadableSettings(this.preferences);
        givenRows();

        // when
        saveInRow(BASE_URL_ROW, "https://other.example.com/v1");
        settle();
        String keyedOrigin = summary(API_KEY_ROW);
        saveInRow(BASE_URL_ROW, "https://third.example.com/v1");
        settle();
        String keylessOrigin = summary(API_KEY_ROW);

        // then
        assertEquals("The key saved for other.example.com can no longer be read on this device. Enter it again",
                keyedOrigin);
        assertEquals("Not set", keylessOrigin);
    }

    @Test
    public void keyCheckFinishedAfterANewKeyIsSavedLeavesTheNewKeyReadable() {
        // given
        this.settings = ProviderFixtures.settingsUnableToRead(this.preferences, PLAIN_KEY);
        givenProvider();
        givenRows();
        openEditor(API_KEY_ROW).setText(REPLACEMENT_KEY);
        ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE).performClick();

        // when
        settle();

        // then
        assertEquals(REPLACEMENT_MASKED_KEY, summary(API_KEY_ROW));
    }

    @Test
    public void failedKeyReplacementChecksTheKeptKeyAgain() {
        // given
        this.settings = ProviderFixtures.settingsUnableToRead(this.preferences, PLAIN_KEY);
        givenProvider();
        givenRows();
        File directory = sharedPreferencesDirectory();
        assertTrue(directory.setWritable(false));

        // when
        try {
            saveInRow(API_KEY_ROW, REPLACEMENT_KEY);
        } finally {
            directory.setWritable(true);
        }
        settle();

        // then
        assertEquals("Could not store the API key on this device", ShadowToast.getTextOfLatestToast());
        assertEquals("The key saved for llm.example.com can no longer be read on this device. Enter it again",
                summary(API_KEY_ROW));
    }

    @Test
    public void savingANewKeyFetchesTheModelListAgain() {
        // given
        givenProvider();
        this.calls.listModelsWith(ChatFixtures.models(Arrays.asList("listed-model")));
        givenRows();
        AlertDialog picker = openPicker();
        settle();
        picker.dismiss();

        // when
        saveInRow(API_KEY_ROW, REPLACEMENT_KEY);
        openPicker();
        settle();

        // then
        assertEquals(2, this.calls.modelListRequests());
    }

    @Test
    public void keySaveThatFailsToReachTheFileStillFetchesTheModelListAgain() {
        // given
        givenProvider();
        this.calls.listModelsWith(ChatFixtures.models(Arrays.asList("listed-model")));
        givenRows();
        AlertDialog picker = openPicker();
        settle();
        picker.dismiss();
        File directory = sharedPreferencesDirectory();
        assertTrue(directory.setWritable(false));

        // when
        try {
            saveInRow(API_KEY_ROW, REPLACEMENT_KEY);
        } finally {
            directory.setWritable(true);
        }
        openPicker();
        settle();

        // then
        assertEquals("Could not store the API key on this device", ShadowToast.getTextOfLatestToast());
        assertEquals(2, this.calls.modelListRequests());
    }

    @Test
    public void keyWithInvalidCharactersIsRefusedWithAMessage() {
        // given
        this.settings.setBaseUrl(BASE_URL);
        givenRows();

        // when
        saveInRow(API_KEY_ROW, "sk-caf\u00e9");

        // then
        assertEquals("The key has characters that an API key cannot contain. Nothing was saved",
                ShadowToast.getTextOfLatestToast());
        assertEquals("Not set", summary(API_KEY_ROW));
    }

    @Test
    public void apiKeyEditorIsMaskedAndKeptFromAutofill() {
        // given
        givenRows();

        // when
        EditText editor = openEditor(API_KEY_ROW);

        // then
        assertEquals(View.IMPORTANT_FOR_AUTOFILL_NO, editor.getImportantForAutofill());
        assertFalse(editor.isSaveEnabled());
        assertEquals(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, editor.getInputType());
    }

    @Test
    public void customInstructionsRowShowsTheFirstLine() {
        // given
        givenRows();

        // when
        saveInRow(INSTRUCTIONS_ROW, "Use bullet points.\nKeep it short.");

        // then
        assertEquals("Use bullet points.", summary(INSTRUCTIONS_ROW));
        assertEquals("Use bullet points.\nKeep it short.", this.settings.customInstructions());
    }

    @Test
    public void systemPromptOpensWithTheBuiltInPromptAndSaysDefault() {
        // given
        givenRows();
        String before = summary(SYSTEM_PROMPT_ROW);

        // when
        EditText editor = openEditor(SYSTEM_PROMPT_ROW);

        // then
        assertEquals("Default", before);
        assertEquals(Conversation.defaultSystemPrompt(Conversation.replyLanguage()), editor.getText().toString());
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertEquals(View.GONE, dialog.getButton(DialogInterface.BUTTON_NEUTRAL).getVisibility());
    }

    @Test
    public void editedSystemPromptIsSavedAndSaysCustom() {
        // given
        givenRows();

        // when
        saveInRow(SYSTEM_PROMPT_ROW, "List three bullets.");

        // then
        assertEquals("Custom", summary(SYSTEM_PROMPT_ROW));
        assertEquals("List three bullets.", this.settings.systemPrompt());
    }

    @Test
    public void savingTheUnchangedBuiltInPromptKeepsItUnset() {
        // given
        givenRows();
        openEditor(SYSTEM_PROMPT_ROW);

        // when
        ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals("Default", summary(SYSTEM_PROMPT_ROW));
        assertEquals("", this.settings.systemPrompt());
    }

    @Test
    public void resetToDefaultClearsTheSystemPrompt() {
        // given
        this.settings.setSystemPrompt("List three bullets.");
        givenRows();
        EditText editor = openEditor(SYSTEM_PROMPT_ROW);
        String shown = editor.getText().toString();
        Button reset = ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_NEUTRAL);

        // when
        reset.performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals("List three bullets.", shown);
        assertEquals("Reset to default", reset.getText().toString());
        assertEquals("Default", summary(SYSTEM_PROMPT_ROW));
        assertEquals("", this.settings.systemPrompt());
    }

    @Test
    public void emptyCustomInstructionsShowNone() {
        // given
        this.settings.setCustomInstructions("Use bullet points.");
        givenRows();

        // when
        saveInRow(INSTRUCTIONS_ROW, "");

        // then
        assertEquals("None", summary(INSTRUCTIONS_ROW));
        assertEquals("", this.settings.customInstructions());
    }

    @Test
    public void keyRowSaysWhenTheAddressHasNoKey() {
        // given
        this.settings.setBaseUrl(BASE_URL);

        // when
        givenRows();

        // then
        assertEquals("Not set", summary(API_KEY_ROW));
    }

    @Test
    public void keyRowAsksForTheBaseUrlFirst() {
        // when
        givenRows();

        // then
        assertEquals("A key belongs to one base URL. Set the base URL first", summary(API_KEY_ROW));
    }

    @Test
    public void savingAKeyWithoutABaseUrlAsksForTheBaseUrl() {
        // given
        givenRows();

        // when
        saveInRow(API_KEY_ROW, PLAIN_KEY);

        // then
        assertEquals("A key belongs to one base URL. Set the base URL first", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void changingTheAddressSaysWhetherItHasAKey() {
        // given
        givenProvider();
        givenRows();

        // when
        saveInRow(BASE_URL_ROW, "https://other.example.com/v1");
        String other = ShadowToast.getTextOfLatestToast();
        saveInRow(BASE_URL_ROW, BASE_URL);

        // then
        assertEquals("No key is saved for other.example.com yet", other);
        assertEquals("A key is already saved for llm.example.com", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void changingToAnAddressWithAnUnreadableKeySaysSo() {
        // given
        givenProvider();
        this.settings.setBaseUrl("https://other.example.com/v1");
        this.settings = ProviderFixtures.unreadableSettings(this.preferences);
        givenRows();

        // when
        saveInRow(BASE_URL_ROW, BASE_URL);

        // then
        assertEquals("The key saved for llm.example.com can no longer be read. Enter it again",
                ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void baseUrlEditorShowsOnlyThePathHelpAndErrors() {
        // given
        givenRows();
        EditText editor = openEditor(BASE_URL_ROW);
        View dialog = ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView();

        // when
        editor.setText("llm.example.com/v1");
        List<String> valid = ViewTexts.texts(dialog);
        editor.setText("ftp://llm.example.com/v1");
        List<String> wrongScheme = ViewTexts.texts(dialog);
        editor.setText("https://llm.example.com/v1/chat/completions");
        List<String> fullPath = ViewTexts.texts(dialog);

        // then
        assertTrue(valid.contains("Enter the address without /chat/completions. The app adds it to each request"));
        for (String text : valid) {
            assertFalse(text.startsWith("Requests go to"));
        }
        assertTrue(wrongScheme.contains("Must start with https://"));
        assertTrue(fullPath.contains("Remove /chat/completions"));
        assertEquals(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                editor.getInputType());
    }

    @Test
    public void baseUrlShowsOnceInTheRow() {
        // given
        this.settings.setBaseUrl(BASE_URL);

        // when
        givenRows();

        // then
        int count = 0;
        for (String text : ViewTexts.texts(this.card.getChildAt(BASE_URL_ROW))) {
            if (text.contains(HOST)) {
                count++;
            }
        }
        assertEquals(1, count);
    }

    @Test
    public void everyDialogOfTheSectionIsKeptOutOfAutofill() {
        // given
        givenRows();

        // when
        EditText editor = openEditor(API_KEY_ROW);

        // then
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertEquals(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS,
                dialog.getWindow().getDecorView().getImportantForAutofill());
        View content = (View) editor.getParent().getParent().getParent();
        assertEquals(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS, content.getImportantForAutofill());
        assertFalse(editor.isImportantForAutofill());
        assertNull(editor.getAutofillHints());
    }

    @Test
    public void quickPromptsRowCountsSavedPrompts() {
        // given
        this.settings.setQuickPrompts(Arrays.asList(QuickPrompt.of("Tone", "What is the tone?"),
                QuickPrompt.of("People", "Who is mentioned?")));

        // when
        givenRows();

        // then
        assertEquals("Quick prompts", ViewTexts.texts(this.card.getChildAt(QUICK_PROMPTS_ROW)).get(0));
        assertEquals("2 prompts", summary(QUICK_PROMPTS_ROW));
    }

    @Test
    public void addingAQuickPromptSavesItAndUpdatesTheRow() {
        // given
        View page = openQuickPromptsPage();

        // when
        clickRow(page, "Add prompt");
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        List<EditText> editors = editors(dialog.getWindow().getDecorView());
        editors.get(0).setText("Tone");
        editors.get(1).setText("What is the tone of this email?");
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        List<QuickPrompt> prompts = this.settings.quickPrompts();
        assertEquals(1, prompts.size());
        assertEquals("Tone", prompts.get(0).label());
        assertEquals("What is the tone of this email?", prompts.get(0).text());
        assertEquals("1 prompt", summary(QUICK_PROMPTS_ROW));
        assertTrue(findText(page, "Tone") != null);
    }

    @Test
    public void quickPromptNeedsALabelAndText() {
        // given
        View page = openQuickPromptsPage();

        // when
        clickRow(page, "Add prompt");
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        editors(dialog.getWindow().getDecorView()).get(0).setText("Tone");

        // then
        assertFalse(dialog.getButton(DialogInterface.BUTTON_POSITIVE).isEnabled());
    }

    @Test
    public void deletingAQuickPromptRemovesIt() {
        // given
        this.settings.setQuickPrompts(Arrays.asList(QuickPrompt.of("Tone", "What is the tone?")));
        View page = openQuickPromptsPage();

        // when
        clickRow(page, "Tone");
        ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_NEUTRAL).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertTrue(this.settings.quickPrompts().isEmpty());
        assertEquals("None", summary(QUICK_PROMPTS_ROW));
    }

    @Test
    public void savedSummariesRowCountsSavedMessages() {
        // given
        ChatFixtures.savedSummaries().save("message:a", Collections.singletonList(new SavedTurn(null, "One.")));
        ChatFixtures.savedSummaries().save("message:b", Collections.singletonList(new SavedTurn(null, "Two.")));

        // when
        givenRows();

        // then
        assertEquals("Saved summaries", ViewTexts.texts(this.card.getChildAt(SAVED_ROW)).get(0));
        assertEquals("2 messages", summary(SAVED_ROW));
    }

    @Test
    public void deletingSavedSummariesEmptiesTheStore() {
        // given
        ChatFixtures.savedSummaries().save("message:a", Collections.singletonList(new SavedTurn(null, "One.")));
        givenRows();
        TextView count = summaryView(SAVED_ROW);

        // when
        this.card.getChildAt(SAVED_ROW).performClick();
        ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals(0, ChatFixtures.savedSummaries().size());
        assertEquals("None saved", count.getText().toString());
    }

    @Test
    public void privacyNoteSaysSummariesStayOnTheDevice() {
        // when
        givenRows();

        // then
        TextView note = (TextView) this.card.getChildAt(this.card.getChildCount() - 1);
        assertTrue(note.getText()
            .toString()
            .endsWith("Summaries and answers for your last 50 messages are saved on " + "this device"));
    }

    @Test
    public void privacyNoteIsReadByScreenReaders() {
        // when
        givenRows();

        // then
        View note = this.card.getChildAt(this.card.getChildCount() - 1);
        assertTrue(note instanceof TextView);
        assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_YES, note.getImportantForAccessibility());
        assertTrue(note.isFocusable());
        assertTrue(note.createAccessibilityNodeInfo().getText().toString().startsWith("The sender, subject"));
    }

    @Test
    public void testRowOpensTheTestDialogWithoutSendingAChatRequest() {
        // given
        givenProvider();
        givenRows();

        // when
        this.card.getChildAt(TEST_ROW).performClick();
        settle();

        // then
        assertEquals("Test connection", Shadows.shadowOf(ShadowAlertDialog.getLatestAlertDialog()).getTitle());
        assertEquals(1, this.calls.modelListRequests());
        assertEquals(0, this.calls.requests.size());
    }

    @Test
    public void modelSaveThatFailsToReachTheFileKeepsTheSavedModel() {
        // given
        givenProvider();
        this.calls.listModelsWith(ChatFixtures.models(Arrays.asList("listed-model")));
        givenRows();
        AlertDialog picker = openPicker();
        settle();
        ListView list = findList(picker.getWindow().getDecorView());
        File directory = sharedPreferencesDirectory();
        assertTrue(directory.setWritable(false));

        // when
        try {
            list.performItemClick(list.getAdapter().getView(0, null, list), 0, 0);
            ShadowLooper.idleMainLooper();
        } finally {
            directory.setWritable(true);
        }

        // then
        assertEquals("Could not save the model", ShadowToast.getTextOfLatestToast());
        assertEquals(MODEL, this.settings.model());
        assertEquals(MODEL, summary(MODEL_ROW));
    }

    @Test
    public void providerPickerRowsExposeWhichProviderIsChecked() {
        // given
        givenProvider();
        givenRows();

        // when
        this.card.getChildAt(PRESET_ROW).performClick();
        ListView list = ShadowAlertDialog.getLatestAlertDialog().getListView();
        AccessibilityNodeInfo first = list.getAdapter().getView(0, null, list).createAccessibilityNodeInfo();
        AccessibilityNodeInfo custom = list.getAdapter()
            .getView(list.getAdapter().getCount() - 1, null, list)
            .createAccessibilityNodeInfo();

        // then
        assertTrue(first.isCheckable());
        assertFalse(first.isChecked());
        assertTrue(custom.isCheckable());
        assertTrue(custom.isChecked());
    }

    @Test
    public void modelRowOpensTheListFiltersAndSavesTheChosenModel() {
        // given
        givenProvider();
        this.calls.listModelsWith(ChatFixtures.models(Arrays.asList("gpt-small", "deepseek-flash", "deepseek-v4-pro")));
        givenRows();
        AlertDialog picker = openPicker();
        settle();
        ListView list = findList(picker.getWindow().getDecorView());

        // when
        findEditor(picker.getWindow().getDecorView()).setText("deepseek");
        list.performItemClick(list.getAdapter().getView(1, null, list), 1, 1);
        ShadowLooper.idleMainLooper();

        // then
        assertEquals(1, this.calls.modelListRequests());
        assertEquals(2, list.getAdapter().getCount());
        assertEquals("deepseek-v4-pro", this.settings.model());
        assertEquals("deepseek-v4-pro", summary(MODEL_ROW));
        assertFalse(picker.isShowing());
        assertEquals(Collections.singletonList(RequestKind.MODEL_LIST), ChatFixtures.loggedKinds());
    }

    @Test
    public void modelListMarksTheCurrentModelAndShowsNamesAndTags() throws Exception {
        // given
        givenProvider();
        this.calls.listModelsWith(ChatFixtures.parsedModels("{\"data\":[{\"id\":\"vendor/fast:free\","
                + "\"name\":\"Vendor Fast\",\"pricing\":{\"prompt\":\"0\",\"completion\":\"0\"},"
                + "\"supported_parameters\":[\"reasoning\"]},{\"id\":\"" + MODEL + "\"}]}"));
        givenRows();

        // when
        AlertDialog picker = openPicker();
        settle();

        // then
        ListView list = findList(picker.getWindow().getDecorView());
        View first = list.getAdapter().getView(0, null, list);
        View current = list.getAdapter().getView(1, null, list);
        assertEquals(Arrays.asList("Vendor Fast", "vendor/fast:free, Free, Thinking"),
                ViewTexts.texts(first).subList(1, 3));
        assertFalse(findRadio(first).isChecked());
        assertTrue(findRadio(current).isChecked());
        assertEquals(MODEL + ". Selected", current.getContentDescription().toString());
    }

    @Test
    public void modelListFailureFallsBackToTheTextFieldWithTheReason() {
        // given
        givenProvider();
        this.calls.listModelsWith(ChatFixtures.modelFailure(ChatFixtures.failure(ChatFailure.UNAUTHORIZED, 401)));
        givenRows();
        AlertDialog picker = openPicker();

        // when
        settle();

        // then
        AlertDialog editor = ShadowAlertDialog.getLatestAlertDialog();
        assertFalse(picker.isShowing());
        assertTrue(editor.isShowing());
        assertTrue(ViewTexts.texts(editor.getWindow().getDecorView())
            .contains("The provider rejected the API key. Check it in hxreborn patches"));
        assertEquals(MODEL, findEditor(editor.getWindow().getDecorView()).getText().toString());
    }

    @Test
    public void modelListNamesAHostThatDoesNotResolve() {
        // given
        givenProvider();
        this.calls.listModelsWith(ChatFixtures.modelFailure(ChatFixtures.hostNotFound("llm.example.invalid")));
        givenRows();
        openPicker();

        // when
        settle();

        // then
        AlertDialog editor = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(ViewTexts.texts(editor.getWindow().getDecorView())
            .contains("Could not find llm.example.invalid. Check the base URL"));
    }

    @Test
    public void modelRowWithoutABaseUrlOpensTheTextFieldAtOnce() {
        // given
        givenRows();

        // when
        this.card.getChildAt(MODEL_ROW).performClick();
        settle();

        // then
        assertEquals(0, this.calls.modelListRequests());
        assertTrue(ViewTexts.latestDialogTexts().contains("A key belongs to one base URL. Set the base URL first"));
        assertTrue(findEditor(ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView()) != null);
    }

    @Test
    public void modelListIsCachedForThePageAndRefreshedOnRequest() {
        // given
        givenProvider();
        this.calls.listModelsWith(ChatFixtures.models(Arrays.asList("model-z")));
        givenRows();
        openPicker();
        settle();
        ShadowAlertDialog.getLatestAlertDialog().dismiss();
        ShadowLooper.idleMainLooper();

        // when
        AlertDialog reopened = openPicker();
        settle();
        int afterReopen = this.calls.modelListRequests();
        reopened.getButton(DialogInterface.BUTTON_NEUTRAL).performClick();
        settle();

        // then
        assertEquals(1, afterReopen);
        assertEquals(2, this.calls.modelListRequests());
        assertTrue(reopened.isShowing());
        assertTrue(ViewTexts.texts(reopened.getWindow().getDecorView()).contains("model-z"));
    }

    @Test
    public void closingTheModelPickerCancelsTheFetch() {
        // given
        givenProvider();
        givenRows();
        AlertDialog picker = openPicker();
        this.calls.duringNextRequest(() -> {
            picker.dismiss();
            ShadowLooper.idleMainLooper();
        });
        this.calls.listModelsWith(ChatFixtures.models(Arrays.asList("model-z")));

        // when
        settle();

        // then
        assertEquals(1, this.calls.cancellations());
        assertFalse(ViewTexts.texts(picker.getWindow().getDecorView()).contains("model-z"));
    }

    @Test
    public void closingTheModelPickerBeforeTheFetchSendsNothing() {
        // given
        givenProvider();
        givenRows();
        openPicker();

        // when
        ShadowAlertDialog.getLatestAlertDialog().dismiss();
        ShadowLooper.idleMainLooper();
        settle();

        // then
        assertEquals(0, this.calls.modelListRequests());
    }

    @Test
    public void switchingOffGreysTheDependentRowsAndBlocksTheirDialogs() {
        // given
        givenProvider();
        givenRows();

        // when
        this.card.getChildAt(SWITCH_ROW).performClick();
        ShadowLooper.idleMainLooper();
        this.card.getChildAt(PRESET_ROW).performClick();
        this.card.getChildAt(MODEL_ROW).performClick();
        this.card.getChildAt(TEST_ROW).performClick();
        settle();

        // then
        assertFalse(PatchSettings.summarizeMessagesWithAi());
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        assertEquals(0, this.calls.modelListRequests());
        for (int row = PRESET_ROW; row <= TEST_ROW; row++) {
            assertFalse(this.card.getChildAt(row).isEnabled());
            assertTrue(this.card.getChildAt(row).getAlpha() < 1f);
        }
        assertTrue(this.card.getChildAt(LOG_ROW).isEnabled());
    }

    @Test
    public void switchingBackOnEnablesTheRowsAgain() {
        // given
        givenProvider();
        PatchSettings.setSummarizeMessagesWithAi(false);
        givenRows();
        assertFalse(this.card.getChildAt(BASE_URL_ROW).isEnabled());

        // when
        this.card.getChildAt(SWITCH_ROW).performClick();
        ShadowLooper.idleMainLooper();
        this.card.getChildAt(BASE_URL_ROW).performClick();

        // then
        assertTrue(PatchSettings.summarizeMessagesWithAi());
        assertTrue(this.card.getChildAt(BASE_URL_ROW).isEnabled());
        assertEquals(1f, this.card.getChildAt(BASE_URL_ROW).getAlpha(), 0f);
        assertEquals("Base URL", Shadows.shadowOf(ShadowAlertDialog.getLatestAlertDialog()).getTitle());
    }

    @Test
    public void switchRowUsesTheShortTitle() {
        // when
        givenRows();

        // then
        assertEquals(Arrays.asList("Summarize with AI", "Adds Summarize with AI to the three-dot menu of each email"),
                ViewTexts.texts(this.card.getChildAt(SWITCH_ROW)));
    }

    @Test
    public void pageRowSummarySaysOffNotSetUpOrTheModelAndProvider() {
        // given
        LinearLayout menu = givenMenu();
        String notSetUp = menuSummary(menu);
        givenProvider();
        this.rows.openPage();
        String custom = menuSummary(menu);
        saveInRow(BASE_URL_ROW, ProviderPreset.OPENROUTER.baseUrl());
        this.settings.setModel("vendor/model:free");
        saveInRow(BASE_URL_ROW, ProviderPreset.OPENROUTER.baseUrl());
        String preset = menuSummary(menu);

        // when
        this.card.getChildAt(SWITCH_ROW).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals("On. Choose a provider and a model to start", notSetUp);
        assertEquals("On. Uses model-a on llm.example.com", custom);
        assertEquals("On. Uses vendor/model:free on OpenRouter", preset);
        assertEquals("Off", menuSummary(menu));
    }

    @Test
    public void pageRowOpensThePageAndBackReturnsToTheMenu() {
        // given
        LinearLayout menu = givenMenu();
        FrameLayout content = this.screen.menuDialog().findViewById(android.R.id.content);

        // when
        menu.getChildAt(0).performClick();
        View page = content.getChildAt(0);
        List<String> pageTexts = ViewTexts.texts(page);
        this.screen.closePage();

        // then
        assertTrue(pageTexts.contains("AI summary"));
        assertTrue(pageTexts.contains("Summarize with AI"));
        assertTrue(pageTexts.contains("Test connection"));
        assertTrue(pageTexts.contains("Request log"));
        assertEquals(menu, content.getChildAt(0));
    }

    @Test
    public void requestLogPageShowsOneCardPerRequestWithStatusKindAndTokens() {
        // given
        RequestLog log = ChatFixtures.requestLog();
        ChatFixtures.recordSentRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 200);
        ChatFixtures.recordSentRequest(log, RequestKind.MODEL_LIST, this.settings.readConfig(), 200);

        // when
        List<String> listed = ViewTexts.texts(openLogPage());

        // then
        assertTrue(listed.contains("Request log"));
        assertTrue(indexStartingWith(listed, "Models") < indexStartingWith(listed, "Summary"));
        assertTrue(listed.contains("200"));
        assertTrue(listed.contains("No tokens"));
        assertTrue(listed.contains("Tokens not reported"));
        assertTrue(listed.contains("1 ms"));
        assertTrue(listed.contains(DateUtils.formatDateTime(this.activity, log.entries().get(0).timeMs(),
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR | DateUtils.FORMAT_ABBREV_MONTH)));
        assertTrue(listed.contains(
                "The newest 50 requests and answers, including message text, are kept on this device until you clear the log. Your API key is never kept"));
        for (String text : listed) {
            assertFalse(text.contains("\u00b7"));
        }
    }

    @Test
    public void tappingARequestShowsItsRedactedDetailsWithCopy() {
        // given
        RequestLog log = ChatFixtures.requestLog();
        ChatFixtures.recordSentRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 200);
        View page = openLogPage();
        View card = findText(page, "Summary");
        while (!card.isClickable()) {
            card = (View) card.getParent();
        }
        View details = ((ViewGroup) card).getChildAt(((ViewGroup) card).getChildCount() - 1);
        boolean hiddenBefore = !details.isShown();

        // when
        card.performClick();

        // then
        assertTrue(hiddenBefore);
        assertTrue(details.isShown());
        List<String> shown = ViewTexts.texts(details);
        assertTrue(shown.get(0).startsWith("POST "));
        assertTrue(shown.contains("Copy"));
    }

    @Test
    public void copiedRequestDetailsHideTheKey() {
        // given
        givenProvider();
        ChatFixtures.recordKeyedRequest(ChatFixtures.requestLog(), RequestKind.SUMMARY, this.settings.readConfig());
        View page = openLogPage();
        View card = findText(page, "Summary");
        while (!card.isClickable()) {
            card = (View) card.getParent();
        }
        card.performClick();
        View details = ((ViewGroup) card).getChildAt(((ViewGroup) card).getChildCount() - 1);

        // when
        findText(details, "Copy").performClick();

        // then
        String copied = clipboard();
        assertTrue(copied, copied.contains("Authorization: Bearer " + ChatFixtures.REDACTED_KEY));
        assertFalse(copied.contains(PLAIN_KEY));
        for (String shown : ViewTexts.texts(details)) {
            assertFalse(shown.contains(PLAIN_KEY));
        }
    }

    @Test
    public void requestLogSaysNoTokensForRequestsThatFailedWithoutAnAnswer() {
        // given
        RequestLog log = ChatFixtures.requestLog();
        ChatFixtures.recordFailedRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 0,
                ChatFixtures.hostNotFound("llm.example.invalid"));
        ChatFixtures.recordFailedRequest(log, RequestKind.FOLLOW_UP, this.settings.readConfig(), 401,
                ChatFixtures.failure(ChatFailure.UNAUTHORIZED, 401));

        // when
        List<String> listed = ViewTexts.texts(openLogPage());

        // then
        assertTrue(listed.contains("Failed"));
        assertTrue(listed.contains("401"));
        assertEquals(2, count(listed, "No tokens"));
    }

    @Test
    public void requestLogCannotRuleOutTokensForATimedOutRequest() {
        // given
        RequestLog log = ChatFixtures.requestLog();
        ChatFixtures.recordFailedRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 0,
                ChatFixtures.failure(ChatFailure.TIMEOUT, 0));

        // when
        List<String> listed = ViewTexts.texts(openLogPage());

        // then
        assertTrue(listed.contains("Tokens not reported"));
        assertFalse(listed.contains("No tokens"));
    }

    @Test
    public void requestLogCannotRuleOutTokensForAnUnreachableRequest() {
        // given
        RequestLog log = ChatFixtures.requestLog();
        ChatFixtures.recordFailedRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 0,
                ChatFixtures.failure(ChatFailure.UNREACHABLE, 0));

        // when
        List<String> listed = ViewTexts.texts(openLogPage());

        // then
        assertTrue(listed.contains("Tokens not reported"));
        assertFalse(listed.contains("No tokens"));
    }

    @Test
    public void openRequestLogShowsARequestLoggedAfterItOpened() {
        // given
        View page = openLogPage();
        List<String> before = ViewTexts.texts(page);

        // when
        ChatFixtures.recordSentRequest(ChatFixtures.requestLog(), RequestKind.SUMMARY, this.settings.readConfig(), 200);
        ShadowLooper.idleMainLooper();

        // then
        assertTrue(before.contains("No requests yet"));
        assertTrue(ViewTexts.texts(page).contains("Summary"));
    }

    @Test
    public void regeneratedFollowUpIsCountedAsAFollowUp() {
        // given
        RequestLog log = ChatFixtures.requestLog();
        ChatFixtures.recordSentRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 200);
        ChatFixtures.recordSentRequest(log, RequestKind.REGENERATE_FOLLOW_UP, this.settings.readConfig(), 200);

        // when
        List<String> listed = ViewTexts.texts(openLogPage());

        // then
        assertTrue(listed.contains("Summaries 1"));
        assertTrue(listed.contains("Follow-ups 1"));
        assertTrue(listed.contains("Regenerate"));
    }

    @Test
    public void requestLogFilterChipsCountKindsAndHideEmptyOnes() {
        // given
        RequestLog log = ChatFixtures.requestLog();
        ChatFixtures.recordSentRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 200);
        ChatFixtures.recordSentRequest(log, RequestKind.TEST_MESSAGE, this.settings.readConfig(), 200);
        ChatFixtures.recordSentRequest(log, RequestKind.CONNECTION_CHECK, this.settings.readConfig(), 200);
        View page = openLogPage();
        List<String> before = ViewTexts.texts(page);

        // when
        findText(page, "Checks 2").performClick();
        List<String> filtered = ViewTexts.texts(page);

        // then
        assertTrue(before.contains("All 3"));
        assertTrue(before.contains("Summaries 1"));
        assertFalse(startsWithAny(before, "Follow-ups"));
        assertTrue(findText(page, "Checks 2").isSelected());
        assertTrue(filtered.contains("Test"));
        assertTrue(filtered.contains("Check"));
        assertFalse(filtered.contains("Summary"));
    }

    @Test
    public void clearConfirmationHasAFilledClearAndATextCancel() {
        // given
        ChatFixtures.recordSentRequest(ChatFixtures.requestLog(), RequestKind.SUMMARY, this.settings.readConfig(), 200);
        View page = openLogPage();

        // when
        findDescribed(page, "Clear log").performClick();

        // then
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        SettingsStyle style = this.screen.style();
        assertEquals(SettingsStyle.contentColorOn(style.tonalContainer),
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).getCurrentTextColor());
        assertEquals(style.accent, dialog.getButton(DialogInterface.BUTTON_NEGATIVE).getCurrentTextColor());
    }

    @Test
    public void requestLogClearsAfterConfirmationAndShowsTheEmptyState() {
        // given
        RequestLog log = ChatFixtures.requestLog();
        ChatFixtures.recordSentRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 200);
        ChatFixtures.recordSentRequest(log, RequestKind.MODEL_LIST, this.settings.readConfig(), 200);
        View page = openLogPage();

        // when
        findDescribed(page, "Clear log").performClick();
        ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals(0, log.size());
        assertTrue(ViewTexts.texts(page).contains("No requests yet"));
        assertTrue(ViewTexts.texts(page).contains("All 0"));
        assertFalse(findDescribed(page, "Clear log").isEnabled());
        assertEquals("No requests logged", summary(LOG_ROW));
    }

    @Test
    public void requestLogClearThatFailsToReachTheFileKeepsTheEntriesAndClear() {
        // given
        RequestLog log = ChatFixtures.requestLog();
        ChatFixtures.recordSentRequest(log, RequestKind.SUMMARY, this.settings.readConfig(), 200);
        View page = openLogPage();
        File directory = sharedPreferencesDirectory();
        assertTrue(directory.setWritable(false));

        // when
        try {
            findDescribed(page, "Clear log").performClick();
            ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE).performClick();
            ShadowLooper.idleMainLooper();
        } finally {
            directory.setWritable(true);
        }

        // then
        assertEquals("Could not clear the request log", ShadowToast.getTextOfLatestToast());
        assertEquals(1, log.size());
        assertTrue(ViewTexts.texts(page).contains("All 1"));
        assertTrue(findDescribed(page, "Clear log").isEnabled());
        log.clear();
    }

    @Test
    public void emptyRequestLogSaysNoRequestsYet() {
        // when
        View page = openLogPage();

        // then
        assertTrue(ViewTexts.texts(page).contains("No requests yet"));
        assertFalse(findDescribed(page, "Clear log").isEnabled());
    }

    private View openQuickPromptsPage() {
        givenMenu();
        this.rows.openPage();
        FrameLayout content = this.screen.menuDialog().findViewById(android.R.id.content);
        this.card = findCard(content);
        this.card.getChildAt(QUICK_PROMPTS_ROW).performClick();
        ShadowLooper.idleMainLooper();
        return content.getChildAt(0);
    }

    private static void clickRow(View page, String title) {
        View row = findText(page, title);
        while (row != null && !row.isClickable()) {
            row = (View) row.getParent();
        }
        assertTrue(title, row != null);
        row.performClick();
    }

    private static List<EditText> editors(View view) {
        List<EditText> found = new ArrayList<>();
        if (view instanceof EditText) {
            found.add((EditText) view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                found.addAll(editors(group.getChildAt(index)));
            }
        }
        return found;
    }

    private View openLogPage() {
        givenMenu();
        this.rows.openPage();
        FrameLayout content = this.screen.menuDialog().findViewById(android.R.id.content);
        this.card = findCard(content);
        this.card.getChildAt(LOG_ROW).performClick();
        ShadowLooper.idleMainLooper();
        return content.getChildAt(0);
    }

    private static int count(List<String> texts, String wanted) {
        int count = 0;
        for (String text : texts) {
            if (text.equals(wanted)) {
                count++;
            }
        }
        return count;
    }

    private static boolean startsWithAny(List<String> texts, String prefix) {
        for (String text : texts) {
            if (text.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static View findDescribed(View view, String description) {
        if (view.getContentDescription() != null && description.contentEquals(view.getContentDescription())) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = findDescribed(group.getChildAt(index), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void givenRows() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.screen = new TestScreen(this.activity);
        this.card = new LinearLayout(this.activity);
        this.card.setOrientation(LinearLayout.VERTICAL);
        this.rows = new ProviderRows(this.screen,
                ChatFixtures.backend(this.settings, this.calls, this.backgroundExecutor));
        this.rows.addTo(this.card);
    }

    private LinearLayout givenMenu() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        Settings.Global.putFloat(this.activity.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 0f);
        this.screen = new TestScreen(this.activity);
        LinearLayout menu = new LinearLayout(this.activity);
        menu.setOrientation(LinearLayout.VERTICAL);
        this.rows = new ProviderRows(this.screen,
                ChatFixtures.backend(this.settings, this.calls, this.backgroundExecutor));
        this.rows.addPageRow(menu);
        this.screen.menuDialog().setContentView(menu);
        this.screen.menuDialog().show();
        ShadowLooper.idleMainLooper();
        this.card = null;
        return menu;
    }

    private String menuSummary(LinearLayout menu) {
        if (this.card == null) {
            FrameLayout content = this.screen.menuDialog().findViewById(android.R.id.content);
            if (content.getChildAt(0) != menu) {
                this.card = findCard(content.getChildAt(0));
            }
        }
        return ViewTexts.texts(menu.getChildAt(0)).get(1);
    }

    private static String clipboard() {
        ClipboardManager clipboard = (ClipboardManager) RuntimeEnvironment.getApplication()
            .getSystemService(Context.CLIPBOARD_SERVICE);
        return clipboard.getPrimaryClip().getItemAt(0).getText().toString();
    }

    private void givenProvider() {
        this.settings.setBaseUrl(BASE_URL);
        this.settings.setModel(MODEL);
        this.settings.setApiKey(PLAIN_KEY, this.settings.baseUrl());
    }

    private String summary(int row) {
        return ViewTexts.texts(this.card.getChildAt(row)).get(1);
    }

    private TextView summaryView(int row) {
        return findText(this.card.getChildAt(row), summary(row));
    }

    private static File sharedPreferencesDirectory() {
        return new File(RuntimeEnvironment.getApplication().getApplicationInfo().dataDir, "shared_prefs");
    }

    private void settle() {
        this.backgroundExecutor.runAll();
        ShadowLooper.idleMainLooper();
    }

    private void saveInRow(int row, String text) {
        openEditor(row).setText(text);
        Button save = ShadowAlertDialog.getLatestAlertDialog().getButton(DialogInterface.BUTTON_POSITIVE);
        assertTrue(save.isEnabled());
        save.performClick();
        ShadowLooper.idleMainLooper();
    }

    private void assertModelListHoldsWholeRows(float fontScale) {
        // given
        RuntimeEnvironment.setFontScale(fontScale);
        givenProvider();
        List<String> ids = new ArrayList<>();
        for (int index = 0; index < 40; index++) {
            ids.add("vendor/model-" + index);
        }
        this.calls.listModelsWith(ChatFixtures.models(ids));
        givenRows();

        // when
        AlertDialog picker = openPicker();
        settle();

        // then
        ListView list = findList(picker.getWindow().getDecorView());
        int height = list.getLayoutParams().height;
        int widthSpec = View.MeasureSpec.makeMeasureSpec(list.getWidth(), View.MeasureSpec.EXACTLY);
        int rowsHeight = list.getPaddingTop() + list.getPaddingBottom();
        int index = 0;
        while (rowsHeight < height) {
            View row = list.getAdapter().getView(index, null, list);
            row.measure(widthSpec, View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            rowsHeight += row.getMeasuredHeight() + ((index > 0) ? list.getDividerHeight() : 0);
            index++;
        }
        assertEquals(height, rowsHeight);
        assertTrue(index > 1);
        assertTrue(index < ids.size());
    }

    private static void assertAllDisabled(View view) {
        assertFalse(view.isEnabled());
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                assertAllDisabled(group.getChildAt(index));
            }
        }
    }

    private EditText openEditor(int row) {
        this.card.getChildAt(row).performClick();
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        return findEditor(dialog.getWindow().getDecorView());
    }

    private AlertDialog openPicker() {
        this.card.getChildAt(MODEL_ROW).performClick();
        return ShadowAlertDialog.getLatestAlertDialog();
    }

    private static int indexStartingWith(List<String> texts, String prefix) {
        for (int index = 0; index < texts.size(); index++) {
            if (texts.get(index).startsWith(prefix)) {
                return index;
            }
        }
        return Integer.MAX_VALUE;
    }

    private static LinearLayout findCard(View view) {
        if (view instanceof LinearLayout && ((LinearLayout) view).getChildCount() > LOG_ROW
                && ViewTexts.texts(((LinearLayout) view).getChildAt(SWITCH_ROW)).contains("Summarize with AI")) {
            return (LinearLayout) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                LinearLayout found = findCard(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static RadioButton findRadio(View view) {
        if (view instanceof RadioButton) {
            return (RadioButton) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                RadioButton found = findRadio(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = findText(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static ListView findList(View view) {
        if (view instanceof ListView) {
            return (ListView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                ListView found = findList(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static EditText findEditor(View view) {
        if (view instanceof EditText) {
            return (EditText) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                EditText found = findEditor(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static final class TestScreen extends PatchesSettingsDialogBase {

        private final SettingsStyle style;

        private final SettingsRows rows;

        TestScreen(Activity activity) {
            super(activity, new Dialog(activity));
            this.style = new SettingsStyle(activity, false, Color.WHITE, Color.WHITE, Color.GRAY, Color.BLACK,
                    Color.DKGRAY, Color.BLUE, Color.LTGRAY, Typeface.DEFAULT) {
                @Override
                protected int backIconResource() {
                    return 0;
                }
            };
            this.rows = new SettingsRows(activity, this.style) {
            };
        }

        Dialog menuDialog() {
            return dialog();
        }

        @Override
        protected View createContent() {
            return new LinearLayout(activity());
        }

        @Override
        public SettingsStyle style() {
            return this.style;
        }

        @Override
        public SettingsRows rows() {
            return this.rows;
        }

    }

}
