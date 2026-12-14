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
import android.util.Log;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.message.MessageFields;
import app.hxreborn.extension.outlook.summarize.message.MessageRead;
import app.hxreborn.extension.outlook.summarize.message.MessageSource;
import app.hxreborn.extension.outlook.summarize.message.ThreadRead;

@SuppressWarnings("unused")
final class OpenMessage implements MessageFields, MessageSource {

    private static final int MIN_THREAD_SIZE = 2;

    private final Object message;

    private final List<Object> thread;

    OpenMessage(Object message, List<Object> thread) {
        this.message = message;
        this.thread = thread;
    }

    @Override
    public MessageRead read() {
        return MessageRead.from(this);
    }

    @Override
    public boolean openReply(Activity activity, String body) {
        try {
            return hostOpenReply(activity, this.message, body);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reply compose failed to open");
            return false;
        }
    }

    @Override
    public boolean hasThread() {
        if (this.thread.size() < MIN_THREAD_SIZE) {
            return false;
        }
        try {
            String id = hostMessageId(this.message);
            if (id == null || id.isEmpty()) {
                return false;
            }
            for (Object threadMessage : this.thread) {
                if (id.equals(hostMessageId(threadMessage))) {
                    return true;
                }
            }
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Thread membership check failed");
        }
        return false;
    }

    @Override
    public boolean startsWithThread() {
        return false;
    }

    @Override
    public ThreadRead readThread() {
        List<OpenMessage> fields = new ArrayList<>(this.thread.size());
        for (Object threadMessage : this.thread) {
            fields.add(new OpenMessage(threadMessage, Collections.emptyList()));
        }
        String threadId;
        try {
            threadId = hostThreadId(this.message);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading the thread id failed");
            threadId = null;
        }
        return ThreadRead.from(threadId, fields);
    }

    @Override
    public boolean isRightsProtected() {
        return hostRightsProtected(this.message);
    }

    @Override
    public boolean isEncrypted() {
        return hostEncrypted(this.message);
    }

    @Override
    public boolean isSignedOrEncrypted() {
        return hostSignedOrEncrypted(this.message);
    }

    @Override
    public boolean isSmimeUnpacked() {
        return hostSmimeUnpacked(this.message);
    }

    @Override
    public String sender() {
        return hostSender(this.message);
    }

    @Override
    public String subject() {
        return hostSubject(this.message);
    }

    @Override
    public String fullBody() {
        return hostFullBody(this.message);
    }

    @Override
    public String trimmedBody() {
        return hostTrimmedBody(this.message);
    }

    @Override
    public String snippet() {
        return hostSnippet(this.message);
    }

    @Override
    public boolean isHtml() {
        return hostIsHtml(this.message);
    }

    @Override
    public String messageId() {
        return hostMessageId(this.message);
    }

    @Override
    public long sentTimestamp() {
        return hostSentTimestamp(this.message);
    }

    private static boolean hostOpenReply(Activity activity, Object message, String body) {
        return false;
    }

    private static String hostSender(Object message) {
        return null;
    }

    private static String hostSubject(Object message) {
        return null;
    }

    private static String hostFullBody(Object message) {
        return null;
    }

    private static String hostTrimmedBody(Object message) {
        return null;
    }

    private static String hostSnippet(Object message) {
        return null;
    }

    private static String hostMessageId(Object message) {
        return null;
    }

    private static String hostThreadId(Object message) {
        return null;
    }

    private static long hostSentTimestamp(Object message) {
        return 0L;
    }

    private static boolean hostIsHtml(Object message) {
        return false;
    }

    private static boolean hostRightsProtected(Object message) {
        return false;
    }

    private static boolean hostEncrypted(Object message) {
        return false;
    }

    private static boolean hostSignedOrEncrypted(Object message) {
        return false;
    }

    private static boolean hostSmimeUnpacked(Object message) {
        return false;
    }

}
