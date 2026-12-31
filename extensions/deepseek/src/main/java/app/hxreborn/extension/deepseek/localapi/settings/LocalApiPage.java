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
package app.hxreborn.extension.deepseek.localapi.settings;

import android.app.Activity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.service.LocalApiStatus;
import app.hxreborn.extension.deepseek.localapi.service.NotificationAccess;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.LargeTitlePage;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PageRoutes;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RowLabels;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class LocalApiPage {

    private static final String STATUS_ICON = "hx_deepseek_ic_message_details";

    private static final String ADDRESS_ICON = "hx_deepseek_ic_link";

    private static final String KEY_ICON = "hx_deepseek_ic_key";

    private static final String REPLACE_ICON = "hx_deepseek_ic_replace_key";

    private static final String PORT_ICON = "hx_deepseek_ic_port";

    private static final String COPY_ICON = "hx_deepseek_ic_copy";

    private static final String STATUS_KEY = "local_api_status";

    private static final String ADDRESS_KEY = "local_api_address";

    private static final String REPLACE_KEY = "local_api_replace_key";

    private static final String ADDRESS_PREFIX = "http://127.0.0.1:";

    private static final String ADDRESS_SUFFIX = "/v1";

    private static final int COPY_ICON_MARGIN_DP = 16;

    private final PatchesMenuScreen menu;

    private final Activity activity;

    private final LocalApiSettings settings;

    private final ClipboardText clipboard;

    private final LinearLayout column;

    private RowLabels statusLabels;

    private RowLabels addressLabels;

    private RowLabels keyLabels;

    private TextView portValue;

    private String shownStatus = "";

    private String shownAddress = "";

    LocalApiPage(PatchesMenuScreen menu, LocalApiSettings settings) {
        this.menu = menu;
        this.activity = menu.activity();
        this.settings = settings;
        this.clipboard = new ClipboardText(this.activity);
        this.column = MenuLayout.createColumn(this.activity);
    }

    void open() {
        if (!this.settings.createKeyIfMissing()) {
            showSaveFailure();
        }
        addServerCard();
        addConnectionCard();
        SettingsRows rows = this.menu.rows();
        rows.footerNote(this.column, text("setup", "In the other app, choose an OpenAI-compatible provider and enter "
                + "this address and key. The model is deepseek-default"));
        rows.footerNote(this.column, text("note", "Requests count toward your account's limits. A few dozen requests "
                + "in a day can trigger a captcha, and DeepSeek may restrict accounts for automated use"));
        View page = LargeTitlePage.create(this.menu, text("title", "Local API"), this.column);
        PageRoutes.page(page, LocalApiRow.ROUTE);
        page.addOnAttachStateChangeListener(new StatusPolling(this.activity, this::showStatus));
        showStatus();
        this.menu.openPage(page);
    }

    private void addServerCard() {
        SettingsRows rows = this.menu.rows();
        LinearLayout card = rows.card();
        String name = AppliedPatches.name(AppliedPatches.LOCAL_API);
        rows.savedPatchSwitchRow(card, LocalApiRow.ICON, name,
                MenuStrings.patchDescription(this.activity, name, AppliedPatches.description(AppliedPatches.LOCAL_API)),
                this.settings.isSwitchedOn(),
                this.menu.setting(PatchSettings.LOCAL_API, RestartPolicy.LIVE, this.settings::isSwitchedOn),
                this::saveSwitch);
        rows.valueRow(card, STATUS_KEY, STATUS_ICON, text("status", "Status"), "");
        View status = SettingsRows.lastRow(card);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        this.statusLabels = RowLabels.of(status);
        this.column.addView(rows.sectionHeader(text("server", "Server")));
        this.column.addView(card);
    }

    private void addConnectionCard() {
        SettingsRows rows = this.menu.rows();
        LinearLayout card = rows.card();
        String addressTitle = text("address", "Address");
        this.addressLabels = addCopyRow(card, ADDRESS_KEY, ADDRESS_ICON, addressTitle,
                () -> this.clipboard.copy(addressTitle, address(LocalApiControls.get().status().port)));
        String keyTitle = text("key", "Key");
        this.keyLabels = addCopyRow(card, PatchSettings.LOCAL_API_KEY, KEY_ICON, keyTitle, () -> copyKey(keyTitle));
        showKey();
        rows.actionRow(card, REPLACE_KEY, REPLACE_ICON, text("replace_key", "Replace key"), null,
                this::confirmReplaceKey);
        String portTitle = text("port", "Port");
        this.portValue = rows.choiceRow(card, PORT_ICON, portTitle, null, "",
                this.menu.setting(PatchSettings.LOCAL_API_PORT, RestartPolicy.LIVE, this.settings::port),
                (setting) -> new PortDialog(this.activity, this.menu.style(), this.settings).show(portTitle, () -> {
                    setting.changed();
                    showPort();
                    applySettings();
                }));
        showPort();
        this.column.addView(rows.sectionHeader(text("connection", "Connection")));
        this.column.addView(card);
    }

    private RowLabels addCopyRow(LinearLayout card, String key, String icon, String title, Runnable copy) {
        SettingsStyle style = this.menu.style();
        LinearLayout row = this.menu.rows().actionRow(card, key, icon, title, null, copy);
        ImageView mark = new ImageView(this.activity);
        mark.setImageDrawable(style.hostIcon(COPY_ICON, style.secondaryText));
        mark.setContentDescription(text("copy", "Copy"));
        int size = style.dp(SettingsStyle.ICON_DP);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        params.setMarginStart(style.dp(COPY_ICON_MARGIN_DP));
        row.addView(mark, params);
        return RowLabels.of(row);
    }

    private boolean saveSwitch(boolean on) {
        boolean saved = this.settings.saveSwitch(on);
        if (saved) {
            showKey();
            applySettings();
        }
        if (saved && on) {
            NotificationAccess.request(this.activity);
        }
        return saved;
    }

    private void applySettings() {
        LocalApiControls.get().apply();
        showStatus();
    }

    private void copyKey(String label) {
        if (!this.settings.createKeyIfMissing()) {
            showSaveFailure();
            return;
        }
        showKey();
        this.clipboard.copySecret(label, this.settings.currentKey());
    }

    private void confirmReplaceKey() {
        this.menu.confirm(MenuConfirmation.action(this.activity, text("replace_title", "Replace key?"),
                text("replace_message", "Apps that use the current key stop working until you give them the new one"),
                text("replace_confirm", "Replace"), this::replaceKey));
    }

    private void replaceKey() {
        if (!this.settings.replaceKey()) {
            showSaveFailure();
        }
        showKey();
    }

    private void showStatus() {
        LocalApiStatus status = LocalApiControls.get().status();
        StatusLine line = StatusLine.of(status);
        String statusText = MenuStrings.text(this.activity, line.name, line.english, line.arguments);
        if (!statusText.equals(this.shownStatus)) {
            this.shownStatus = statusText;
            this.statusLabels.describe(statusText, statusText);
        }
        String address = address(status.port);
        if (!address.equals(this.shownAddress)) {
            this.shownAddress = address;
            this.addressLabels.describe(address, address);
        }
    }

    private static String address(int port) {
        return ADDRESS_PREFIX + port + ADDRESS_SUFFIX;
    }

    private void showKey() {
        String key = this.settings.currentKey();
        String masked = key.isEmpty() ? "" : MaskedKey.of(key);
        this.keyLabels.describe(masked, masked);
    }

    private void showPort() {
        int port = this.settings.port();
        this.portValue.setText(String.valueOf(port));
        this.menu.rows().showAsDefault(this.portValue, port == LocalApiSettings.DEFAULT_PORT);
    }

    private void showSaveFailure() {
        Toast
            .makeText(this.activity,
                    MenuStrings.text(this.activity, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                    Toast.LENGTH_SHORT)
            .show();
    }

    private String text(String name, String english) {
        return MenuStrings.text(this.activity, "hx_deepseek_local_api_" + name, english);
    }

}
