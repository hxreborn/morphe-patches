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
package app.hxreborn.extension.deepseek.keywordrain;

import java.util.List;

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

final class KeywordRainDialog {

    private static final int FIELD_INSET_DP = 24;

    private static final int FIELD_TOP_DP = 8;

    private static final int MIN_LINES = 3;

    private static final int MAX_LINES = 6;

    private static final String HINT = "word=emoji";

    private final Activity activity;

    private final SettingsStyle style;

    KeywordRainDialog(Activity activity, SettingsStyle style) {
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
            .setOnClickListener((button) -> saveValidRules(dialog, editor, onSaved));
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
            .setOnClickListener((button) -> saveAndClose(dialog, "", onSaved));
        MaterialDialogStyle.apply(dialog, this.style);
    }

    private void saveValidRules(AlertDialog dialog, EditText editor, Runnable onSaved) {
        String typed = editor.getText().toString();
        List<Integer> rejected = RainRules.rejectedLines(typed);
        if (!rejected.isEmpty()) {
            Toast
                .makeText(this.activity,
                        MenuStrings.text(this.activity, "hx_deepseek_rain_rejected",
                                "Not saved. Fix lines: %1$s. Use word=emoji, up to %2$d rules", joined(rejected),
                                RainRules.MAX_RULES),
                        Toast.LENGTH_LONG)
                .show();
            return;
        }
        saveAndClose(dialog, typed, onSaved);
    }

    private static String joined(List<Integer> lines) {
        StringBuilder text = new StringBuilder();
        for (Integer line : lines) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(line);
        }
        return text.toString();
    }

    private void saveAndClose(AlertDialog dialog, String typed, Runnable onSaved) {
        if (!KeywordRain.save(typed)) {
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
        editor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editor.setMinLines(MIN_LINES);
        editor.setMaxLines(MAX_LINES);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setFilters(new InputFilter[] { new InputFilter.LengthFilter(RainRules.MAX_TEXT) });
        editor.setHint(MenuStrings.text(this.activity, "hx_deepseek_rain_hint", HINT));
        editor.setTextColor(this.style.primaryText);
        editor.setHintTextColor(this.style.secondaryText);
        editor.setBackgroundTintList(ColorStateList.valueOf(this.style.accent));
        editor.setText(KeywordRain.saved());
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
