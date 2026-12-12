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

public final class MessageFixtures {

    private MessageFixtures() {
    }

    public static EmailText email(String sender, String subject, String body, boolean truncated) {
        return new EmailText(sender, subject, body, truncated, "");
    }

    public static EmailText email(String sender, String subject, String body, String messageId) {
        return new EmailText(sender, subject, body, false, messageId);
    }

    public static EmailText email(String sender, String body, String messageId, long sentAt) {
        return new EmailText(sender, "Contract", body, false, messageId, sentAt);
    }

    public static MessageFields threadMessage(String sender, String body, String messageId, long sentAt) {
        return new ThreadMessage(sender, body, messageId, sentAt, false);
    }

    public static MessageFields protectedThreadMessage(String messageId, long sentAt) {
        return new ThreadMessage("Ana <ana@example.com>", "Protected text", messageId, sentAt, true);
    }

}
