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
package app.hxreborn.extension.outlook.summarize.message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ThreadRead {

    final MessageStatus status;

    final String threadId;

    final List<EmailText> emails;

    private ThreadRead(MessageStatus status, String threadId, List<EmailText> emails) {
        this.status = status;
        this.threadId = (threadId != null) ? threadId : "";
        this.emails = Collections.unmodifiableList(emails);
    }

    public static ThreadRead from(String threadId, List<? extends MessageFields> messages) {
        List<EmailText> emails = new ArrayList<>();
        MessageStatus fallback = MessageStatus.EMPTY;
        for (MessageFields message : messages) {
            MessageRead read = MessageRead.from(message);
            if (read.status == MessageStatus.READABLE) {
                emails.add(read.email);
            } else if (read.status == MessageStatus.PROTECTED || fallback == MessageStatus.EMPTY) {
                fallback = read.status;
            }
        }
        Collections.sort(emails, (first, second) -> Long.compare(first.sentAt, second.sentAt));
        return new ThreadRead(emails.isEmpty() ? fallback : MessageStatus.READABLE, threadId, emails);
    }

    public MessageStatus status() {
        return this.status;
    }

    public String threadId() {
        return this.threadId;
    }

    public List<EmailText> emails() {
        return this.emails;
    }

}
