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
package app.hxreborn.extension.deepseek.instructions;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class InstructionsDialog {

    private static final int FIELD_INSET_DP = 24;

    private static final int FIELD_TOP_DP = 8;

    private static final int MIN_LINES = 5;

    private static final int LENGTH_TOP_DP = 4;

    private static final float LENGTH_TEXT_SP = 12;

    private static final String HINT = "Enter your instructions";

    private final Activity activity;

    private final SettingsStyle style;

    InstructionsDialog(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.style = style;
    }

    void show(String title, Runnable onSaved) {
        EditText editor = editor();
        TextView length = lengthLine(editor.getPaddingLeft());
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setView(field(editor, length))
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_save", "Save"), null)
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .setNeutralButton(MenuStrings.text(this.activity, "hx_menu_reset", "Reset"), null)
            .create();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setOnClickListener((button) -> saveAndClose(dialog, editor.getText().toString(), onSaved));
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener((button) -> saveAndClose(dialog, "", onSaved));
        MaterialDialogStyle.apply(dialog, this.style);
        InstructionsLength lengthDisplay = new InstructionsLength(this.style, length, save);
        lengthDisplay.show(editor.getText());
        editor.addTextChangedListener(lengthDisplay);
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
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setHint(MenuStrings.text(this.activity, "hx_deepseek_instructions_hint", HINT));
        editor.setTextColor(this.style.primaryText);
        editor.setHintTextColor(this.style.secondaryText);
        editor.setBackgroundTintList(ColorStateList.valueOf(this.style.accent));
        editor.setText(CustomInstructions.saved());
        editor.setSelection(editor.length());
        return editor;
    }

    private TextView lengthLine(int inset) {
        TextView length = new TextView(this.activity);
        length.setTextSize(TypedValue.COMPLEX_UNIT_SP, LENGTH_TEXT_SP);
        length.setPadding(inset, this.style.dp(LENGTH_TOP_DP), inset, 0);
        length.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        return length;
    }

    private LinearLayout field(EditText editor, TextView length) {
        ScrollView scroll = new ScrollView(this.activity);
        scroll.addView(editor,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout field = new LinearLayout(this.activity);
        field.setOrientation(LinearLayout.VERTICAL);
        field.setPaddingRelative(this.style.dp(FIELD_INSET_DP), this.style.dp(FIELD_TOP_DP),
                this.style.dp(FIELD_INSET_DP), 0);
        field.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        field.addView(length);
        return field;
    }

}
