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

import android.app.Activity;
import android.util.Log;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.message.MessageFields;
import app.hxreborn.extension.outlook.summarize.message.MessageRead;
import app.hxreborn.extension.outlook.summarize.message.MessageSource;

@SuppressWarnings("unused")
final class OpenMessage implements MessageFields, MessageSource {

    private final Object message;

    OpenMessage(Object message) {
        this.message = message;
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
