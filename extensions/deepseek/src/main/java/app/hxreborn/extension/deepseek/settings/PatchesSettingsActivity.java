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

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    static final String OPEN_ACCOUNTS = "hx_open_accounts";

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String SECTION_PREFIX = "hx_deepseek_section_";

    private static final String ACCOUNTS_SECTION = "Accounts";

    private static final String PRIVACY_SECTION = "Privacy";

    private static final String ROOT_CHECKS_ICON = "hx_deepseek_ic_shield";

    private static final String TRACKING_ICON = "hx_deepseek_ic_visibility_off";

    private static final String TRAINING_ICON = "hx_deepseek_ic_training_off";

    private static final String APPEARANCE_SECTION = "Appearance";

    private static final String APPEARANCE_ICON = "hx_deepseek_ic_dark_mode";

    private static final String LOGIN_BUTTON_ICON = "hx_deepseek_ic_login_button";
    private static final String VOICE_SECTION = "Voice input";

    private static final String TEXT_WAVE_ICON = "hx_deepseek_ic_waves";

    private static final String UPDATES_SECTION = "Updates";

    private static final String UPDATES_ICON = "hx_deepseek_ic_update";

    private static final String STABILITY_SECTION = "Stability";

    private static final String STABILITY_ICON = "hx_deepseek_ic_pause_circle";

    private static final String REPLIES_SECTION = "Replies";

    private static final String MESSAGE_BOX_SECTION = "Message box";

    private static final String HOME_SECTION = "Home";

    private static final String STORAGE_SECTION = "Storage";

    private static final String MODELS_ICON = "hx_deepseek_ic_models";

    private static final String MODEL_SUGGESTIONS_ICON = "hx_deepseek_ic_chat_off";

    private static final String THINKING_CODE_ICON = "hx_deepseek_ic_code";

    private static final String STANDARD_GREETING_ICON = "hx_deepseek_ic_greeting";

    private static final String ATTACHMENT_SUGGESTIONS_ICON = "hx_deepseek_ic_attachment_off";
    private static final String AUTO_CONTINUE_ICON = "hx_deepseek_ic_continue";
    private static final String LONG_PASTE_ICON = "hx_deepseek_ic_text_file";
    private static final String COPY_MARKDOWN_ICON = "hx_deepseek_ic_copy_markdown";
    private static final String SWIPE_ICON = "hx_deepseek_ic_swipe";

    private static final String SWIPE_UP_ICON = "hx_deepseek_ic_swipe_up";

    private static final String MESSAGE_DETAILS_ICON = "hx_deepseek_ic_message_details";

    private static final String MESSAGE_LIMITS_ICON = "hx_deepseek_ic_message_limits";

    private static final String COPY_REASONING_ICON = "hx_deepseek_ic_copy_reasoning";

    private static final String SAVE_MARKDOWN_ICON = "hx_deepseek_ic_save_markdown";

    private static WeakReference<PatchesSettingsActivity> live = new WeakReference<>(null);

    private static final Map<String, SettingValue> pendingImportValues = new LinkedHashMap<>();

    private static final Map<String, String> pendingImportFailures = new LinkedHashMap<>();

    private final ConfirmationTouchGuard touchGuard = new ConfirmationTouchGuard();

    private SettingsStyle style;

    private SettingsRows rows;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
        live = new WeakReference<>(this);
        Map<String, SettingValue> values = new LinkedHashMap<>(pendingImportValues);
        Map<String, String> failures = new LinkedHashMap<>(pendingImportFailures);
        pendingImportValues.clear();
        pendingImportFailures.clear();
        for (Map.Entry<String, SettingValue> entry : values.entrySet()) {
            applyImport(entry.getKey(), entry.getValue(), null);
        }
        for (Map.Entry<String, String> entry : failures.entrySet()) {
            applyImport(entry.getKey(), null, entry.getValue());
        }
        if (savedInstanceState == null && getIntent().getBooleanExtra(OPEN_ACCOUNTS, false)) {
            openAccountsPage(this);
        }
    }

    @Override
    protected void onDestroy() {
        if (live.get() == this) {
            live.clear();
        }
        super.onDestroy();
    }

    public static PatchesSettingsActivity live() {
        PatchesSettingsActivity activity = live.get();
        return (activity != null && !activity.isFinishing() && !activity.isDestroyed()) ? activity : null;
    }

    public static void deliverImport(String key, SettingValue value, String failure) {
        discardImport(key);
        PatchesSettingsActivity activity = live();
        if (activity != null) {
            activity.applyImport(key, value, failure);
        } else if (failure != null) {
            pendingImportFailures.put(key, failure);
        } else {
            pendingImportValues.put(key, value);
        }
    }

    public static void discardImport(String key) {
        pendingImportValues.remove(key);
        pendingImportFailures.remove(key);
    }

    private void applyImport(String key, SettingValue value, String failure) {
        if (failure != null) {
            Toast.makeText(this, failure, Toast.LENGTH_SHORT).show();
            return;
        }
        setting(key, RestartPolicy.REQUIRED, value);
        refreshContent();
        confirmRestartIfPending();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (HostTheme.isDark(this) != this.style.dark) {
            recreate();
        }
    }

    @Override
    protected View createScreen() {
        int scrollY = shownScrollY();
        LinearLayout screen = (LinearLayout) super.createScreen();
        StatusStrip.attach(screen, this.style.screenBackground);
        restoreScroll(screen, scrollY);
        return screen;
    }

    @Override
    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        AlertDialog dialog = super.showDialog(builder);
        this.touchGuard.track(dialog);
        return dialog;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return this.touchGuard.consumes(event) || super.dispatchTouchEvent(event);
    }

    private int shownScrollY() {
        View content = findViewById(android.R.id.content);
        if (content instanceof ViewGroup root && root.getChildCount() > 0
                && root.getChildAt(0) instanceof LinearLayout screen && screen.getChildCount() > 1
                && screen.getChildAt(1) instanceof ScrollView scroll) {
            return scroll.getScrollY();
        }
        return 0;
    }

    private static void restoreScroll(LinearLayout screen, int scrollY) {
        if (scrollY == 0 || !(screen.getChildAt(1) instanceof ScrollView scroll)) {
            return;
        }
        scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top, int right, int bottom, int oldLeft, int oldTop,
                    int oldRight, int oldBottom) {
                if (scroll.getChildAt(0).getHeight() > 0) {
                    scroll.removeOnLayoutChangeListener(this);
                    scroll.scrollTo(0, scrollY);
                }
            }
        });
    }

    @Override
    protected View createContent() {
        LinearLayout column = MenuLayout.createColumn(this);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));

        LinearLayout accounts = this.rows.card();
        if (AppliedPatches.accountSwitcher()) {
            addAccountsRow(accounts, this);
        }
        LinearLayout replies = this.rows.card();
        if (AppliedPatches.copyReplyAsMarkdown()) {
            addSwitchRow(replies, COPY_MARKDOWN_ICON, PatchSettings.COPY_REPLY_AS_MARKDOWN,
                    AppliedPatches.copyReplyAsMarkdownName(), AppliedPatches.copyReplyAsMarkdownDescription(),
                    RestartPolicy.REQUIRED);
        }
        if (AppliedPatches.copyReplyReasoning()) {
            addSwitchRow(replies, COPY_REASONING_ICON, PatchSettings.COPY_REPLY_REASONING,
                    AppliedPatches.copyReplyReasoningName(), AppliedPatches.copyReplyReasoningDescription(),
                    RestartPolicy.REQUIRED);
        }
        if (AppliedPatches.messageDetails()) {
            addSwitchRow(replies, MESSAGE_DETAILS_ICON, PatchSettings.MESSAGE_DETAILS,
                    AppliedPatches.messageDetailsName(), AppliedPatches.messageDetailsDescription(),
                    RestartPolicy.REQUIRED);
        }
        if (AppliedPatches.saveChatAsMarkdown()) {
            addSwitchRow(replies, SAVE_MARKDOWN_ICON, PatchSettings.SAVE_CHAT_AS_MARKDOWN,
                    AppliedPatches.saveChatAsMarkdownName(), AppliedPatches.saveChatAsMarkdownDescription(),
                    RestartPolicy.REQUIRED);
        }
        if (AppliedPatches.thinkingCodeCopy()) {
            addSwitchRow(replies, THINKING_CODE_ICON, PatchSettings.THINKING_CODE_COPY,
                    AppliedPatches.thinkingCodeCopyName(), AppliedPatches.thinkingCodeCopyDescription(),
                    RestartPolicy.REQUIRED);
        }
        if (AppliedPatches.autoContinue()) {
            addSwitchRow(replies, AUTO_CONTINUE_ICON, PatchSettings.AUTO_CONTINUE, AppliedPatches.autoContinueName(),
                    AppliedPatches.autoContinueDescription(), RestartPolicy.LIVE);
        }
        if (AppliedPatches.backgroundReplies()) {
            addBackgroundRepliesRow(replies, this);
        }
        if (AppliedPatches.liftEditAndRegenerateLimits()) {
            addSwitchRow(replies, MESSAGE_LIMITS_ICON, PatchSettings.LIFT_EDIT_AND_REGENERATE_LIMITS,
                    AppliedPatches.liftEditAndRegenerateLimitsName(),
                    AppliedPatches.liftEditAndRegenerateLimitsDescription(), RestartPolicy.REQUIRED);
        }
        if (AppliedPatches.chatBehaviorOptions()) {
            addChatBehaviorRows(replies, this, this::refreshContent);
        }
        if (AppliedPatches.keywordRain()) {
            addKeywordRainRow(replies, this, this::refreshContent);
        }
        LinearLayout messageBox = this.rows.card();
        if (AppliedPatches.liftAttachmentLimits()) {
            addAttachmentRows(messageBox, this, this::refreshContent);
        }
        if (AppliedPatches.attachLongPastedText()) {
            addSwitchRow(messageBox, LONG_PASTE_ICON, PatchSettings.ATTACH_LONG_PASTED_TEXT,
                    AppliedPatches.attachLongPastedTextName(), AppliedPatches.attachLongPastedTextDescription(),
                    RestartPolicy.LIVE);
        }
        if (AppliedPatches.customInstructions()) {
            addCustomInstructionsRow(messageBox, this, this::refreshContent);
        }
        if (AppliedPatches.removeAttachmentPromptSuggestions()) {
            addSwitchRow(messageBox, ATTACHMENT_SUGGESTIONS_ICON, PatchSettings.REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS,
                    AppliedPatches.removeAttachmentPromptSuggestionsName(),
                    AppliedPatches.removeAttachmentPromptSuggestionsDescription(), RestartPolicy.LIVE);
        }
        if (AppliedPatches.removeModelSwitchSuggestions()) {
            addSwitchRow(messageBox, MODEL_SUGGESTIONS_ICON, PatchSettings.REMOVE_MODEL_SWITCH_SUGGESTIONS,
                    AppliedPatches.removeModelSwitchSuggestionsName(),
                    AppliedPatches.removeModelSwitchSuggestionsDescription(), RestartPolicy.LIVE);
        }
        if (AppliedPatches.showExpertAndVisionModels()) {
            addSwitchRow(messageBox, MODELS_ICON, PatchSettings.SHOW_EXPERT_AND_VISION_MODELS,
                    AppliedPatches.showExpertAndVisionModelsName(),
                    AppliedPatches.showExpertAndVisionModelsDescription(), RestartPolicy.REQUIRED);
        }
        LinearLayout home = this.rows.card();
        if (AppliedPatches.standardHomeGreeting()) {
            if (StandardGreetingOverride.isActive(AppliedPatches.customGreeting(),
                    PatchSettings.text(PatchSettings.CUSTOM_GREETING))) {
                this.rows.patchStates()
                    .report(AppliedPatches.standardHomeGreetingName(),
                            PatchSettings.isEnabled(PatchSettings.STANDARD_HOME_GREETING));
            } else {
                addSwitchRow(home, STANDARD_GREETING_ICON, PatchSettings.STANDARD_HOME_GREETING,
                        AppliedPatches.standardHomeGreetingName(), AppliedPatches.standardHomeGreetingDescription(),
                        RestartPolicy.REQUIRED);
            }
        }
        if (AppliedPatches.customGreeting()) {
            addCustomGreetingRow(home, this, this::refreshContent);
        }
        if (AppliedPatches.spinHomeWhale()) {
            addWhaleRows(home, this, this::refreshContent);
        }
        if (AppliedPatches.swipeToOpenSettings()) {
            addSwitchRow(home, SWIPE_ICON, PatchSettings.SWIPE_TO_SETTINGS, AppliedPatches.swipeToOpenSettingsName(),
                    AppliedPatches.swipeToOpenSettingsDescription(), RestartPolicy.LIVE);
        }
        if (AppliedPatches.swipeUpForNewChat()) {
            addSwitchRow(home, SWIPE_UP_ICON, PatchSettings.SWIPE_UP_FOR_NEW_CHAT,
                    AppliedPatches.swipeUpForNewChatName(), AppliedPatches.swipeUpForNewChatDescription(),
                    RestartPolicy.LIVE);
        }
        LinearLayout appearance = this.rows.card();
        if (AppliedPatches.amoledTheme()) {
            addSwitchRow(appearance, APPEARANCE_ICON, PatchSettings.AMOLED_THEME, AppliedPatches.amoledThemeName(),
                    AppliedPatches.amoledThemeDescription(), RestartPolicy.REQUIRED);
        }
        if (AppliedPatches.customAccentColor()) {
            addCustomAccentRow(appearance, this, this::refreshContent);
        }
        if (AppliedPatches.loginScreenPatchesButton()) {
            addSwitchRow(appearance, LOGIN_BUTTON_ICON, PatchSettings.LOGIN_SCREEN_BUTTON,
                    AppliedPatches.loginScreenPatchesButtonName(), AppliedPatches.loginScreenPatchesButtonDescription(),
                    RestartPolicy.LIVE);
        }
        if (AppliedPatches.customUserMessageColor()) {
            addUserBubbleColorRow(appearance, this, this::refreshContent);
        }
        if (AppliedPatches.chooseLauncherIcon()) {
            addLauncherIconRow(appearance, this, this::refreshContent);
        }
        if (AppliedPatches.chatWallpaper()) {
            addChatWallpaperRows(appearance, this, this::refreshContent);
        }
        if (AppliedPatches.customAssistantAvatar()) {
            addCustomAssistantAvatarRow(appearance, this, this::refreshContent);
        }
        if (AppliedPatches.animatedReplyTextWave()) {
            addSwitchRow(appearance, TEXT_WAVE_ICON, PatchSettings.TEXT_WAVE,
                    AppliedPatches.animatedReplyTextWaveName(), AppliedPatches.animatedReplyTextWaveDescription(),
                    RestartPolicy.REQUIRED);
            addWaveSpeedRow(appearance, this, this::refreshContent);
        }
        LinearLayout voice = this.rows.card();
        if (AppliedPatches.voiceRecordingTiming()) {
            addVoiceRows(voice, this, this::refreshContent);
        }
        LinearLayout privacy = this.rows.card();
        if (AppliedPatches.disableRootChecks()) {
            addSwitchRow(privacy, ROOT_CHECKS_ICON, PatchSettings.DISABLE_ROOT_CHECKS,
                    AppliedPatches.disableRootChecksName(), AppliedPatches.disableRootChecksDescription(),
                    RestartPolicy.REQUIRED);
        }
        if (AppliedPatches.disableTracking()) {
            addSwitchRow(privacy, TRACKING_ICON, PatchSettings.DISABLE_TRACKING, AppliedPatches.disableTrackingName(),
                    AppliedPatches.disableTrackingDescription(), RestartPolicy.REQUIRED);
        }
        if (AppliedPatches.keepChatsOutOfTraining()) {
            addSwitchRow(privacy, TRAINING_ICON, PatchSettings.KEEP_CHATS_OUT_OF_TRAINING,
                    AppliedPatches.keepChatsOutOfTrainingName(), AppliedPatches.keepChatsOutOfTrainingDescription(),
                    RestartPolicy.LIVE);
        }
        LinearLayout updates = this.rows.card();
        if (AppliedPatches.disableUpdatePrompts()) {
            addSwitchRow(updates, UPDATES_ICON, PatchSettings.DISABLE_UPDATE_PROMPTS,
                    AppliedPatches.disableUpdatePromptsName(), AppliedPatches.disableUpdatePromptsDescription(),
                    RestartPolicy.LIVE);
        }
        LinearLayout storage = this.rows.card();
        int actionOnlyRows = 0;
        if (AppliedPatches.chatStatistics()) {
            addChatStatisticsRow(storage, this);
            actionOnlyRows++;
        }
        if (AppliedPatches.exportChatBackup()) {
            addChatBackupRow(storage, this);
            actionOnlyRows++;
        }
        if (AppliedPatches.clearOldCachedImages()) {
            addCacheRow(storage, this, this::refreshContent);
        }
        LinearLayout stability = this.rows.card();
        if (AppliedPatches.pausePatchesAfterCrash()) {
            addSwitchRow(stability, STABILITY_ICON, PatchSettings.PAUSE_PATCHES_AFTER_CRASH,
                    AppliedPatches.pausePatchesAfterCrashName(), AppliedPatches.pausePatchesAfterCrashDescription(),
                    RestartPolicy.REQUIRED);
        }
        LinearLayout[] cards = { replies, messageBox, home, appearance, voice, privacy, storage, updates, stability };
        addSection(column, ACCOUNTS_SECTION, accounts);
        addSection(column, REPLIES_SECTION, replies);
        addSection(column, MESSAGE_BOX_SECTION, messageBox);
        addSection(column, HOME_SECTION, home);
        addSection(column, APPEARANCE_SECTION, appearance);
        addSection(column, VOICE_SECTION, voice);
        addSection(column, PRIVACY_SECTION, privacy);
        addSection(column, STORAGE_SECTION, storage);
        addSection(column, UPDATES_SECTION, updates);
        addSection(column, STABILITY_SECTION, stability);
        int shownRows = -actionOnlyRows;
        for (LinearLayout card : cards) {
            shownRows += card.getChildCount();
        }
        if (shownRows > 0) {
            column.addView(this.rows.resetButton(this::confirmReset));
        }

        this.rows.addAboutSection(column, aboutRows());
        return column;
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() > 0) {
            String sectionName = MenuStrings.resourceName(SECTION_PREFIX, title);
            column.addView(this.rows.sectionHeader(MenuStrings.text(this, sectionName, title)));
            column.addView(card);
        }
    }

    private void addSwitchRow(LinearLayout card, String icon, String key, String name, String description,
            RestartPolicy policy) {
        this.rows.savedPatchSwitchRow(card, icon, name, MenuStrings.patchDescription(this, name, description),
                PatchSettings.isEnabled(key), setting(key, policy, () -> PatchSettings.isEnabled(key)),
                (enabled) -> PatchSettings.setEnabled(key, enabled));
    }

    private static void addAccountsRow(LinearLayout card, PatchesMenuScreen menu) {
    }

    private static void openAccountsPage(PatchesMenuScreen menu) {
    }

    private static void addCustomGreetingRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addCacheRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addCustomAccentRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addChatBehaviorRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addVoiceRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addChatStatisticsRow(LinearLayout card, PatchesMenuScreen menu) {
    }

    private static void addBackgroundRepliesRow(LinearLayout card, PatchesMenuScreen menu) {
    }

    private static void addUserBubbleColorRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addLauncherIconRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static boolean restoreLauncherIcon(Context context) {
        return true;
    }

    private static void addWhaleRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addChatBackupRow(LinearLayout card, PatchesMenuScreen menu) {
    }

    private static void addChatWallpaperRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void removeChatWallpaperPicture(Activity activity) {
    }

    private static void addCustomAssistantAvatarRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void deleteAssistantAvatarPicture(Context context) {
    }

    private static void addWaveSpeedRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addAttachmentRows(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addKeywordRainRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    private static void addCustomInstructionsRow(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return Collections.singletonList(AppliedPatches.gmsCoreSupportName());
    }

    @Override
    protected void initializeSettings() {
        PatchSettings.initialize(this);
    }

    @Override
    protected SettingsStyle createStyle() {
        this.style = new SettingsStyle(this);
        return this.style;
    }

    @Override
    protected SettingsRows createRows(app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, this.style);
        return this.rows;
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Override
    protected boolean resetToDefaults() {
        boolean saved = PatchSettings.resetToDefaults();
        if (saved) {
            deleteAssistantAvatarPicture(this);
        }
        if (saved && AppliedPatches.chatWallpaper()) {
            removeChatWallpaperPicture(this);
        }
        boolean restored = !AppliedPatches.chooseLauncherIcon() || restoreLauncherIcon(this);
        return saved && restored;
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return MenuStrings.text(this, "hx_deepseek_restart_message", "%1$s must restart to apply the change",
                getApplicationInfo().loadLabel(getPackageManager()));
    }

}
