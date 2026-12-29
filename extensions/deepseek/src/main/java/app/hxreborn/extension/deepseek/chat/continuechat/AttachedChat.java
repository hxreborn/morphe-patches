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
package app.hxreborn.extension.deepseek.chat.continuechat;

import android.net.Uri;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class AttachedChat {

    private static final String PROCESSED = "SUCCESS";

    private AttachedChat() {
    }

    public static void onServerFile(Object attachment, Object serverFile) {
        if (PROCESSED.equals(status(serverFile).name())) {
            deleteFile(attachment);
        }
    }

    public static void onReleased(Object attachment) {
        deleteFile(attachment);
    }

    private static void deleteFile(Object attachment) {
        ContinuedChatFiles.delete(PatchSettings.applicationContext(), localUri(attachment));
    }

    private static Uri localUri(Object attachment) {
        return null;
    }

    private static Enum<?> status(Object serverFile) {
        throw new UnsupportedOperationException();
    }

}
