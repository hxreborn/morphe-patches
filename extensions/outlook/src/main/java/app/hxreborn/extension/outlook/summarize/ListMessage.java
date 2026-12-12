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
package app.hxreborn.extension.outlook.summarize;

import java.util.Collections;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.message.FetchedMessage;
import app.hxreborn.extension.outlook.summarize.message.MessageRead;
import app.hxreborn.extension.outlook.summarize.message.MessageSource;
import app.hxreborn.extension.outlook.summarize.message.ThreadRead;

@SuppressWarnings("unused")
final class ListMessage implements MessageSource {

    private final Object selected;

    private final Context context;

    ListMessage(Object selected, Context context) {
        this.selected = selected;
        this.context = context;
    }

    @Override
    public MessageRead read() {
        try {
            return readSelected();
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Loading the selected message failed");
            return MessageRead.unreadable();
        }
    }

    @Override
    public boolean openReply(Activity activity, String body) {
        Object message;
        try {
            message = selectedMessage(hostMailManager(this.context));
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Loading the selected message for a reply failed");
            return false;
        }
        return message != null && new OpenMessage(message, Collections.emptyList()).openReply(activity, body);
    }

    @Override
    public boolean hasThread() {
        return false;
    }

    @Override
    public ThreadRead readThread() {
        return ThreadRead.from(null, Collections.emptyList());
    }

    private MessageRead readSelected() {
        Object mailManager = hostMailManager(this.context);
        Object message = selectedMessage(mailManager);
        if (message == null) {
            return MessageRead.unreadable();
        }
        Object messageId = hostMessageId(this.selected);
        String body = hostFetchBody(mailManager, messageId, message);
        if (body == null) {
            Log.w(PatchSettings.LOG_TAG, "Selected message body did not load");
            return MessageRead.unreadable();
        }
        return MessageRead.from(new FetchedMessage(new OpenMessage(message, Collections.emptyList()), body));
    }

    private Object selectedMessage(Object mailManager) {
        Object messageId = hostMessageId(this.selected);
        if (mailManager == null || messageId == null) {
            Log.w(PatchSettings.LOG_TAG, "Selected message has no id or mail manager");
            return null;
        }
        Object message = hostMessage(mailManager, messageId);
        if (message == null) {
            Log.w(PatchSettings.LOG_TAG, "Selected message is missing from the mail store");
        }
        return message;
    }

    private static Object hostMailManager(Context context) {
        return null;
    }

    private static Object hostMessageId(Object selected) {
        return null;
    }

    private static Object hostMessage(Object mailManager, Object messageId) {
        return null;
    }

    private static String hostFetchBody(Object mailManager, Object messageId, Object message) {
        return null;
    }

}
