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
package app.hxreborn.extension.localsend.settings;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.localsend.PatchSettings;
import app.hxreborn.extension.localsend.receive.ReceiveService;
import app.hxreborn.extension.localsend.receive.ReceiveTileService;
import app.hxreborn.extension.localsend.send.SendEntries;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String HOTSPOT_ACTIVITY = "app.hxreborn.extension.localsend.hotspot.HotspotActivity";

    private static final String NETWORK_ACTIVITY = "app.hxreborn.extension.localsend.network.NetworkAddressesActivity";

    private SettingsStyle style;

    private SettingsRows rows;

    @Override
    protected int settingsTheme() {
        return menuTheme();
    }

    private static int menuTheme() {
        return 0;
    }

    @Override
    protected View createContent() {
        LinearLayout column = MenuLayout.createColumn(this);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));

        LinearLayout receiving = this.rows.card();
        if (AppliedPatches.receiveInBackground()) {
            addReceiveInBackgroundRows(receiving);
        }
        if (AppliedPatches.receivedFilesNotification()) {
            addReceivedNotificationRow(receiving);
        }
        if (AppliedPatches.keepOpenFilePrompt()) {
            addKeepOpenFilePromptRow(receiving);
        }
        addSection(column, text("hx_localsend_menu_receiving", "Receiving"), receiving);

        LinearLayout sending = this.rows.card();
        if (AppliedPatches.sendTextAndClipboard()) {
            addSendRows(sending);
        }
        addSection(column, text("hx_localsend_menu_sending", "Sending"), sending);

        LinearLayout connecting = this.rows.card();
        if (AppliedPatches.hotspotQr() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            addHotspotRow(connecting);
        }
        if (AppliedPatches.networkAddresses()) {
            addNetworkAddressesRow(connecting);
        }
        addSection(column, text("hx_localsend_menu_connecting", "Connecting"), connecting);

        column.addView(this.rows.resetButton(this::confirmReset));

        this.rows.addAboutSection(column, aboutRows());
        return column;
    }

    private void addReceiveInBackgroundRows(LinearLayout card) {
        String name = AppliedPatches.receiveInBackgroundName();
        boolean enabled = PatchSettings.receiveInBackground(this);
        this.rows.patchSwitchRow(card, "hx_localsend_ic_receive", name,
                MenuStrings.patchDescription(this, name,
                        "Adds a quick settings tile that receives files with the screen off. "
                                + "A notification shows the stop time plus Stop now and Add 10 min."),
                enabled, setting(PatchSettings.RECEIVE_IN_BACKGROUND, RestartPolicy.LIVE,
                        () -> PatchSettings.receiveInBackground(this)),
                this::setReceiveInBackground);
        if (!enabled) {
            return;
        }
        int minutes = PatchSettings.sessionMinutes(this);
        this.rows.choiceRow(card, "hx_localsend_ic_timer", text("hx_localsend_menu_receive_time", "Receive time"),
                text("hx_localsend_menu_receive_time_summary", "How long one tap on the tile keeps receiving."),
                minutesLabel(minutes),
                setting(PatchSettings.SESSION_MINUTES, RestartPolicy.LIVE, () -> PatchSettings.sessionMinutes(this)),
                this::chooseSessionLength);
    }

    private void addReceivedNotificationRow(LinearLayout card) {
        String name = AppliedPatches.receivedFilesNotificationName();
        this.rows.patchSwitchRow(card, "hx_localsend_ic_notification", name,
                MenuStrings.patchDescription(this, name,
                        "Shows a notification when a file arrives while LocalSend is closed."),
                PatchSettings.receivedNotification(this),
                setting(PatchSettings.RECEIVED_NOTIFICATION, RestartPolicy.LIVE,
                        () -> PatchSettings.receivedNotification(this)),
                (enabled) -> PatchSettings.setEnabled(this, PatchSettings.RECEIVED_NOTIFICATION, enabled));
    }

    private void addKeepOpenFilePromptRow(LinearLayout card) {
        String name = AppliedPatches.keepOpenFilePromptName();
        this.rows.patchSwitchRow(card, "hx_localsend_ic_pin", name,
                MenuStrings.patchDescription(this, name,
                        "Keeps the Open file prompt on screen after a Quick Save until you close it."),
                PatchSettings.keepOpenFilePrompt(this),
                setting(PatchSettings.KEEP_OPEN_FILE_PROMPT, RestartPolicy.LIVE,
                        () -> PatchSettings.keepOpenFilePrompt(this)),
                (enabled) -> PatchSettings.setKeepOpenFilePrompt(this, enabled));
    }

    private void addSendRows(LinearLayout card) {
        this.rows.switchRow(card, "hx_localsend_ic_text",
                text("hx_localsend_menu_selection_entry", "Selection menu entry"),
                text("hx_localsend_menu_selection_entry_description",
                        "Adds Send with LocalSend to the text selection menu."),
                PatchSettings.sendSelectionEntry(this), setting(PatchSettings.SEND_SELECTION_ENTRY, RestartPolicy.LIVE,
                        () -> PatchSettings.sendSelectionEntry(this)),
                this::setSelectionEntry);
        this.rows.switchRow(card, "hx_localsend_ic_clipboard",
                text("hx_localsend_menu_clipboard_shortcut", "Clipboard shortcut"),
                text("hx_localsend_menu_clipboard_shortcut_description",
                        "Lets the Send clipboard shortcut on the app icon send what you copied."),
                PatchSettings.sendClipboardShortcut(this),
                setting(PatchSettings.SEND_CLIPBOARD_SHORTCUT, RestartPolicy.LIVE,
                        () -> PatchSettings.sendClipboardShortcut(this)),
                (enabled) -> PatchSettings.setEnabled(this, PatchSettings.SEND_CLIPBOARD_SHORTCUT, enabled));
    }

    private void addNetworkAddressesRow(LinearLayout card) {
        this.rows.pageRow(card, "hx_localsend_ic_network",
                text("hx_localsend_menu_network", "Show all network addresses"),
                text("hx_localsend_menu_network_description",
                        "Shows this device's addresses with their port and network names."),
                () -> startActivity(new Intent().setClassName(this, NETWORK_ACTIVITY)));
    }

    private void addHotspotRow(LinearLayout card) {
        this.rows.pageRow(card, "hx_localsend_ic_hotspot",
                text("hx_localsend_menu_hotspot", "Share over hotspot"),
                text("hx_localsend_menu_hotspot_description",
                        "Starts a hotspot and shows a code the other device scans to join."),
                () -> startActivity(new Intent().setClassName(this, HOTSPOT_ACTIVITY)));
    }

    private void setReceiveInBackground(boolean enabled) {
        PatchSettings.setEnabled(this, PatchSettings.RECEIVE_IN_BACKGROUND, enabled);
        if (!enabled && ReceiveService.isRunning()) {
            ReceiveService.stop(this);
        }
        ReceiveTileService.refresh();
        refreshContent();
    }

    private void setSelectionEntry(boolean enabled) {
        PatchSettings.setEnabled(this, PatchSettings.SEND_SELECTION_ENTRY, enabled);
        SendEntries.syncSelectionEntry(this);
    }

    private void chooseSessionLength(RestartSetting setting) {
        List<Integer> choices = PatchSettings.sessionMinutesChoices();
        String[] labels = new String[choices.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = minutesLabel(choices.get(index));
        }
        AlertDialog.Builder dialog = new AlertDialog.Builder(this, this.style.dialogTheme())
            .setTitle(text("hx_localsend_menu_receive_time", "Receive time"))
            .setSingleChoiceItems(labels, choices.indexOf(PatchSettings.sessionMinutes(this)), (picker, which) -> {
                PatchSettings.setSessionMinutes(this, choices.get(which));
                setting.changed();
                picker.dismiss();
                refreshContent();
            })
            .setNegativeButton(MenuStrings.text(this, "hx_menu_cancel", "Cancel"), null);
        showDialog(dialog);
    }

    private String minutesLabel(int minutes) {
        return MenuStrings.text(this, "hx_localsend_menu_minutes", "%1$d min", minutes);
    }

    private String text(String name, String english) {
        return MenuStrings.text(this, name, english);
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows.sectionHeader(title));
        column.addView(card);
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return Arrays.asList(AppliedPatches.sendTextAndClipboardName(), AppliedPatches.patchesRowName(),
                AppliedPatches.hotspotQrName(), AppliedPatches.filePickingName(),
                AppliedPatches.replaceExistingFilesName(), AppliedPatches.keepScreenOnName(),
                AppliedPatches.networkAddressesName(), AppliedPatches.fullIpAddressName());
    }

    @Override
    protected void initializeSettings() {
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsStyle createStyle() {
        this.style = new SettingsStyle(this);
        return this.style;
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsRows createRows(
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, this.style);
        return this.rows;
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Override
    protected boolean resetToDefaults() {
        boolean saved = PatchSettings.resetToDefaults(this);
        if (AppliedPatches.sendTextAndClipboard()) {
            SendEntries.syncSelectionEntry(this);
        }
        if (AppliedPatches.receiveInBackground()) {
            ReceiveTileService.refresh();
        }
        return saved;
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change.";
    }

}
