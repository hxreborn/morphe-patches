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
package app.hxreborn.extension.localsend.settings;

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
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final String HOTSPOT_ACTIVITY = "app.hxreborn.extension.localsend.hotspot.HotspotActivity";

    private static final String NETWORK_ACTIVITY = "app.hxreborn.extension.localsend.network.NetworkAddressesActivity";

    private SettingsStyle style;

    @Override
    protected int settingsTheme() {
        return menuTheme();
    }

    private static int menuTheme() {
        return 0;
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);

        LinearLayout receive = cards.addSwitch(SettingSection.RECEIVING, PatchToggle.RECEIVE_IN_BACKGROUND);
        if (receive != null) {
            addReceiveTimeRow(cards.card(SettingSection.RECEIVING), receive);
        }
        cards.addSwitch(SettingSection.RECEIVING, PatchToggle.RECEIVED_NOTIFICATION);
        cards.addSwitch(SettingSection.RECEIVING, PatchToggle.REPLACE_EXISTING_FILES);
        cards.addSwitch(SettingSection.RECEIVING, PatchToggle.KEEP_OPEN_FILE_PROMPT);
        cards.addSwitch(SettingSection.TRANSFERS, PatchToggle.KEEP_SCREEN_ON);

        if (AppliedPatches.isApplied(AppliedPatches.SEND_TEXT_AND_CLIPBOARD)) {
            addSendRows(cards.card(SettingSection.SENDING));
        }

        LinearLayout connecting = cards.card(SettingSection.CONNECTING);
        if (AppliedPatches.isApplied(AppliedPatches.HOTSPOT_QR) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            addHotspotRow(connecting);
        }
        if (AppliedPatches.isApplied(AppliedPatches.NETWORK_ADDRESSES)) {
            addNetworkAddressesRow(connecting);
        }

        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    private void addReceiveTimeRow(LinearLayout card, LinearLayout receive) {
        int minutes = PatchSettings.sessionMinutes(this);
        rows().choiceRow(card, "hx_localsend_ic_timer", text("hx_localsend_menu_receive_time", "Receive time"),
                text("hx_localsend_menu_receive_time_summary", "How long one tap on the tile keeps receiving"),
                minutesLabel(minutes),
                setting(PatchSettings.SESSION_MINUTES, RestartPolicy.LIVE, () -> PatchSettings.sessionMinutes(this)),
                this::chooseSessionLength);
        rows().requires(SettingsRows.lastRow(card), receive);
    }

    private void addSendRows(LinearLayout card) {
        rows().switchRow(card, "hx_localsend_ic_text",
                text("hx_localsend_menu_selection_entry", "Selection menu entry"),
                text("hx_localsend_menu_selection_entry_description",
                        "Adds Send with LocalSend to the text selection menu"),
                PatchSettings.sendSelectionEntry(this), setting(PatchSettings.SEND_SELECTION_ENTRY, RestartPolicy.LIVE,
                        () -> PatchSettings.sendSelectionEntry(this)),
                this::setSelectionEntry);
        rows().switchRow(card, "hx_localsend_ic_clipboard",
                text("hx_localsend_menu_clipboard_shortcut", "Clipboard shortcut"),
                text("hx_localsend_menu_clipboard_shortcut_description",
                        "Lets the Send clipboard shortcut on the app icon send what you copied"),
                PatchSettings.sendClipboardShortcut(this),
                setting(PatchSettings.SEND_CLIPBOARD_SHORTCUT, RestartPolicy.LIVE,
                        () -> PatchSettings.sendClipboardShortcut(this)),
                (enabled) -> PatchSettings.setEnabled(this, PatchSettings.SEND_CLIPBOARD_SHORTCUT, enabled));
    }

    private void addNetworkAddressesRow(LinearLayout card) {
        rows().pageRow(card, AppliedPatches.NETWORK_ADDRESSES, "hx_localsend_ic_network",
                text("hx_localsend_menu_network", "Show all network addresses"),
                text("hx_localsend_menu_network_description",
                        "Shows this device's addresses with their port and network names"),
                () -> startActivity(new Intent().setClassName(this, NETWORK_ACTIVITY)));
    }

    private void addHotspotRow(LinearLayout card) {
        rows().pageRow(card, AppliedPatches.HOTSPOT_QR, "hx_localsend_ic_hotspot",
                text("hx_localsend_menu_hotspot", "Share over hotspot"),
                text("hx_localsend_menu_hotspot_description",
                        "Starts a hotspot and shows a code the other device scans to join"),
                () -> startActivity(new Intent().setClassName(this, HOTSPOT_ACTIVITY)));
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
                ReceiveService.refreshNotification(this);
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

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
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
    protected SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Override
    protected boolean resetToDefaults() {
        boolean saved = PatchSettings.resetToDefaults(this);
        if (AppliedPatches.isApplied(AppliedPatches.SEND_TEXT_AND_CLIPBOARD)) {
            SendEntries.syncSelectionEntry(this);
        }
        if (AppliedPatches.isApplied(AppliedPatches.RECEIVE_IN_BACKGROUND)) {
            ReceiveService.refreshNotification(this);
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
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change";
    }

}
