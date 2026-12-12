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

import android.util.Log;

import app.hxreborn.extension.outlook.settings.PatchSettings;

public final class MessageRead {

    final MessageStatus status;

    final EmailText email;

    private MessageRead(MessageStatus status, EmailText email) {
        this.status = status;
        this.email = email;
    }

    public static MessageRead from(MessageFields fields) {
        try {
            if (isProtected(fields)) {
                return new MessageRead(MessageStatus.PROTECTED, null);
            }
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Message protection check failed");
            return new MessageRead(MessageStatus.PROTECTED, null);
        }
        try {
            return readText(fields);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading the open message failed");
            return new MessageRead(MessageStatus.UNREADABLE, null);
        }
    }

    public static MessageRead unreadable() {
        return new MessageRead(MessageStatus.UNREADABLE, null);
    }

    private static boolean isProtected(MessageFields fields) {
        return fields.isRightsProtected() || fields.isEncrypted()
                || (fields.isSignedOrEncrypted() && !fields.isSmimeUnpacked());
    }

    private static MessageRead readText(MessageFields fields) {
        PlainText text = bodyText(fields, fields.fullBody());
        if (text == null) {
            text = bodyText(fields, fields.trimmedBody());
        }
        if (text == null) {
            String snippet = fields.snippet();
            text = isBlank(snippet) ? null : new PlainText(snippet.trim(), false);
        }
        if (text == null) {
            return new MessageRead(MessageStatus.EMPTY, null);
        }
        EmailText email = new EmailText(fields.sender(), fields.subject(), text.text, text.truncated,
                fields.messageId(), fields.sentTimestamp());
        return new MessageRead(MessageStatus.READABLE, email);
    }

    private static PlainText bodyText(MessageFields fields, String body) {
        if (isBlank(body)) {
            return null;
        }
        PlainText text = fields.isHtml() ? HtmlText.convert(body) : new PlainText(body, false);
        return isBlank(text.text) ? null : text;
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    public MessageStatus status() {
        return this.status;
    }

    public EmailText email() {
        return this.email;
    }

}
