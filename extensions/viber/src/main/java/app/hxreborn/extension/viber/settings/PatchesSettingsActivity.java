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
package app.hxreborn.extension.viber.settings;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.glass.NavigationBarPage;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.viber.PatchSettings;
import app.hxreborn.extension.viber.chatbackup.BackupFolderUsage;
import app.hxreborn.extension.viber.folders.StartFolder;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String NAVIGATION_BAR_ICON = "hx_viber_ic_tune";

    private static final String SECTION_PREFIX = "hx_viber_section_";

    private SettingsStyle style;

    private SettingsRows rows;

    private BusinessChatSelection businessChatSelection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createScreen());
    }

    @Override
    protected int settingsTheme() {
        return SettingsStyle.theme();
    }

    @Override
    protected boolean showScreenOnCreate() {
        return false;
    }

    @Override
    protected void initializeSettings() {
        PatchSettings.initialize(this);
        this.businessChatSelection = new BusinessChatSelection(this);
    }

    @Override
    protected SettingsStyle createStyle() {
        this.style = new SettingsStyle(this);
        return this.style;
    }

    @Override
    protected SettingsRows createRows(app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, (SettingsStyle) style);
        return this.rows;
    }

    @Override
    protected boolean resetToDefaults() {
        return PatchSettings.resetToDefaults();
    }

    @Override
    protected String restartMessage() {
        return MenuStrings.text(this, "hx_viber_restart_message", "Viber must restart to apply the change");
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @SuppressLint("InlinedApi")
    @SuppressWarnings("deprecation")
    @Override
    protected void styleSystemBars(Window window) {
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        window.getDecorView()
            .setSystemUiVisibility(this.style.dark ? 0
                    : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    @SuppressWarnings("deprecation")
    @Override
    protected WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));

        String section = null;
        for (PatchSetting setting : PatchSetting.values()) {
            if (setting.applied() && !setting.section.equals(section)) {
                section = setting.section;
                LinearLayout card = this.rows.card();
                addSectionSettings(card, section);
                addSection(column, section, card);
            }
        }
        column.addView(this.rows.resetButton(this::confirmReset));
        this.rows.addAboutSection(column, aboutRows());
        return column;
    }

    private void addSectionSettings(LinearLayout card, String section) {
        for (PatchSetting setting : PatchSetting.values()) {
            if (setting.applied() && setting.section.equals(section)) {
                addSetting(card, setting);
            }
        }
    }

    private void addSetting(LinearLayout card, PatchSetting setting) {
        if (setting == PatchSetting.KEEP_EDIT_HISTORY) {
            this.rows.pageRow(card, setting.icon(),
                    MenuStrings.text(this, "hx_viber_edit_history_title", "Edit history"), MenuStrings.text(this,
                            "hx_viber_edit_history_summary", "Exports, imports or clears saved versions"),
                    () -> openEditHistory(this));
            return;
        }
        if (setting == PatchSetting.CHAT_BACKUP_TO_FILE) {
            this.rows.pageRow(card, setting.icon(),
                    MenuStrings.text(this, "hx_viber_chat_backups_title", "Chat backups"),
                    MenuStrings.text(this, "hx_viber_chat_backups_summary",
                            "Back up and restore chats, scheduled backups"),
                    () -> new ChatBackupsPage(this, this.style, this.rows).open());
            return;
        }
        if (setting == PatchSetting.HIDE_NAVIGATION_BUTTONS) {
            this.rows.choiceRow(card, setting.icon(), setting.title(this), setting.description(this),
                    setting(setting.key, setting.restartPolicy, PatchSettings::hiddenTabs),
                    (change) -> showHiddenTabSelection(setting, change));
            return;
        }
        if (setting.choice) {
            this.rows.choiceRow(card, setting.icon(), setting.title(this), setting.description(this),
                    setting(PatchSettings.START_FOLDER, setting.restartPolicy, PatchSettings::startFolder),
                    (change) -> showStartFolderSelection(setting, change));
            return;
        }
        this.rows.patchSwitchRow(card, setting.icon(), setting.title(), setting.description(this),
                PatchSettings.isEnabled(setting.key), setting(PatchSettings.DISABLED_KEY_PREFIX + setting.key,
                        setting.restartPolicy, () -> PatchSettings.isEnabled(setting.key)),
                (enabled) -> {
                    PatchSettings.setEnabled(setting.key, enabled);
                    if (setting == PatchSetting.FLOATING_NAVIGATION_BAR) {
                        refreshSection(card, setting);
                    }
                });
        if (setting == PatchSetting.FLOATING_NAVIGATION_BAR && PatchSettings.isEnabled(setting.key)) {
            this.rows.pageRow(card, NAVIGATION_BAR_ICON,
                    MenuStrings.text(this, "hx_navbar_title", NavigationBarPage.TITLE),
                    MenuStrings.text(this, "hx_navbar_summary_styles", NavigationBarPage.STYLES_SUMMARY),
                    () -> openNavigationBar(this, this.style, this.rows));
        }
        if (setting == PatchSetting.FILTER_BUSINESS_CHATS) {
            this.rows.choiceRow(card, "hx_viber_ic_select_business_chats",
                    MenuStrings.text(this, "hx_viber_business_chats", "Business chats"),
                    MenuStrings.text(this, "hx_viber_business_chats_summary", "Choose chats to filter after reading"),
                    setting(PatchSettings.SELECTED_BUSINESS_CHATS, RestartPolicy.REQUIRED,
                            PatchSettings::selectedBusinessChats),
                    this.businessChatSelection::show);
        }
    }

    private void refreshSection(LinearLayout card, PatchSetting setting) {
        card.removeAllViews();
        addSectionSettings(card, setting.section);
    }

    static void chooseBackupFolder(Activity activity, Runnable chosen) {
    }

    private static void openNavigationBar(PatchesSettingsActivityBase menu,
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style,
            app.hxreborn.extension.shared.patchesmenu.SettingsRows rows) {
    }

    private static void openEditHistory(PatchesSettingsActivityBase menu) {
    }

    static BackupFolderUsage backupFolderUsage(Context context, String tree) {
        return null;
    }

    static void backUpChats(Activity activity) {
    }

    static void restoreChats(Activity activity) {
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    @SuppressWarnings("DataFlowIssue")
    private void showStartFolderSelection(PatchSetting setting, RestartSetting change) {
        List<Object> choices = StartFolder.folders();
        if (choices.isEmpty()) {
            showDialog(new AlertDialog.Builder(this, dialogTheme()).setTitle(setting.title(this))
                .setMessage(MenuStrings.text(this, "hx_viber_start_folder_empty",
                        "Open Chats to load folders, then try again"))
                .setPositiveButton(MenuStrings.text(this, "hx_menu_ok", "OK"), null));
            return;
        }
        String[] names = new String[choices.size()];
        for (int index = 0; index < choices.size(); index++) {
            names[index] = StartFolder.folderTitle(choices.get(index), getResources());
        }
        showDialog(new AlertDialog.Builder(this, dialogTheme()).setTitle(setting.title(this))
            .setSingleChoiceItems(names, StartFolder.savedFolderIndexOrAll(), (dialog, index) -> {
                String folderId = StartFolder.folderId(choices.get(index));
                PatchSettings.setStartFolder(folderId);
                dialog.dismiss();
                change.changed();
            })
            .setNegativeButton(MenuStrings.text(this, "hx_menu_cancel", "Cancel"), null));
    }

    private void showHiddenTabSelection(PatchSetting setting, RestartSetting change) {
        List<HomeTab> tabs = PatchSettings.offeredTabs();
        Set<HomeTab> saved = PatchSettings.hiddenTabs();
        Set<HomeTab> hidden = EnumSet.copyOf(saved);
        String[] labels = new String[tabs.size()];
        boolean[] checked = new boolean[tabs.size()];
        for (int index = 0; index < tabs.size(); index++) {
            labels[index] = tabs.get(index).label(this);
            checked[index] = saved.contains(tabs.get(index));
        }
        showDialog(new AlertDialog.Builder(this, dialogTheme()).setTitle(setting.title(this))
            .setMultiChoiceItems(labels, checked, (dialog, index, enabled) -> {
                if (enabled) {
                    hidden.add(tabs.get(index));
                } else {
                    hidden.remove(tabs.get(index));
                }
            })
            .setPositiveButton(MenuStrings.text(this, "hx_menu_save", "Save"), (dialog, which) -> {
                if (hidden.equals(saved)) {
                    return;
                }
                PatchSettings.setHiddenTabs(hidden);
                change.changed();
            })
            .setNegativeButton(MenuStrings.text(this, "hx_menu_cancel", "Cancel"), null));
    }

    @Override
    protected android.content.SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, MODE_PRIVATE);
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows
            .sectionHeader(MenuStrings.text(this, MenuStrings.resourceName(SECTION_PREFIX, title), title)));
        column.addView(card);
    }

    @Override
    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setAllCaps(false);
        Button negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (negative != null) {
            negative.setAllCaps(false);
        }
        return dialog;
    }

}
