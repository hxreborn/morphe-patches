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
package app.hxreborn.extension.pepper.filter;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.text.method.DigitsKeyListener;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.FrameLayout;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class TextEntryDialog {

    private static final int LIST_LINES = 6;

    private static final String PRICE_CHARACTERS = "0123456789.,";

    private final Activity activity;

    private final SettingsStyle style;

    private final String title;

    private final String message;

    TextEntryDialog(Activity activity, SettingsStyle style, String title, String message) {
        this.activity = activity;
        this.style = style;
        this.title = title;
        this.message = message;
    }

    void showList(String text, EntrySaveListener listener) {
        EditText editor = editor(text, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editor.setMinLines(LIST_LINES);
        editor.setGravity(Gravity.TOP);
        show(editor, listener);
    }

    void showPrice(String text, EntrySaveListener listener) {
        EditText editor = editor(text, InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        editor.setKeyListener(DigitsKeyListener.getInstance(PRICE_CHARACTERS));
        editor.setSingleLine(true);
        show(editor, listener);
    }

    void showWholeNumber(String text, EntrySaveListener listener) {
        EditText editor = editor(text, InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        editor.setSingleLine(true);
        show(editor, listener);
    }

    private EditText editor(String text, int inputType) {
        EditText editor = new EditText(this.activity);
        editor.setInputType(inputType);
        editor.setContentDescription(this.title);
        editor.setText(text);
        editor.setSelection(editor.length());
        return editor;
    }

    private void show(EditText editor, EntrySaveListener listener) {
        AlertDialog dialog = new AlertDialog.Builder(this.activity).setTitle(this.title)
            .setMessage(this.message)
            .setView(inset(editor))
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_save", "Save"),
                    (shown, which) -> listener.onSave(editor.getText().toString()))
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
    }

    private FrameLayout inset(EditText editor) {
        TypedValue padding = new TypedValue();
        int horizontal = this.activity.getTheme().resolveAttribute(android.R.attr.dialogPreferredPadding, padding, true)
                ? TypedValue.complexToDimensionPixelSize(padding.data, this.activity.getResources().getDisplayMetrics())
                : 0;
        FrameLayout container = new FrameLayout(this.activity);
        container.setPadding(horizontal, 0, horizontal, 0);
        container.addView(editor);
        return container;
    }

}
