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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;

import android.util.Log;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

final class TransportResponse {

    static final long NO_RETRY_AFTER = -1L;

    final int status;

    final String contentType;

    final String etag;

    final long retryAfterSeconds;

    final InputStream body;

    private final Closeable release;

    TransportResponse(int status, String contentType, String etag, long retryAfterSeconds, InputStream body,
            Closeable release) {
        this.status = status;
        this.contentType = contentType;
        this.etag = etag;
        this.retryAfterSeconds = retryAfterSeconds;
        this.body = (body != null) ? body : new ByteArrayInputStream(new byte[0]);
        this.release = release;
    }

    void close() {
        try {
            this.body.close();
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Update response close failed", ex);
        }
        if (this.release == null) {
            return;
        }
        try {
            this.release.close();
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Update connection release failed", ex);
        }
    }

}
