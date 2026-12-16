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
package app.hxreborn.extension.deepseek.attachments;

import java.util.Set;

import android.content.SharedPreferences;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class AttachmentLimits {

    private AttachmentLimits() {
    }

    public static int fileCount(int host) {
        return AttachmentLimit.FILE_COUNT.isChosen() ? Math.max(host, AttachmentLimit.FILE_COUNT.chosenValue()) : host;
    }

    public static int fileSize(int host) {
        return AttachmentLimit.FILE_SIZE.isChosen() ? Math.max(host, AttachmentLimit.FILE_SIZE.chosenValue()) : host;
    }

    public static boolean containsFileCount(SharedPreferences host, String key) {
        return AttachmentLimit.FILE_COUNT.isChosen() || host.contains(key);
    }

    public static int readFileCount(SharedPreferences host, String key) {
        return fileCount(host.getInt(key, 0));
    }

    public static boolean containsFileSize(SharedPreferences host, String key) {
        return AttachmentLimit.FILE_SIZE.isChosen() || host.contains(key);
    }

    public static int readFileSize(SharedPreferences host, String key) {
        return fileSize(host.getInt(key, 0));
    }

    public static boolean acceptsFileType(Set<?> accepted, Object extension) {
        return PatchSettings.acceptEveryFileType() || accepted.contains(extension);
    }

}
