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
package app.hxreborn.extension.deepseek.bubble;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.text.InputFilter;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class BubbleColorDialog {

    private static final int FIELD_INSET_DP = 24;

    private static final int FIELD_TOP_DP = 8;

    private static final int LABEL_TEXT_SP = 13;

    private static final String LIGHT_LABEL = "Light theme";

    private static final String DARK_LABEL = "Dark theme";

    private static final String INVALID = "Use six hex digits like 1B5E20";

    private static final String CLEAR = "Clear";

    private final Activity activity;

    private final SettingsStyle style;

    BubbleColorDialog(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.style = style;
    }

    void show(String title, Runnable onSaved) {
        EditText light = editor(UserBubbleColor.savedLight(), UserBubbleColor.STOCK_LIGHT);
        EditText dark = editor(UserBubbleColor.savedDark(), UserBubbleColor.STOCK_DARK);
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setView(fields(light, dark))
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_save", "Save"), null)
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .setNeutralButton(MenuStrings.text(this.activity, "hx_deepseek_bubble_clear", CLEAR), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener((button) -> {
            if (save(light.getText().toString(), dark.getText().toString(), onSaved)) {
                dialog.dismiss();
            }
        });
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener((button) -> {
            if (save("", "", onSaved)) {
                dialog.dismiss();
            }
        });
    }

    private boolean save(String light, String dark, Runnable onSaved) {
        if (UserBubbleColor.normalize(light) == null || UserBubbleColor.normalize(dark) == null) {
            toast(MenuStrings.text(this.activity, "hx_deepseek_bubble_invalid", INVALID));
            return false;
        }
        if (!UserBubbleColor.save(light, dark)) {
            toast(MenuStrings.text(this.activity, "hx_menu_save_failed", "Couldn't save settings. Try again"));
            return false;
        }
        onSaved.run();
        return true;
    }

    private void toast(String message) {
        Toast.makeText(this.activity, message, Toast.LENGTH_SHORT).show();
    }

    private EditText editor(String saved, String stockHint) {
        EditText editor = new EditText(this.activity);
        editor.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        editor.setSingleLine(true);
        editor.setFilters(new InputFilter[] { new HexDigitsFilter(),
                new InputFilter.LengthFilter(UserBubbleColor.HEX_LENGTH) });
        editor.setHint(stockHint);
        editor.setTextColor(this.style.primaryText);
        editor.setHintTextColor(this.style.secondaryText);
        editor.setBackgroundTintList(ColorStateList.valueOf(this.style.accent));
        editor.setText(saved);
        editor.setSelection(editor.length());
        return editor;
    }

    private TextView label(String text) {
        TextView label = new TextView(this.activity);
        label.setText(text);
        label.setTextSize(LABEL_TEXT_SP);
        label.setTextColor(this.style.secondaryText);
        return label;
    }

    private LinearLayout fields(EditText light, EditText dark) {
        LinearLayout fields = new LinearLayout(this.activity);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPaddingRelative(this.style.dp(FIELD_INSET_DP), this.style.dp(FIELD_TOP_DP),
                this.style.dp(FIELD_INSET_DP), 0);
        ViewGroup.LayoutParams wide = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        fields.addView(label(MenuStrings.text(this.activity, "hx_deepseek_bubble_light_label", LIGHT_LABEL)), wide);
        fields.addView(light, wide);
        fields.addView(label(MenuStrings.text(this.activity, "hx_deepseek_bubble_dark_label", DARK_LABEL)), wide);
        fields.addView(dark, wide);
        return fields;
    }

}
