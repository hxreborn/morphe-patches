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

public final class FetchedMessage implements MessageFields {

    private final MessageFields message;

    private final String fetchedBody;

    public FetchedMessage(MessageFields message, String fetchedBody) {
        this.message = message;
        this.fetchedBody = fetchedBody;
    }

    @Override
    public boolean isRightsProtected() {
        return this.message.isRightsProtected();
    }

    @Override
    public boolean isEncrypted() {
        return this.message.isEncrypted();
    }

    @Override
    public boolean isSignedOrEncrypted() {
        return this.message.isSignedOrEncrypted();
    }

    @Override
    public boolean isSmimeUnpacked() {
        return this.message.isSmimeUnpacked();
    }

    @Override
    public String sender() {
        return this.message.sender();
    }

    @Override
    public String subject() {
        return this.message.subject();
    }

    @Override
    public String fullBody() {
        return this.message.fullBody();
    }

    @Override
    public String trimmedBody() {
        return this.fetchedBody;
    }

    @Override
    public String snippet() {
        return null;
    }

    @Override
    public boolean isHtml() {
        return this.message.isHtml();
    }

    @Override
    public String messageId() {
        return this.message.messageId();
    }

    @Override
    public long sentTimestamp() {
        return this.message.sentTimestamp();
    }

}
