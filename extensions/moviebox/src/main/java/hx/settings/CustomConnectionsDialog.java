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
package hx.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import hx.downloads.DownloadConnections;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class CustomConnectionsDialog implements TextWatcher {

    private static final int FIELD_INSET_DP = 24;

    private static final int FIELD_TOP_DP = 8;

    private static final int RANGE_INSET_DP = 4;

    private static final float RANGE_SP = 12f;

    private static final float DISABLED_ALPHA = 0.38f;

    private static final int REJECTED = 0;

    private final Activity activity;

    private final SettingsStyle style;

    private final EditText input;

    private final TextView range;

    private AlertDialog dialog;

    CustomConnectionsDialog(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.style = style;
        this.input = new EditText(activity);
        this.range = style.text(
                MenuStrings.text(activity, "hx_moviebox_download_connections_range",
                        "Enter a whole number from %1$d to %2$d", DownloadConnections.MIN, DownloadConnections.MAX),
                RANGE_SP, style.secondaryText, null);
    }

    void show(int connections, ConnectionsListener listener) {
        String title = MenuStrings.text(this.activity, "hx_moviebox_download_connections_per_part",
                "Connections per part");
        this.input.setContentDescription(title);
        this.input.setInputType(InputType.TYPE_CLASS_NUMBER);
        this.input.setSingleLine(true);
        this.input.setTextColor(this.style.primaryText);
        this.input.setText(String.valueOf(connections));
        this.input.setSelectAllOnFocus(true);
        this.dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setMessage(MenuStrings.text(this.activity, "hx_moviebox_download_connections_warning",
                    "Leave this unchanged if you're not sure. High numbers can make downloads slower or fail"))
            .setView(field())
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_save", "Save"),
                    (shown, which) -> listener.onConnectionsEntered(entered()))
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        this.style.styleDialog(this.dialog);
        this.input.addTextChangedListener(this);
        showValidity(true);
    }

    private LinearLayout field() {
        this.range.setPadding(this.style.dp(RANGE_INSET_DP), 0, this.style.dp(RANGE_INSET_DP), 0);
        this.range.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        LinearLayout field = new LinearLayout(this.activity);
        field.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(FIELD_INSET_DP) - this.style.dp(RANGE_INSET_DP);
        field.setPadding(inset, this.style.dp(FIELD_TOP_DP), inset, 0);
        field.addView(this.input);
        field.addView(this.range);
        return field;
    }

    private int entered() {
        try {
            return Integer.parseInt(this.input.getText().toString());
        } catch (NumberFormatException ex) {
            return REJECTED;
        }
    }

    private void showValidity(boolean valid) {
        Button save = this.dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setEnabled(valid);
        save.setAlpha(valid ? 1f : DISABLED_ALPHA);
        this.range.setTextColor(valid ? this.style.secondaryText : SettingsStyle.ERROR_TEXT);
        this.input.setBackgroundTintList(ColorStateList.valueOf(valid ? this.style.accent : SettingsStyle.ERROR_TEXT));
    }

    @Override
    public void beforeTextChanged(CharSequence text, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence text, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable text) {
        showValidity(DownloadConnections.isAllowed(entered()));
    }

}
