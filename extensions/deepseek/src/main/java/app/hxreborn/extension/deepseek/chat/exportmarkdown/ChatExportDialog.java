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
package app.hxreborn.extension.deepseek.chat.exportmarkdown;

import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;

import app.hxreborn.extension.deepseek.settings.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class ChatExportDialog {

    private static final int SAVE_INDEX = 0;

    private final Activity activity;

    private final SettingsStyle style;

    private final List<ExportedMessage> messages;

    ChatExportDialog(Activity activity, SettingsStyle style, List<ExportedMessage> messages) {
        this.activity = activity;
        this.style = style;
        this.messages = messages;
    }

    void show() {
        String[] choices = { MenuStrings.text(this.activity, "hx_deepseek_save_chat_file", "Save as Markdown file"),
                MenuStrings.text(this.activity, "hx_deepseek_save_chat_copy", "Copy as Markdown") };
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme())
            .setTitle(MenuStrings.text(this.activity, "hx_deepseek_save_chat_title", "Save chat as Markdown"))
            .setItems(choices, (shown, which) -> choose(which))
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
    }

    private void choose(int index) {
        if (index == SAVE_INDEX) {
            ChatExportAction.save(this.activity, this.messages);
        } else {
            ChatExportAction.copy(this.messages);
        }
    }

}
