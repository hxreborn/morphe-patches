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

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.text.TextUtils;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.viber.PatchSettings;
import app.hxreborn.extension.viber.chatbackup.BackupFolderUsage;
import app.hxreborn.extension.viber.folders.StartFolder;
import app.hxreborn.extension.viber.header.HeaderLogo;
import app.hxreborn.extension.viber.header.HeaderTitle;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private SettingsStyle style;

    private SettingsRows rows;

    private BusinessChatSelection businessChatSelection;

    @Override
    protected int settingsTheme() {
        return SettingsStyle.theme();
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
        window.setNavigationBarColor((Build.VERSION.SDK_INT < Build.VERSION_CODES.O && !this.style.dark) ? Color.BLACK
                : this.style.screenBackground);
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
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        for (PatchSetting setting : PatchSetting.values()) {
            if (setting.isApplied()) {
                addSetting(cards, setting);
            }
        }
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    private void addSetting(SectionCards<SettingSection> cards, PatchSetting setting) {
        LinearLayout card = cards.card(setting.section);
        switch (setting) {
            case KEEP_EDIT_HISTORY:
                this.rows.searchablePageRow(card, setting.id, setting.iconName(),
                        MenuStrings.text(this, "hx_viber_edit_history_title", "Edit history"), MenuStrings.text(this,
                                "hx_viber_edit_history_summary", "Exports, imports or clears saved versions"),
                        () -> openEditHistory(this));
                break;
            case CHAT_BACKUP_TO_FILE:
                this.rows.searchablePageRow(card, setting.id, setting.iconName(),
                        MenuStrings.text(this, "hx_viber_chat_backups_title", "Chat backups"),
                        MenuStrings.text(this, "hx_viber_chat_backups_summary",
                                "Back up and restore chats, scheduled backups"),
                        () -> new ChatBackupsPage(this, this.style, this.rows).open());
                break;
            case EXPORT_CONTACT_PHOTOS:
                this.rows.actionRow(card, setting.id, setting.iconName(), setting.title(this),
                        setting.description(this), () -> exportContactPhotos(this));
                break;
            case HIDE_NAVIGATION_BUTTONS:
                String hiddenTabs = hiddenTabLabels();
                this.rows.choiceRow(card, setting.iconName(), setting.title(this),
                        hiddenTabs.isEmpty() ? setting.description(this) : hiddenTabs,
                        setting(setting.id, setting.restartPolicy(), PatchSettings::hiddenTabs),
                        (change) -> showHiddenTabSelection(setting, change));
                break;
            case START_FOLDER:
                TextView startFolder = this.rows.choiceRow(card, setting.iconName(), setting.title(this),
                        setting.description(this), startFolderTitle(),
                        setting(PatchSettings.START_FOLDER, setting.restartPolicy(), PatchSettings::startFolder),
                        (change) -> showStartFolderSelection(setting, change));
                this.rows.showAsDefault(startFolder, PatchSettings.startFolder().isEmpty());
                break;
            case CHANGE_HEADER:
                HeaderLogo logo = PatchSettings.headerLogo();
                TextView header = this.rows.choiceRow(card, setting.iconName(), setting.title(this),
                        MenuStrings.text(this, "hx_patch_summary_change_header", "Changes the logo in the top bar"),
                        logo.label(this),
                        setting(PatchSettings.HEADER_LOGO, setting.restartPolicy(), PatchSettings::headerLogo),
                        (change) -> showHeaderSelection(setting, change));
                this.rows.showAsDefault(header, logo == HeaderLogo.VIBER);
                break;
            case FLOATING_NAVIGATION_BAR:
                View floatingBar = cards.addSwitch(setting.section, setting);
                addNavigationBarRow(this, card, floatingBar);
                break;
            case FILTER_BUSINESS_CHATS:
                View filter = cards.addSwitch(setting.section, setting);
                int selected = PatchSettings.selectedBusinessChats().size();
                this.rows.choiceRow(card, "hx_viber_ic_select_business_chats",
                        MenuStrings.text(this, "hx_viber_business_chats", "Business chats"),
                        MenuStrings.text(this, "hx_viber_business_chats_summary",
                                "Choose chats to filter after reading"),
                        (selected > 0) ? NumberFormat.getIntegerInstance().format(selected) : "",
                        setting(PatchSettings.SELECTED_BUSINESS_CHATS, RestartPolicy.REQUIRED,
                                PatchSettings::selectedBusinessChats),
                        (change) -> this.businessChatSelection.show(() -> applyChoice(change)));
                this.rows.requires(SettingsRows.lastRow(card), filter);
                break;
            default:
                cards.addSwitch(setting.section, setting);
                break;
        }
    }

    private void applyChoice(RestartSetting change) {
        refreshContent();
        change.changed();
    }

    private String startFolderTitle() {
        List<Object> folders = StartFolder.folders();
        return folders.isEmpty() ? ""
                : StartFolder.folderTitle(folders.get(StartFolder.savedFolderIndexOrAll()), getResources());
    }

    private String hiddenTabLabels() {
        List<String> labels = new ArrayList<>();
        for (HomeTab tab : PatchSettings.offeredTabs()) {
            if (PatchSettings.hiddenTabs().contains(tab)) {
                labels.add(tab.label(this));
            }
        }
        return TextUtils.join(", ", labels);
    }

    static void chooseBackupFolder(Activity activity, Runnable chosen) {
    }

    private static void addNavigationBarRow(PatchesMenuScreen menu, LinearLayout card, View floatingBarSwitch) {
    }

    private static void exportContactPhotos(Activity activity) {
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
                applyChoice(change);
            })
            .setNegativeButton(MenuStrings.text(this, "hx_menu_cancel", "Cancel"), null));
    }

    private void showHeaderSelection(PatchSetting setting, RestartSetting change) {
        HeaderLogo[] logos = HeaderLogo.values();
        CharSequence[] previews = new CharSequence[logos.length];
        for (int index = 0; index < logos.length; index++) {
            previews[index] = HeaderTitle.create(this, logos[index], logos[index].label(this), this.style.primaryText);
        }
        showDialog(new AlertDialog.Builder(this, dialogTheme()).setTitle(setting.title(this))
            .setSingleChoiceItems(previews, PatchSettings.headerLogo().ordinal(), (dialog, index) -> {
                PatchSettings.setHeaderLogo(logos[index]);
                dialog.dismiss();
                applyChoice(change);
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
                applyChoice(change);
            })
            .setNegativeButton(MenuStrings.text(this, "hx_menu_cancel", "Cancel"), null));
    }

    @Override
    protected android.content.SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, MODE_PRIVATE);
    }

    @Override
    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.show();
        this.style.styleDialog(dialog);
        return dialog;
    }

}
