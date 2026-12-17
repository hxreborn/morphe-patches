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
package app.hxreborn.extension.outlook.summarize.message;

public final class EmailText {

    final String sender;

    final String subject;

    final String body;

    final boolean truncated;

    final String messageId;

    final long sentAt;

    EmailText(String sender, String subject, String body, boolean truncated, String messageId) {
        this(sender, subject, body, truncated, messageId, 0L);
    }

    EmailText(String sender, String subject, String body, boolean truncated, String messageId, long sentAt) {
        this.sender = (sender != null) ? sender : "";
        this.subject = (subject != null) ? subject : "";
        this.body = (body != null) ? body : "";
        this.truncated = truncated;
        this.messageId = (messageId != null) ? messageId : "";
        this.sentAt = sentAt;
    }

    public String sender() {
        return this.sender;
    }

    public String subject() {
        return this.subject;
    }

    public String body() {
        return this.body;
    }

    public boolean isTruncated() {
        return this.truncated;
    }

    public String messageId() {
        return this.messageId;
    }

    public long sentAt() {
        return this.sentAt;
    }

}
