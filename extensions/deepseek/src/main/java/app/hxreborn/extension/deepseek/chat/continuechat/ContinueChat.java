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
package app.hxreborn.extension.deepseek.chat.continuechat;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.TimeZone;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.ChatExport;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.ExportedMessage;
import app.hxreborn.extension.deepseek.host.ForegroundActivity;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class ContinueChat {

    private static final String SHARE_ACTIVITY = "com.deepseek.chat.ShareProxyActivity";

    private static final String MIME_TYPE = "text/plain";

    private static final String WORKER_NAME = "hxContinueChat";

    private ContinueChat() {
    }

    static void start(List<ExportedMessage> messages) {
        if (!ChatExport.hasContent(messages)) {
            showToast("hx_deepseek_continue_chat_empty", "No text to continue from");
            return;
        }
        long now = System.currentTimeMillis();
        TimeZone zone = TimeZone.getDefault();
        new Thread(() -> attach(messages, now, zone), WORKER_NAME).start();
    }

    private static void attach(List<ExportedMessage> messages, long now, TimeZone zone) {
        Handler main = new Handler(Looper.getMainLooper());
        try {
            File file = ContinuedChatFiles.write(PatchSettings.applicationContext(),
                    ContinuedChatText.fileName(messages, now, zone), ContinuedChatText.format(messages, now, zone));
            main.post(() -> openNewChat(file));
        } catch (IOException ex) {
            Log.w(PatchSettings.LOG_TAG, "Writing the chat to continue failed", ex);
            main.post(ContinueChat::showFailure);
        }
    }

    private static void openNewChat(File file) {
        Activity activity = ForegroundActivity.current();
        if (activity == null || !NewChatButton.click()) {
            Log.w(PatchSettings.LOG_TAG, "No chat screen to start a new chat from");
            file.delete();
            showFailure();
            return;
        }
        Uri uri = ContinuedChatFiles.uri(activity, file.getName());
        activity.startActivity(new Intent(Intent.ACTION_SEND).setClassName(activity, SHARE_ACTIVITY)
            .setType(MIME_TYPE)
            .putExtra(Intent.EXTRA_STREAM, uri));
    }

    private static void showFailure() {
        showToast("hx_deepseek_continue_chat_failed", "Couldn't continue in a new chat");
    }

    private static void showToast(String name, String english) {
        Context context = PatchSettings.applicationContext();
        Toast.makeText(context, MenuStrings.text(context, name, english), Toast.LENGTH_SHORT).show();
    }

}
