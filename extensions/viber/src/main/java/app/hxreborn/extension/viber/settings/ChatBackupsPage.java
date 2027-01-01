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

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.format.Formatter;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.viber.PatchSettings;
import app.hxreborn.extension.viber.chatbackup.AutoBackupResult;
import app.hxreborn.extension.viber.chatbackup.BackupFolderLabel;
import app.hxreborn.extension.viber.chatbackup.BackupFolderUsage;
import app.hxreborn.extension.viber.chatbackup.BackupInterval;
import app.hxreborn.extension.viber.chatbackup.BackupKeep;

final class ChatBackupsPage {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String BACKUP_ICON = "hx_viber_ic_export";

    private static final String RESTORE_ICON = "hx_viber_ic_import";

    private static final String FOLDER_ICON = "hx_viber_ic_start_folder";

    private static final String INTERVAL_ICON = "hx_viber_ic_auto_backup_interval";

    private static final String KEEP_ICON = "hx_viber_ic_chat_backup_to_file";

    private static final String LAST_ICON = "hx_viber_ic_keep_edit_history";

    private static final String BACK_UP_KEY = "back_up_chats";

    private static final String RESTORE_KEY = "restore_chats";

    private final PatchesSettingsActivity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final LinearLayout scheduled;

    private View scheduledNote;

    private BackupFolderUsage usage;

    ChatBackupsPage(PatchesSettingsActivity activity, SettingsStyle style, SettingsRows rows) {
        this.activity = activity;
        this.style = style;
        this.rows = rows;
        this.scheduled = rows.card();
    }

    void open() {
        View page = create();
        page.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                view.removeOnAttachStateChangeListener(this);
                readUsage();
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
            }
        });
        this.activity.openPage(page);
    }

    private void reload() {
        this.usage = null;
        fillScheduled();
        readUsage();
    }

    private void readUsage() {
        String tree = PatchSettings.autoBackupTree();
        if (tree.isEmpty() || PatchSettings.autoBackupHours() <= 0) {
            return;
        }
        Thread reader = new Thread(() -> {
            BackupFolderUsage read = PatchesSettingsActivity.backupFolderUsage(this.activity, tree);
            this.activity.runOnUiThread(() -> {
                if (this.activity.isFinishing() || !tree.equals(PatchSettings.autoBackupTree())) {
                    return;
                }
                this.usage = read;
                fillScheduled();
            });
        });
        reader.start();
    }

    private View create() {
        LinearLayout column = MenuLayout.createColumn(this.activity);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        LinearLayout manual = this.rows.card();
        this.rows.actionRow(manual, BACK_UP_KEY, BACKUP_ICON, text("hx_viber_chat_backup_title", "Back up chats"),
                text("hx_viber_chat_backup_summary", "Saves messages to a file you choose"),
                () -> PatchesSettingsActivity.backUpChats(this.activity));
        this.rows.actionRow(manual, RESTORE_KEY, RESTORE_ICON, text("hx_viber_chat_restore_title", "Restore chats"),
                text("hx_viber_chat_restore_summary", "Adds messages from a backup file"),
                () -> PatchesSettingsActivity.restoreChats(this.activity));
        column.addView(this.rows.sectionHeader(text("hx_viber_chat_backups_manual", "Manual")));
        column.addView(manual);
        column.addView(this.rows.sectionHeader(text("hx_viber_chat_backups_scheduled", "Scheduled")));
        column.addView(this.scheduled);
        this.scheduledNote = this.rows.footerNote(column,
                text("hx_viber_auto_backup_note", "Each backup is an unencrypted zip in Viber's local backup format"));
        fillScheduled();
        LargeTopAppBar appBar = this.style.largeTopAppBar(text("hx_viber_chat_backups_title", "Chat backups"),
                this.activity::closePage, null);
        ScrollView scroll = new ScrollView(this.activity);
        this.style.fadeScrollEdges(scroll);
        scroll.addView(appBar.wrapWithLargeTitle(column),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        appBar.collapseOnScroll(scroll);
        LinearLayout page = MenuLayout.createColumn(this.activity);
        page.setBackgroundColor(this.style.screenBackground);
        page.setOnApplyWindowInsetsListener(this.activity::applySystemBarInsets);
        page.addView(appBar.pinnedRow());
        MenuLayout.addWeightedContent(page, scroll);
        return page;
    }

    private void showScheduledNote() {
        this.scheduledNote.setVisibility((PatchSettings.autoBackupHours() > 0) ? View.VISIBLE : View.GONE);
    }

    private void fillScheduled() {
        this.scheduled.removeAllViews();
        int hours = PatchSettings.autoBackupHours();
        showScheduledNote();
        TextView interval = this.rows
            .choiceRow(this.scheduled, INTERVAL_ICON, text("hx_viber_auto_backup_interval_title", "Interval"),
                    text("hx_viber_auto_backup_interval_summary", "Saves chats this often while Viber is open"),
                    BackupInterval.of(hours).label(this.activity), this.activity
                        .setting(PatchSettings.AUTO_BACKUP_HOURS, RestartPolicy.LIVE, PatchSettings::autoBackupHours),
                    this::showIntervalSelection);
        this.rows.showAsDefault(interval, hours <= 0);
        if (hours <= 0) {
            return;
        }
        String folderName = BackupFolderLabel.of(this.activity, PatchSettings.autoBackupTree());
        TextView folder = this.rows.valueActionRow(this.scheduled, PatchSettings.AUTO_BACKUP_TREE, FOLDER_ICON,
                text("hx_viber_auto_backup_folder_title", "Folder"), folderSummary(folderName),
                () -> PatchesSettingsActivity.chooseBackupFolder(this.activity, this::reload));
        if (this.usage != null) {
            folder.setText(Formatter.formatShortFileSize(this.activity, this.usage.totalBytes()));
        }
        TextView keep = this.rows.choiceRow(this.scheduled, KEEP_ICON,
                text("hx_viber_auto_backup_keep_title", "Maximum backups"),
                text("hx_viber_auto_backup_keep_summary", "Deletes older scheduled backups past this limit"),
                BackupKeep.label(this.activity, PatchSettings.autoBackupKeep()), this.activity
                    .setting(PatchSettings.AUTO_BACKUP_KEEP, RestartPolicy.LIVE, PatchSettings::autoBackupKeep),
                this::showKeepSelection);
        this.rows.showAsDefault(keep, PatchSettings.autoBackupKeep() == BackupKeep.DEFAULT);
        this.rows.valueRow(this.scheduled, PatchSettings.AUTO_BACKUP_LAST_TIME, LAST_ICON,
                text("hx_viber_auto_backup_last_title", "Last backup"), lastBackupText());
    }

    private String folderSummary(String folderName) {
        if (this.usage == null) {
            return folderName;
        }
        return text("hx_viber_auto_backup_folder_saved", "%1$s, saved: %2$d", folderName, this.usage.count());
    }

    private String lastBackupText() {
        AutoBackupResult result = AutoBackupResult.of(PatchSettings.autoBackupLastResult());
        long time = PatchSettings.autoBackupLastTime();
        if (result == null || time <= 0) {
            return text("hx_viber_auto_backup_never", "Never");
        }
        String date = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(new Date(time));
        String text = result.label(this.activity) + ", " + date;
        if (result == AutoBackupResult.SAVED && this.usage != null && this.usage.newestBytes() > 0) {
            text += ", " + Formatter.formatShortFileSize(this.activity, this.usage.newestBytes());
        }
        return text;
    }

    private void showIntervalSelection(RestartSetting change) {
        BackupInterval[] intervals = BackupInterval.values();
        String[] labels = new String[intervals.length];
        for (int index = 0; index < intervals.length; index++) {
            labels[index] = intervals[index].label(this.activity);
        }
        showSingleChoice(text("hx_viber_auto_backup_interval_title", "Interval"), labels,
                BackupInterval.of(PatchSettings.autoBackupHours()).ordinal(), (dialog, index) -> {
                    PatchSettings.setAutoBackupHours(intervals[index].hours());
                    fillScheduled();
                    if (intervals[index].hours() > 0 && PatchSettings.autoBackupTree().isEmpty()) {
                        PatchesSettingsActivity.chooseBackupFolder(this.activity, this::reload);
                    } else {
                        readUsage();
                    }
                    change.changed();
                });
    }

    private void showKeepSelection(RestartSetting change) {
        List<Integer> choices = BackupKeep.choices();
        String[] labels = new String[choices.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = BackupKeep.label(this.activity, choices.get(index));
        }
        showSingleChoice(text("hx_viber_auto_backup_keep_title", "Maximum backups"), labels,
                Math.max(choices.indexOf(PatchSettings.autoBackupKeep()), 0), (dialog, index) -> {
                    PatchSettings.setAutoBackupKeep(choices.get(index));
                    fillScheduled();
                    change.changed();
                });
    }

    private void showSingleChoice(String title, String[] labels, int checked, DialogInterface.OnClickListener save) {
        this.activity.showDialog(new AlertDialog.Builder(this.activity, this.activity.dialogTheme()).setTitle(title)
            .setSingleChoiceItems(labels, checked, (dialog, index) -> {
                dialog.dismiss();
                save.onClick(dialog, index);
            })
            .setNegativeButton(text("hx_menu_cancel", "Cancel"), null));
    }

    private String text(String name, String english, Object... arguments) {
        return MenuStrings.text(this.activity, name, english, arguments);
    }

}
