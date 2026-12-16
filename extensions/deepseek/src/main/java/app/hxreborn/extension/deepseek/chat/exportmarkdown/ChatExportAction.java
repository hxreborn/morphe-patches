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

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.TimeZone;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.chat.menu.ClipboardCopy;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;

final class ChatExportAction {

    private static final String MIME_TYPE = "text/markdown";

    private static final String CLIP_LABEL = "Markdown";

    private static final String WORKER_NAME = "hxSaveChat";

    private ChatExportAction() {
    }

    static void save(Activity activity, List<ExportedMessage> messages) {
        long now = System.currentTimeMillis();
        TimeZone zone = TimeZone.getDefault();
        String fileName = ChatMarkdown.fileName(ChatMarkdown.heading(messages), now, zone);
        DocumentRequest.create(activity, MIME_TYPE, fileName, (current, document) -> runOnWorker(
                () -> writeDocument(document, ChatMarkdown.format(messages, ChatMarkdown.stamp(now, zone)))));
    }

    static void copy(List<ExportedMessage> messages) {
        long now = System.currentTimeMillis();
        TimeZone zone = TimeZone.getDefault();
        runOnWorker(() -> {
            String markdown = ChatMarkdown.format(messages, ChatMarkdown.stamp(now, zone));
            if (ChatMarkdown.fitsClipboard(markdown)) {
                postToMain(() -> copyToClipboard(markdown));
            } else {
                toast("hx_deepseek_save_chat_too_large", "Too large to copy. Save it as a file");
            }
        });
    }

    private static void writeDocument(Uri document, String markdown) {
        if (document == null) {
            toast("hx_deepseek_save_chat_failed", "Couldn't save the chat");
            return;
        }
        Context context = PatchSettings.applicationContext();
        try (OutputStream output = context.getContentResolver().openOutputStream(document, "wt")) {
            if (output == null) {
                throw new IOException("No output stream for the chosen document");
            }
            output.write(markdown.getBytes(StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Writing the saved chat failed", ex);
            toast("hx_deepseek_save_chat_failed", "Couldn't save the chat");
            return;
        }
        toast("hx_deepseek_save_chat_saved", "Chat saved");
    }

    private static void copyToClipboard(String markdown) {
        ClipboardCopy.copy(CLIP_LABEL, markdown, "hx_deepseek_save_chat_copied", "Chat copied");
    }

    private static void toast(String name, String english) {
        postToMain(() -> showToast(name, english));
    }

    private static void showToast(String name, String english) {
        Context context = PatchSettings.applicationContext();
        Toast.makeText(context, MenuStrings.text(context, name, english), Toast.LENGTH_SHORT).show();
    }

    private static void postToMain(Runnable action) {
        new Handler(Looper.getMainLooper()).post(action);
    }

    private static void runOnWorker(Runnable action) {
        new Thread(action, WORKER_NAME).start();
    }

}
