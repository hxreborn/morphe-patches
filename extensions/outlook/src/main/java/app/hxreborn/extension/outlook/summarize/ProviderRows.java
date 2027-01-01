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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.outlook.settings.AppliedPatches;
import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.chat.ChatBackend;
import app.hxreborn.extension.outlook.summarize.chat.Conversation;
import app.hxreborn.extension.outlook.summarize.chat.ModelList;
import app.hxreborn.extension.outlook.summarize.provider.ApiKeySaveResult;
import app.hxreborn.extension.outlook.summarize.provider.BaseUrlSaveResult;
import app.hxreborn.extension.outlook.summarize.provider.KeyState;
import app.hxreborn.extension.outlook.summarize.provider.ProviderEndpoint;
import app.hxreborn.extension.outlook.summarize.provider.ProviderPreset;
import app.hxreborn.extension.outlook.summarize.provider.ProviderSettings;
import app.hxreborn.extension.outlook.summarize.settings.ModelPicker;
import app.hxreborn.extension.outlook.summarize.settings.ProviderTextDialog;
import app.hxreborn.extension.outlook.summarize.settings.QuickPromptsPage;
import app.hxreborn.extension.outlook.summarize.settings.RequestLogPage;
import app.hxreborn.extension.outlook.summarize.settings.TestConnectionDialog;
import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.RowLabels;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressWarnings("unused")
public final class ProviderRows {

    private static final String SUMMARIZE_ICON = "hx_outlook_ic_summarize";

    private static final String PROVIDER_ICON = "hx_outlook_ic_provider";

    private static final String BASE_URL_ICON = "hx_outlook_ic_base_url";

    private static final String MODEL_ICON = "hx_outlook_ic_model";

    private static final String API_KEY_ICON = "hx_outlook_ic_api_key";

    private static final String INSTRUCTIONS_ICON = "hx_outlook_ic_instructions";

    private static final String SYSTEM_PROMPT_ICON = "hx_outlook_ic_templates";

    private static final String TEST_ICON = "hx_outlook_ic_test_connection";

    private static final String LOG_ICON = "hx_outlook_ic_request_log";

    private static final String SAVED_ICON = "hx_outlook_ic_saved_summaries";

    private static final String QUICK_PROMPTS_ICON = "hx_outlook_ic_quick_prompts";

    private static final String BASE_URL_SETTING = "ai_provider_base_url";

    private static final String MODEL_SETTING = "ai_provider_model";

    private static final String API_KEY_SETTING = "ai_provider_api_key";

    private static final String INSTRUCTIONS_SETTING = "ai_provider_custom_instructions";

    private static final String SYSTEM_PROMPT_SETTING = "ai_provider_system_prompt";

    private static final String PROVIDER_KEY = "ai_provider_preset";

    private static final String QUICK_PROMPTS_KEY = "ai_provider_quick_prompts";

    private static final String TEST_KEY = "ai_provider_test";

    private static final String LOG_KEY = "ai_provider_request_log";

    private static final String SAVED_KEY = "ai_provider_saved_summaries";

    private static final int SENTENCE_MAX_LINES = 4;

    private static final int NOTE_TOP_MARGIN_DP = 12;

    private static final int NOTE_RADIUS_DP = 16;

    private static final int NOTE_HORIZONTAL_PADDING_DP = 16;

    private static final int NOTE_VERTICAL_PADDING_DP = 14;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String MASK = "\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022";

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final PatchesMenuScreen screen;

    private final ChatBackend backend;

    private final ProviderSettings settings;

    private final SummaryStrings strings;

    private final ProviderTextDialog textDialog;

    private final RestartSetting enabledSetting;

    private final RestartSetting baseUrlSetting;

    private final RestartSetting modelSetting;

    private final RestartSetting apiKeySetting;

    private final RestartSetting instructionsSetting;

    private final RestartSetting systemPromptSetting;

    private final Map<String, ModelList> modelLists = new HashMap<>();

    private final List<View> dependentRows = new ArrayList<>();

    private final SharedPreferences.OnSharedPreferenceChangeListener logWatcher = (changed, key) -> showLogCount();

    private final ViewTreeObserver.OnWindowFocusChangeListener focusWatcher = (focused) -> {
        if (focused) {
            showLogCount();
            showSavedCount();
        }
    };

    private RowLabels pageRowLabels;

    private TextView presetSummary;

    private TextView baseUrlSummary;

    private TextView modelSummary;

    private TextView apiKeySummary;

    private TextView instructionsSummary;

    private TextView systemPromptSummary;

    private TextView quickPromptsSummary;

    private TextView logSummary;

    private TextView savedSummary;

    private boolean keyUnreadable;

    private int keyCheckGeneration;

    ProviderRows(PatchesMenuScreen screen, ChatBackend backend) {
        this.screen = screen;
        this.backend = backend;
        this.settings = backend.settings();
        this.strings = new SummaryStrings(screen.activity());
        this.textDialog = new ProviderTextDialog(screen.activity(), screen.style(), this.strings);
        this.enabledSetting = screen.setting(PatchSettings.SUMMARIZE_MESSAGES_WITH_AI, RestartPolicy.LIVE,
                PatchSettings::summarizeMessagesWithAi);
        this.baseUrlSetting = screen.setting(BASE_URL_SETTING, RestartPolicy.LIVE, this.settings::baseUrl);
        this.modelSetting = screen.setting(MODEL_SETTING, RestartPolicy.LIVE, this.settings::model);
        this.apiKeySetting = screen.setting(API_KEY_SETTING, RestartPolicy.LIVE, this.settings::hasApiKey);
        this.instructionsSetting = screen.setting(INSTRUCTIONS_SETTING, RestartPolicy.LIVE,
                this.settings::customInstructions);
        this.systemPromptSetting = screen.setting(SYSTEM_PROMPT_SETTING, RestartPolicy.LIVE,
                this.settings::systemPrompt);
    }

    public static void add(PatchesMenuScreen screen, LinearLayout card) {
        new ProviderRows(screen, ChatBackend.forContext(screen.activity())).addPageRow(card);
    }

    public static void resetToDefaults(Context context) {
        new ProviderSettings(context).resetToDefaults();
    }

    void addPageRow(LinearLayout card) {
        SettingsRows rows = this.screen.rows();
        rows.patchStates()
            .trackSwitch(AppliedPatches.name(AppliedPatches.SUMMARIZE_MESSAGES_WITH_AI), this.enabledSetting);
        this.pageRowLabels = RowLabels.of(rows.pageRow(card, PatchSettings.SUMMARIZE_MESSAGES_WITH_AI, SUMMARIZE_ICON,
                this.strings.pageTitle(), pageSummary(), this::openPage));
    }

    void openPage() {
        this.screen.openPage(createPage());
    }

    private View createPage() {
        LinearLayout card = this.screen.rows().card();
        addTo(card);
        return page(this.screen, this.strings.pageTitle(), null, card);
    }

    public static View page(PatchesMenuScreen screen, String title, View action, View body) {
        Activity activity = screen.activity();
        SettingsStyle style = screen.style();
        LinearLayout column = MenuLayout.createColumn(activity);
        int inset = style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, style.dp(CONTENT_BOTTOM_PADDING_DP));
        column.addView(body);
        LargeTopAppBar appBar = style.largeTopAppBar(title, screen::closePage, action);
        ScrollView scroll = new ScrollView(activity);
        style.fadeScrollEdges(scroll);
        scroll.addView(appBar.wrapWithLargeTitle(column),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        appBar.collapseOnScroll(scroll);
        LinearLayout page = MenuLayout.createColumn(activity);
        page.setBackgroundColor(style.screenBackground);
        page.setOnApplyWindowInsetsListener(ProviderRows::applySystemBarInsets);
        page.addView(appBar.pinnedRow());
        MenuLayout.addWeightedContent(page, scroll);
        return page;
    }

    void addTo(LinearLayout card) {
        SettingsRows rows = this.screen.rows();
        this.dependentRows.clear();
        rows.switchRow(card, SUMMARIZE_ICON, this.strings.action(), this.strings.switchSummary(),
                PatchSettings.summarizeMessagesWithAi(), this.enabledSetting, this::setEnabled);
        this.presetSummary = dependentRow(card, PROVIDER_KEY, PROVIDER_ICON, this.strings.providerTitle(),
                this::choosePreset);
        this.baseUrlSummary = dependentRow(card, BASE_URL_SETTING, BASE_URL_ICON, this.strings.baseUrlTitle(),
                this::editBaseUrl);
        this.modelSummary = dependentRow(card, MODEL_SETTING, MODEL_ICON, this.strings.modelTitle(), this::chooseModel);
        this.apiKeySummary = dependentRow(card, API_KEY_SETTING, API_KEY_ICON, this.strings.apiKeyTitle(),
                this::editApiKey);
        this.systemPromptSummary = dependentRow(card, SYSTEM_PROMPT_SETTING, SYSTEM_PROMPT_ICON,
                this.strings.systemPromptTitle(), this::editSystemPrompt);
        this.instructionsSummary = dependentRow(card, INSTRUCTIONS_SETTING, INSTRUCTIONS_ICON,
                this.strings.instructionsTitle(), this::editInstructions);
        this.quickPromptsSummary = dependentRow(card, QUICK_PROMPTS_KEY, QUICK_PROMPTS_ICON,
                this.strings.quickPromptsTitle(), this::openQuickPrompts);
        showSentence(dependentRow(card, TEST_KEY, TEST_ICON, this.strings.testTitle(), this::testConnection),
                this.strings.testSummary());
        String logCount = RequestLogPage.summary(this.strings, this.backend.requestLog().size());
        rows.actionRow(card, LOG_KEY, LOG_ICON, this.strings.logTitle(), logCount, this::showRequestLog);
        this.logSummary = summaryOf(card.getChildAt(card.getChildCount() - 1), logCount);
        String savedCount = this.strings.savedCount(this.backend.savedSummaries().size());
        rows.actionRow(card, SAVED_KEY, SAVED_ICON, this.strings.savedTitle(), savedCount, this::confirmDeleteSaved);
        this.savedSummary = summaryOf(card.getChildAt(card.getChildCount() - 1), savedCount);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = this.screen.style().dp(NOTE_TOP_MARGIN_DP);
        card.addView(privacyNote(), noteParams);
        showValues();
        checkSavedKey();
        showEnabled(PatchSettings.summarizeMessagesWithAi());
        card.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View attached) {
                ProviderRows.this.backend.requestLog().watch(ProviderRows.this.logWatcher);
                attached.getViewTreeObserver().addOnWindowFocusChangeListener(ProviderRows.this.focusWatcher);
                showLogCount();
                showSavedCount();
            }

            @Override
            public void onViewDetachedFromWindow(View detached) {
                ProviderRows.this.backend.requestLog().unwatch(ProviderRows.this.logWatcher);
                detached.getViewTreeObserver().removeOnWindowFocusChangeListener(ProviderRows.this.focusWatcher);
            }
        });
    }

    private TextView dependentRow(LinearLayout card, String key, String icon, String title, Runnable action) {
        String placeholder = title + "\n";
        this.screen.rows().actionRow(card, key, icon, title, placeholder, () -> {
            if (PatchSettings.summarizeMessagesWithAi()) {
                action.run();
            }
        });
        View row = card.getChildAt(card.getChildCount() - 1);
        this.dependentRows.add(row);
        return summaryOf(row, placeholder);
    }

    private void setEnabled(boolean enabled) {
        PatchSettings.setSummarizeMessagesWithAi(enabled);
        showEnabled(PatchSettings.summarizeMessagesWithAi());
        showPageSummary();
    }

    private void showEnabled(boolean enabled) {
        for (View row : this.dependentRows) {
            setEnabledTree(row, enabled);
            row.setAlpha(enabled ? 1f : PanelStyle.DISABLED_ALPHA);
        }
    }

    private static void setEnabledTree(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (!(view instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            setEnabledTree(group.getChildAt(index), enabled);
        }
    }

    private void choosePreset() {
        this.textDialog.pickProvider(this.strings.providerTitle(), this.settings.baseUrl(), this::saveBaseUrl,
                this::editBaseUrl);
    }

    private void editBaseUrl() {
        String baseUrl = this.settings.baseUrl();
        ProviderPreset preset = ProviderPreset.forBaseUrl(baseUrl);
        String message = (preset != null && preset.isOnThisDevice()) ? this.strings.onThisDeviceHint()
                : this.strings.baseUrlSummary();
        this.textDialog.editAddress(this.strings.baseUrlTitle(), message, this.strings.baseUrlHint(), baseUrl,
                this::saveBaseUrl);
    }

    private void saveBaseUrl(String text) {
        BaseUrlSaveResult result = this.settings.setBaseUrl(text);
        String outcome = baseUrlOutcome(result, ProviderEndpoint.host(this.settings.baseUrl()));
        if (outcome != null) {
            toast(outcome);
        }
        this.keyUnreadable = false;
        showValues();
        checkSavedKey();
        this.baseUrlSetting.changed();
        this.apiKeySetting.changed();
        this.modelSetting.changed();
    }

    private String baseUrlOutcome(BaseUrlSaveResult result, String host) {
        switch (result) {
            case STORAGE_FAILED:
                return this.strings.baseUrlFailed();
            case SAVED_WITH_KEY:
                return this.strings.baseUrlHasKey(host);
            case SAVED_WITHOUT_KEY:
                return this.strings.baseUrlNoKey(host);
            case SAVED_KEY_UNREADABLE:
                return this.strings.baseUrlKeyUnreadable(host);
            default:
                return null;
        }
    }

    private void chooseModel() {
        new ModelPicker(this.screen.activity(), this.screen.style(), this.strings, this.backend)
            .show(this.settings.model(), this.modelLists, this::saveModel, this::typeModel);
    }

    private void typeModel(String reason) {
        this.textDialog.editModel(this.strings.modelTitle(), reason.isEmpty() ? this.strings.modelSummary() : reason,
                this.settings.model(), this::saveModel);
    }

    private void saveModel(String model) {
        if (!this.settings.setModel(model)) {
            toast(this.strings.modelFailed());
        }
        showValues();
        this.modelSetting.changed();
    }

    private void editApiKey() {
        String editedBaseUrl = this.settings.baseUrl();
        boolean saved = this.settings.hasApiKey();
        this.textDialog.editSecret(this.strings.apiKeyTitle(),
                saved ? this.strings.apiKeySummary() + " " + this.strings.apiKeyMessage()
                        : this.strings.apiKeySummary(),
                saved ? maskedKey(this.settings.keyTail()) : null, (text) -> saveApiKey(text, editedBaseUrl),
                () -> saveApiKey("", editedBaseUrl));
    }

    private void saveApiKey(String text, String editedBaseUrl) {
        ApiKeySaveResult result = this.settings.setApiKey(text, editedBaseUrl);
        if (result == ApiKeySaveResult.INVALID_CHARACTERS) {
            toast(this.strings.apiKeyInvalid());
        } else if (result == ApiKeySaveResult.NO_BASE_URL) {
            toast(this.strings.baseUrlFirst());
        } else {
            if (result == ApiKeySaveResult.STORAGE_FAILED) {
                toast(this.strings.apiKeyFailed());
                checkSavedKey();
            } else {
                this.keyUnreadable = false;
                this.keyCheckGeneration++;
            }
            this.modelLists.clear();
        }
        showValues();
        this.apiKeySetting.changed();
    }

    private void checkSavedKey() {
        int generation = ++this.keyCheckGeneration;
        if (!this.settings.hasApiKey()) {
            return;
        }
        this.backend.runInBackground(() -> {
            KeyState state = this.settings.checkSavedKey();
            this.mainThread.post(() -> {
                if (generation != this.keyCheckGeneration) {
                    return;
                }
                this.keyUnreadable = state == KeyState.UNREADABLE;
                showValues();
            });
        });
    }

    static String maskedKey(String tail) {
        return MASK + tail;
    }

    private void editInstructions() {
        this.textDialog.editMultiLine(this.strings.instructionsTitle(),
                this.strings.instructionsSummary() + " " + this.strings.instructionsMessage(),
                this.strings.instructionsHint(), this.settings.customInstructions(),
                ProviderSettings.MAX_CUSTOM_INSTRUCTIONS_CHARS, (text) -> {
                    if (!this.settings.setCustomInstructions(text)) {
                        toast(this.strings.instructionsFailed());
                    }
                    showValues();
                    this.instructionsSetting.changed();
                });
    }

    private void editSystemPrompt() {
        String defaultPrompt = Conversation.defaultSystemPrompt(Conversation.replyLanguage());
        String saved = this.settings.systemPrompt();
        this.textDialog.editResettable(this.strings.systemPromptTitle(), this.strings.systemPromptMessage(),
                saved.isEmpty() ? defaultPrompt : saved, ProviderSettings.MAX_SYSTEM_PROMPT_CHARS,
                (text) -> saveSystemPrompt(text.trim().equals(defaultPrompt) ? "" : text),
                saved.isEmpty() ? null : () -> saveSystemPrompt(""));
    }

    private void saveSystemPrompt(String text) {
        if (!this.settings.setSystemPrompt(text)) {
            toast(this.strings.systemPromptFailed());
        }
        showValues();
        this.systemPromptSetting.changed();
    }

    private void openQuickPrompts() {
        this.screen
            .openPage(new QuickPromptsPage(this.screen, this.strings, this.settings, this.textDialog, this::showValues)
                .create());
    }

    private void showRequestLog() {
        this.screen.openPage(new RequestLogPage(this.screen, this.strings, this.backend.requestLog(),
                ProviderEndpoint.host(this.settings.baseUrl()), this::showLogCount)
            .create());
    }

    private void showLogCount() {
        if (this.logSummary != null) {
            this.logSummary.setText(RequestLogPage.summary(this.strings, this.backend.requestLog().size()));
        }
    }

    private void confirmDeleteSaved() {
        if (this.backend.savedSummaries().size() == 0) {
            return;
        }
        Activity activity = this.screen.activity();
        AlertDialog confirmation = new AlertDialog.Builder(activity).setMessage(this.strings.savedDeleteConfirm())
            .setPositiveButton(this.strings.savedDelete(), (shown, which) -> {
                if (!this.backend.savedSummaries().clear()) {
                    toast(this.strings.savedDeleteFailed());
                }
                showSavedCount();
            })
            .setNegativeButton(this.strings.cancel(), null)
            .show();
        new PanelStyle(activity).styleDialog(confirmation, this.screen.style());
    }

    private void showSavedCount() {
        if (this.savedSummary != null) {
            this.savedSummary.setText(this.strings.savedCount(this.backend.savedSummaries().size()));
        }
    }

    private void testConnection() {
        new TestConnectionDialog(this.screen.activity(), this.screen.style(), this.strings, this.backend).show();
    }

    private void showValues() {
        String baseUrl = this.settings.baseUrl();
        String host = ProviderEndpoint.host(baseUrl);
        ProviderPreset preset = ProviderPreset.forBaseUrl(baseUrl);
        if (baseUrl.isEmpty()) {
            showValue(this.presetSummary, this.strings.notSet(), TextUtils.TruncateAt.END);
            showValue(this.baseUrlSummary, this.strings.notSet(), TextUtils.TruncateAt.END);
        } else {
            showValue(this.presetSummary, (preset != null) ? preset.label() : this.strings.custom(),
                    TextUtils.TruncateAt.END);
            if (host == null) {
                showSentence(this.baseUrlSummary, this.strings.baseUrlInvalid());
            } else {
                showValue(this.baseUrlSummary, baseUrl, TextUtils.TruncateAt.MIDDLE);
            }
        }
        String model = this.settings.model();
        showValue(this.modelSummary, model.isEmpty() ? this.strings.notSet() : model, TextUtils.TruncateAt.MIDDLE);
        showApiKey(host);
        showValue(this.systemPromptSummary,
                this.settings.systemPrompt().isEmpty() ? this.strings.systemPromptDefault() : this.strings.custom(),
                TextUtils.TruncateAt.END);
        String instructions = this.settings.customInstructions();
        showValue(this.instructionsSummary, instructions.isEmpty() ? this.strings.none() : firstLine(instructions),
                TextUtils.TruncateAt.END);
        showValue(this.quickPromptsSummary, QuickPromptsPage.summary(this.strings, this.settings.quickPrompts().size()),
                TextUtils.TruncateAt.END);
        showPageSummary();
    }

    private void showApiKey(String host) {
        if (host == null) {
            showSentence(this.apiKeySummary, this.strings.baseUrlFirst());
        } else if (!this.settings.hasApiKey()) {
            showValue(this.apiKeySummary, this.strings.notSet(), TextUtils.TruncateAt.END);
        } else if (this.keyUnreadable) {
            showSentence(this.apiKeySummary, this.strings.apiKeyUnreadableFor(host));
        } else {
            showValue(this.apiKeySummary, maskedKey(this.settings.keyTail()), TextUtils.TruncateAt.END);
        }
    }

    private void showPageSummary() {
        if (this.pageRowLabels != null) {
            String summary = pageSummary();
            this.pageRowLabels.describe(summary, summary);
        }
    }

    private String pageSummary() {
        if (!PatchSettings.summarizeMessagesWithAi()) {
            return this.strings.pageOff();
        }
        String baseUrl = this.settings.baseUrl();
        String host = ProviderEndpoint.host(baseUrl);
        String model = this.settings.model();
        if (host == null || model.isEmpty()) {
            return this.strings.pageNotSetUp();
        }
        ProviderPreset preset = ProviderPreset.forBaseUrl(baseUrl);
        return this.strings.pageOn(model, (preset != null) ? preset.label() : host);
    }

    private View privacyNote() {
        SettingsStyle style = this.screen.style();
        String text = this.strings.privacyNote();
        TextView note = style.text(text, SettingsStyle.BODY_SP, style.primaryText, null);
        note.setBackground(style.rounded(style.tonalContainer, NOTE_RADIUS_DP));
        note.setPadding(style.dp(NOTE_HORIZONTAL_PADDING_DP), style.dp(NOTE_VERTICAL_PADDING_DP),
                style.dp(NOTE_HORIZONTAL_PADDING_DP), style.dp(NOTE_VERTICAL_PADDING_DP));
        note.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        note.setFocusable(true);
        return note;
    }

    private static String firstLine(String text) {
        int lineEnd = text.indexOf('\n');
        return (lineEnd < 0) ? text : text.substring(0, lineEnd).trim();
    }

    private void toast(String text) {
        Toast.makeText(this.screen.activity(), text, Toast.LENGTH_SHORT).show();
    }

    private static void showValue(TextView summary, String value, TextUtils.TruncateAt truncation) {
        if (summary == null) {
            return;
        }
        summary.setSingleLine(true);
        summary.setEllipsize(truncation);
        summary.setText(value);
    }

    private static void showSentence(TextView summary, String sentence) {
        if (summary == null) {
            return;
        }
        summary.setSingleLine(false);
        summary.setMaxLines(SENTENCE_MAX_LINES);
        summary.setEllipsize(TextUtils.TruncateAt.END);
        summary.setText(sentence);
    }

    private static TextView summaryOf(View row, String summary) {
        TextView found = findText(row, summary);
        if (found == null) {
            Log.w(PatchSettings.LOG_TAG, "AI summary row description is missing");
        }
        return found;
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return (TextView) view;
        }
        if (!(view instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            TextView found = findText(group.getChildAt(index), text);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
