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
package app.hxreborn.extension.deepseek.chat.menu;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class MarkdownCopyRow implements MenuRow {

    private static final String CLIP_LABEL = "Markdown";

    private static final String LABEL_RESOURCE = "hx_deepseek_copy_markdown";

    private static final String STRING_TYPE = "string";

    private static final String COPIED_MESSAGE = "hx_deepseek_copied_markdown";

    private static final String COPIED_TEXT = "Copied as Markdown";

    @Override
    public boolean enabled() {
        return PatchSettings.copyReplyAsMarkdown();
    }

    @Override
    public Object item(Object message, Object session) {
        Context context = PatchSettings.applicationContext();
        if (context == null) {
            return null;
        }
        int label = context.getResources().getIdentifier(LABEL_RESOURCE, STRING_TYPE, context.getPackageName());
        if (label == 0) {
            return null;
        }
        return MessageMenu.item(MessageMenu.copyIcon(), label, message, session, MarkdownCopyRow::copy);
    }

    private static void copy(Object message, Object session) {
        Context context = PatchSettings.applicationContext();
        String markdown = MarkdownText.forClipboard(MessageMenu.messageText(message));
        if (context == null || markdown.isEmpty()) {
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText(CLIP_LABEL, markdown));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(context, MenuStrings.text(context, COPIED_MESSAGE, COPIED_TEXT), Toast.LENGTH_SHORT).show();
        }
    }

}
