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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.chat.Conversation;
import app.hxreborn.extension.outlook.summarize.message.FetchedMessage;
import app.hxreborn.extension.outlook.summarize.message.MessageRead;
import app.hxreborn.extension.outlook.summarize.message.MessageSource;
import app.hxreborn.extension.outlook.summarize.message.MessageStatus;
import app.hxreborn.extension.outlook.summarize.message.ThreadRead;

@SuppressWarnings("unused")
final class ListMessage implements MessageSource {

    private final List<?> selected;

    private final Context context;

    private volatile OpenMessage newest;

    ListMessage(List<?> selected, Context context) {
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
        OpenMessage target = this.newest;
        if (target == null) {
            try {
                target = newestOf(loadNewestFirst(hostMailManager(this.context)));
            } catch (RuntimeException ex) {
                Log.w(PatchSettings.LOG_TAG, "Loading the selected message for a reply failed");
                return false;
            }
        }
        return target != null && target.openReply(activity, body);
    }

    @Override
    public boolean hasThread() {
        return false;
    }

    @Override
    public boolean startsWithThread() {
        return this.selected.size() > 1;
    }

    @Override
    public ThreadRead readThread() {
        try {
            return readSelectedThread();
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Loading the selected messages failed");
            return ThreadRead.from(null, Collections.emptyList());
        }
    }

    private MessageRead readSelected() {
        Object mailManager = hostMailManager(this.context);
        List<SelectedMessage> messages = loadNewestFirst(mailManager);
        this.newest = newestOf(messages);
        FetchedMessage fetched = messages.isEmpty() ? null : fetch(mailManager, messages.get(0));
        return (fetched != null) ? MessageRead.from(fetched) : MessageRead.unreadable();
    }

    private ThreadRead readSelectedThread() {
        Object mailManager = hostMailManager(this.context);
        List<SelectedMessage> messages = loadNewestFirst(mailManager);
        this.newest = newestOf(messages);
        List<FetchedMessage> fetched = new ArrayList<>();
        int length = 0;
        for (SelectedMessage message : messages) {
            if (length > Conversation.MAX_BODY_CHARS) {
                break;
            }
            FetchedMessage fetchedMessage = fetch(mailManager, message);
            if (fetchedMessage == null) {
                continue;
            }
            MessageRead read = MessageRead.from(fetchedMessage);
            if (read.status() == MessageStatus.READABLE) {
                length += read.email().body().length();
            }
            fetched.add(fetchedMessage);
        }
        return ThreadRead.from(null, fetched);
    }

    private static OpenMessage newestOf(List<SelectedMessage> newestFirst) {
        return newestFirst.isEmpty() ? null : newestFirst.get(0).fields;
    }

    private List<SelectedMessage> loadNewestFirst(Object mailManager) {
        List<SelectedMessage> messages = new ArrayList<>(this.selected.size());
        for (Object selection : this.selected) {
            Object messageId = hostMessageId(selection);
            Object message = loadMessage(mailManager, messageId);
            if (message != null) {
                messages.add(new SelectedMessage(messageId, message));
            }
        }
        Collections.sort(messages, (first, second) -> Long.compare(second.sentAt, first.sentAt));
        return messages;
    }

    private static Object loadMessage(Object mailManager, Object messageId) {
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

    private static FetchedMessage fetch(Object mailManager, SelectedMessage selected) {
        String body = hostFetchBody(mailManager, selected.messageId, selected.hostMessage);
        if (body == null) {
            Log.w(PatchSettings.LOG_TAG, "Selected message body did not load");
            return null;
        }
        return new FetchedMessage(selected.fields, body);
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
