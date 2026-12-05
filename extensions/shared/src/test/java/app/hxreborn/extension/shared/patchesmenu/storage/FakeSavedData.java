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
package app.hxreborn.extension.shared.patchesmenu.storage;

import java.io.InputStream;
import java.io.OutputStream;

final class FakeSavedData implements SavedData {

    static final String FILE_NAME = "saved-data.json";

    static final String MIME_TYPE = "application/json";

    private long sizeBytes;

    FakeSavedData(long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

    @Override
    public String exportFileName() {
        return FILE_NAME;
    }

    @Override
    public String exportMimeType() {
        return MIME_TYPE;
    }

    @Override
    public long sizeBytes() {
        return this.sizeBytes;
    }

    @Override
    public boolean clear() {
        this.sizeBytes = 0;
        return true;
    }

    @Override
    public void exportTo(OutputStream output) {
    }

    @Override
    public int importFrom(InputStream input) {
        return 0;
    }

}
