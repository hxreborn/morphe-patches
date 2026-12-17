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

final class ThreadMessage implements MessageFields {

    private final String sender;

    private final String body;

    private final String messageId;

    private final long sentAt;

    private final boolean rightsProtected;

    ThreadMessage(String sender, String body, String messageId, long sentAt, boolean rightsProtected) {
        this.sender = sender;
        this.body = body;
        this.messageId = messageId;
        this.sentAt = sentAt;
        this.rightsProtected = rightsProtected;
    }

    @Override
    public boolean isRightsProtected() {
        return this.rightsProtected;
    }

    @Override
    public boolean isEncrypted() {
        return false;
    }

    @Override
    public boolean isSignedOrEncrypted() {
        return false;
    }

    @Override
    public boolean isSmimeUnpacked() {
        return false;
    }

    @Override
    public String sender() {
        return this.sender;
    }

    @Override
    public String subject() {
        return "Contract";
    }

    @Override
    public String fullBody() {
        return this.body;
    }

    @Override
    public String trimmedBody() {
        return null;
    }

    @Override
    public String snippet() {
        return null;
    }

    @Override
    public boolean isHtml() {
        return false;
    }

    @Override
    public String messageId() {
        return this.messageId;
    }

    @Override
    public long sentTimestamp() {
        return this.sentAt;
    }

}
