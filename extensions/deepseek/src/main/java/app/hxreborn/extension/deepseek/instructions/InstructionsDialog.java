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
package app.hxreborn.extension.deepseek.instructions;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class InstructionsDialog {

    private static final int FIELD_INSET_DP = 24;

    private static final int FIELD_TOP_DP = 8;

    private static final int MIN_LINES = 5;

    private static final int MAX_LINES = 10;

    private static final String HINT = "Enter your instructions";

    private final Activity activity;

    private final SettingsStyle style;

    InstructionsDialog(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.style = style;
    }

    void show(String title, Runnable onSaved) {
        EditText editor = editor();
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setView(field(editor))
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_save", "Save"), null)
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .setNeutralButton(MenuStrings.text(this.activity, "hx_menu_reset", "Reset"), null)
            .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener((button) -> saveAndClose(dialog, editor.getText().toString(), onSaved));
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
            .setOnClickListener((button) -> saveAndClose(dialog, "", onSaved));
        MaterialDialogStyle.apply(dialog, this.style);
    }

    private void saveAndClose(AlertDialog dialog, String typed, Runnable onSaved) {
        if (!CustomInstructions.save(typed)) {
            Toast
                .makeText(this.activity,
                        MenuStrings.text(this.activity, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                        Toast.LENGTH_SHORT)
                .show();
            return;
        }
        dialog.dismiss();
        onSaved.run();
    }

    private EditText editor() {
        EditText editor = new EditText(this.activity);
        editor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        editor.setMinLines(MIN_LINES);
        editor.setMaxLines(MAX_LINES);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setFilters(new InputFilter[] { new InputFilter.LengthFilter(CustomInstructions.MAX_LENGTH) });
        editor.setHint(MenuStrings.text(this.activity, "hx_deepseek_instructions_hint", HINT));
        editor.setTextColor(this.style.primaryText);
        editor.setHintTextColor(this.style.secondaryText);
        editor.setBackgroundTintList(ColorStateList.valueOf(this.style.accent));
        editor.setText(CustomInstructions.saved());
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
