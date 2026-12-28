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
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.text.InputFilter;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class PortDialog {

    private static final int FIELD_INSET_DP = 24;

    private static final int FIELD_TOP_DP = 8;

    private static final int MAX_DIGITS = 5;

    private static final String INVALID = "Use a port from %1$d to %2$d";

    private final Activity activity;

    private final SettingsStyle style;

    private final LocalApiSettings settings;

    PortDialog(Activity activity, SettingsStyle style, LocalApiSettings settings) {
        this.activity = activity;
        this.style = style;
        this.settings = settings;
    }

    void show(String title, Runnable onSaved) {
        EditText editor = editor();
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setView(field(editor))
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_save", "Save"), null)
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener((button) -> {
            if (save(editor.getText().toString())) {
                dialog.dismiss();
                onSaved.run();
            }
        });
    }

    private boolean save(String typed) {
        int port = PortNumber.parse(typed);
        if (port == PortNumber.INVALID) {
            toast(MenuStrings.text(this.activity, "hx_deepseek_local_api_port_invalid", INVALID, PortNumber.LOWEST,
                    PortNumber.HIGHEST));
            return false;
        }
        if (!this.settings.savePort(port)) {
            toast(MenuStrings.text(this.activity, "hx_menu_save_failed", "Couldn't save settings. Try again"));
            return false;
        }
        return true;
    }

    private void toast(String message) {
        Toast.makeText(this.activity, message, Toast.LENGTH_SHORT).show();
    }

    private EditText editor() {
        EditText editor = new EditText(this.activity);
        editor.setInputType(InputType.TYPE_CLASS_NUMBER);
        editor.setSingleLine(true);
        editor.setFilters(new InputFilter[] { new InputFilter.LengthFilter(MAX_DIGITS) });
        editor.setHint(String.valueOf(LocalApiSettings.DEFAULT_PORT));
        editor.setTextColor(this.style.primaryText);
        editor.setHintTextColor(this.style.secondaryText);
        editor.setBackgroundTintList(ColorStateList.valueOf(this.style.accent));
        editor.setText(String.valueOf(this.settings.port()));
        editor.setSelection(editor.length());
        return editor;
    }

    private FrameLayout field(EditText editor) {
        FrameLayout field = new FrameLayout(this.activity);
        field.setPaddingRelative(this.style.dp(FIELD_INSET_DP), this.style.dp(FIELD_TOP_DP),
                this.style.dp(FIELD_INSET_DP), 0);
        field.addView(editor,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return field;
    }

}
