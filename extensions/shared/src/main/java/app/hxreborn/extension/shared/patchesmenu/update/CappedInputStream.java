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

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

final class CappedInputStream extends FilterInputStream {

    private final long limitBytes;

    private final CheckClock clock;

    private final long deadlineElapsedMs;

    private long readBytes;

    CappedInputStream(InputStream source, long limitBytes, CheckClock clock, long deadlineElapsedMs) {
        super(source);
        this.limitBytes = limitBytes;
        this.clock = clock;
        this.deadlineElapsedMs = deadlineElapsedMs;
    }

    @Override
    public int read() throws IOException {
        int value = super.read();
        checkDeadline();
        if (value >= 0) {
            count(1);
        }
        return value;
    }

    @Override
    public int read(byte[] buffer, int offset, int length) throws IOException {
        int read = super.read(buffer, offset, length);
        checkDeadline();
        if (read > 0) {
            count(read);
        }
        return read;
    }

    private void checkDeadline() throws IOException {
        if (this.clock.elapsedMs() > this.deadlineElapsedMs) {
            throw new IOException("Response exceeds the time limit");
        }
    }

    private void count(int bytes) throws IOException {
        this.readBytes += bytes;
        if (this.readBytes > this.limitBytes) {
            throw new IOException("Response exceeds the size limit");
        }
    }

}
