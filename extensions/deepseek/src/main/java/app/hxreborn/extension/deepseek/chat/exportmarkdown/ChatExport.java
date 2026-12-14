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
import android.widget.Toast;

import app.hxreborn.extension.deepseek.host.ForegroundActivity;
import app.hxreborn.extension.deepseek.settings.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class ChatExport {

    private ChatExport() {
    }

    static void start(List<ExportedMessage> messages) {
        Activity activity = ForegroundActivity.current();
        if (activity == null) {
            return;
        }
        if (!hasContent(messages)) {
            Toast.makeText(activity, MenuStrings.text(activity, "hx_deepseek_save_chat_empty", "Nothing to save"),
                    Toast.LENGTH_SHORT)
                .show();
            return;
        }
        new ChatExportDialog(activity, new SettingsStyle(activity), messages).show();
    }

    static boolean hasContent(List<ExportedMessage> messages) {
        for (ExportedMessage message : messages) {
            if (message.state == MessageState.FILTERED || !message.text.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

}
