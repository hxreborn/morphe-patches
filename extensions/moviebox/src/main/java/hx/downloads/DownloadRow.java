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
package hx.downloads;

final class DownloadRow {

    static final int UNENCRYPTED = 0;

    static final int AES_CTR = 1;

    private static final int MEMBER_ENTITLEMENT_ACCESS = 1;

    private static final int TRANSFERRED_MEMBER_ACCESS = 6;

    private static final int STORED_KEY_BYTES = 32;

    private static final int IV_BYTES = 16;

    private static final String VIDEO_MIME_PREFIX = "video/";

    private final String path;

    private final String fileName;

    private final String mimeType;

    private final String title;

    private final String details;

    private final long sizeBytes;

    private final int encryptionVersion;

    private final int accessType;

    private final byte[] iv;

    private final byte[] storedKey;

    DownloadRow(String path, String fileName, String mimeType, String title, String details, long sizeBytes,
            int encryptionVersion, int accessType, byte[] iv, byte[] storedKey) {
        this.path = path;
        this.fileName = fileName;
        this.mimeType = mimeType;
        this.title = title;
        this.details = details;
        this.sizeBytes = sizeBytes;
        this.encryptionVersion = encryptionVersion;
        this.accessType = accessType;
        this.iv = iv;
        this.storedKey = storedKey;
    }

    String path() {
        return this.path;
    }

    String fileName() {
        return this.fileName;
    }

    String mimeType() {
        return this.mimeType;
    }

    String title() {
        return this.title;
    }

    String details() {
        return this.details;
    }

    long sizeBytes() {
        return this.sizeBytes;
    }

    byte[] iv() {
        return this.iv;
    }

    byte[] storedKey() {
        return this.storedKey;
    }

    boolean isEncrypted() {
        return this.encryptionVersion == AES_CTR;
    }

    boolean isSupported() {
        if (this.mimeType == null || !this.mimeType.startsWith(VIDEO_MIME_PREFIX)) {
            return false;
        }
        if (this.encryptionVersion == UNENCRYPTED) {
            return true;
        }
        if (this.encryptionVersion != AES_CTR || this.iv == null || this.iv.length != IV_BYTES) {
            return false;
        }
        return !usesStoredKey() || (this.storedKey != null && this.storedKey.length == STORED_KEY_BYTES);
    }

    boolean usesStoredKey() {
        return this.accessType == MEMBER_ENTITLEMENT_ACCESS || this.accessType == TRANSFERRED_MEMBER_ACCESS;
    }

}
