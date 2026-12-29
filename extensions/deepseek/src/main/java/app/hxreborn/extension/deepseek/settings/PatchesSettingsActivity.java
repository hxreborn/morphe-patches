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
import android.widget.LinearLayout;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    public static final String ACCOUNTS_PAGE_TAG = "hx_accounts_page";

    public static final String OPEN_LOCAL_API = "hx_open_local_api";

    static final String OPEN_ACCOUNTS = "hx_open_accounts";

    private static WeakReference<PatchesSettingsActivity> live = new WeakReference<>(null);

    private static final Map<String, SettingValue> pendingImportValues = new LinkedHashMap<>();

    private static final Map<String, String> pendingImportFailures = new LinkedHashMap<>();

    private final ConfirmationTouchGuard touchGuard = new ConfirmationTouchGuard();

    private SettingsStyle style;

    private SettingsRows rows;

    private Configuration builtConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.builtConfiguration = new Configuration(getResources().getConfiguration());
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
        if (savedInstanceState == null && getIntent().getBooleanExtra(OPEN_LOCAL_API, false)) {
            openLocalApiPage(this);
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
        refreshUnlessAccountsOpen();
        confirmRestartIfPending();
    }

    private void refreshUnlessAccountsOpen() {
        View content = findViewById(android.R.id.content);
        View accounts = content.findViewWithTag(ACCOUNTS_PAGE_TAG);
        if (accounts == null) {
            refreshContent();
            return;
        }
        accounts.addOnAttachStateChangeListener(new DeferredRefresh(() -> {
            if (live() == this) {
                refreshContent();
            }
        }));
    }

    static boolean isResized(Configuration built, Configuration next) {
        return built.fontScale != next.fontScale || built.densityDpi != next.densityDpi;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (HostTheme.isDark(this) != this.style.dark || isResized(this.builtConfiguration, newConfig)) {
            recreate();
        }
    }

    @Override
    protected View createScreen() {
        LinearLayout screen = (LinearLayout) super.createScreen();
        StatusStrip.attach(screen, this.style.screenBackground);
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

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        LinearLayout accounts = cards.card(SettingSection.ACCOUNTS);
        int actionOnlyRows = 0;
        if (AppliedPatches.isApplied(AppliedPatches.ACCOUNT_SWITCHER)) {
            addAccountsRow(accounts, this);
            actionOnlyRows++;
        }
        if (AppliedPatches.isApplied(AppliedPatches.LOCAL_API)) {
            addLocalApiRow(accounts, this);
        }
        LinearLayout replies = cards.card(SettingSection.REPLIES);
        addSwitches(cards, SwitchSetting.COPY_REPLY_AS_MARKDOWN, SwitchSetting.COPY_REPLY_REASONING,
                SwitchSetting.MESSAGE_DETAILS, SwitchSetting.SAVE_CHAT_AS_MARKDOWN, SwitchSetting.CONTINUE_IN_NEW_CHAT,
                SwitchSetting.THINKING_CODE_COPY, SwitchSetting.AUTO_CONTINUE);
        if (AppliedPatches.isApplied(AppliedPatches.BACKGROUND_REPLIES)) {
            addBackgroundRepliesRow(replies, this);
        }
        addSwitches(cards, SwitchSetting.LIFT_EDIT_AND_REGENERATE_LIMITS);
        if (AppliedPatches.isApplied(AppliedPatches.CHAT_BEHAVIOR_OPTIONS)) {
            addChatBehaviorRows(replies, this, this::refreshContent);
        }
        if (AppliedPatches.isApplied(AppliedPatches.KEYWORD_RAIN)) {
            addKeywordRainRow(replies, this, this::refreshContent);
        }
        LinearLayout messageBox = cards.card(SettingSection.MESSAGE_BOX);
        if (AppliedPatches.isApplied(AppliedPatches.LIFT_ATTACHMENT_LIMITS)) {
            addAttachmentRows(messageBox, this, this::refreshContent);
        }
        addSwitches(cards, SwitchSetting.ATTACH_LONG_PASTED_TEXT);
        if (AppliedPatches.isApplied(AppliedPatches.CUSTOM_INSTRUCTIONS)) {
            addCustomInstructionsRow(messageBox, this, this::refreshContent);
        }
        addSwitches(cards, SwitchSetting.REMOVE_ATTACHMENT_PROMPT_SUGGESTIONS,
                SwitchSetting.REMOVE_MODEL_SWITCH_SUGGESTIONS, SwitchSetting.SHOW_EXPERT_AND_VISION_MODELS);
        LinearLayout home = cards.card(SettingSection.HOME);
        LinearLayout standardGreeting = cards.addSwitch(SettingSection.HOME, SwitchSetting.STANDARD_HOME_GREETING);
        if (standardGreeting != null && AppliedPatches.isApplied(AppliedPatches.CUSTOM_GREETING)) {
            this.rows.replacedBy(standardGreeting,
                    MenuStrings.patchName(this, AppliedPatches.name(AppliedPatches.CUSTOM_GREETING)),
                    StandardGreetingOverride.isActive(AppliedPatches.isApplied(AppliedPatches.CUSTOM_GREETING),
                            PatchSettings.text(PatchSettings.CUSTOM_GREETING)));
        }
        if (AppliedPatches.isApplied(AppliedPatches.CUSTOM_GREETING)) {
            addCustomGreetingRow(home, this, this::refreshContent);
        }
        if (AppliedPatches.isApplied(AppliedPatches.SPIN_HOME_WHALE)) {
            addWhaleRows(home, this, this::refreshContent);
        }
        addSwitches(cards, SwitchSetting.SWIPE_TO_OPEN_SETTINGS, SwitchSetting.SWIPE_UP_FOR_NEW_CHAT);
        LinearLayout appearance = cards.card(SettingSection.APPEARANCE);
        addSwitches(cards, SwitchSetting.AMOLED_THEME);
        if (AppliedPatches.isApplied(AppliedPatches.CUSTOM_ACCENT_COLOR)) {
            addCustomAccentRow(appearance, this, this::refreshContent);
        }
        addSwitches(cards, SwitchSetting.LOGIN_SCREEN_PATCHES_BUTTON);
        if (AppliedPatches.isApplied(AppliedPatches.CUSTOM_USER_MESSAGE_COLOR)) {
            addUserBubbleColorRow(appearance, this, this::refreshContent);
        }
        if (AppliedPatches.isApplied(AppliedPatches.CHOOSE_LAUNCHER_ICON)) {
            addLauncherIconRow(appearance, this, this::refreshContent);
        }
        if (AppliedPatches.isApplied(AppliedPatches.CHAT_WALLPAPER)) {
            addChatWallpaperRows(appearance, this, this::refreshContent);
        }
        if (AppliedPatches.isApplied(AppliedPatches.CUSTOM_ASSISTANT_AVATAR)) {
            addCustomAssistantAvatarRow(appearance, this, this::refreshContent);
        }
        LinearLayout textWave = cards.addSwitch(SettingSection.APPEARANCE, SwitchSetting.ANIMATED_REPLY_TEXT_WAVE);
        if (textWave != null) {
            addWaveSpeedRow(appearance, this, this::refreshContent);
            this.rows.requires(SettingsRows.lastRow(appearance), textWave);
        }
        if (AppliedPatches.isApplied(AppliedPatches.VOICE_RECORDING_TIMING)) {
            addVoiceRows(cards.card(SettingSection.VOICE_INPUT), this, this::refreshContent);
        }
        addSwitches(cards, SwitchSetting.DISABLE_ROOT_CHECKS, SwitchSetting.DISABLE_TRACKING,
                SwitchSetting.KEEP_CHATS_OUT_OF_TRAINING, SwitchSetting.DISABLE_UPDATE_PROMPTS);
        LinearLayout storage = cards.card(SettingSection.STORAGE);
        if (AppliedPatches.isApplied(AppliedPatches.CHAT_STATISTICS)) {
            addChatStatisticsRow(storage, this);
            actionOnlyRows++;
        }
        if (AppliedPatches.isApplied(AppliedPatches.EXPORT_CHAT_BACKUP)) {
            addChatBackupRow(storage, this);
            actionOnlyRows++;
        }
        if (AppliedPatches.isApplied(AppliedPatches.CLEAR_OLD_CACHED_IMAGES)) {
            addCacheRow(storage, this, this::refreshContent);
        }
        int resettableRows = -actionOnlyRows;
        for (SettingSection section : SettingSection.values()) {
            resettableRows += cards.card(section).getChildCount();
        }
        return createSectionedContent(cards.sections(), (resettableRows > 0) ? this::confirmReset : null);
    }

    private void addSwitches(SectionCards<SettingSection> cards, SwitchSetting... settings) {
        for (SwitchSetting setting : settings) {
            cards.addSwitch(setting.section, setting);
        }
    }

    private static void addAccountsRow(LinearLayout card, PatchesMenuScreen menu) {
    }

    private static void openAccountsPage(PatchesMenuScreen menu) {
    }

    private static void addLocalApiRow(LinearLayout card, PatchesMenuScreen menu) {
    }

    private static void openLocalApiPage(PatchesMenuScreen menu) {
    }

    private static void applyLocalApiSettings() {
    }

    static void selectLaunchScreen(Activity activity) {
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
        return Collections.singletonList(AppliedPatches.name(AppliedPatches.GMS_CORE_SUPPORT));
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
            selectLaunchScreen(this);
            deleteAssistantAvatarPicture(this);
        }
        if (saved && AppliedPatches.isApplied(AppliedPatches.CHAT_WALLPAPER)) {
            removeChatWallpaperPicture(this);
        }
        if (saved && AppliedPatches.isApplied(AppliedPatches.LOCAL_API)) {
            applyLocalApiSettings();
        }
        boolean restored = !AppliedPatches.isApplied(AppliedPatches.CHOOSE_LAUNCHER_ICON) || restoreLauncherIcon(this);
        return saved && restored;
    }

    @Override
    protected String resetAlsoDeletes() {
        return MenuStrings.text(this, "hx_deepseek_reset_also_deletes", "Also deletes your saved text and pictures");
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
