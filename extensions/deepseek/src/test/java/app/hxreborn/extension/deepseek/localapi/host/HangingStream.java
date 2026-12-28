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
package app.hxreborn.extension.deepseek.localapi.host;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;

final class HangingStream extends InputStream {

    final CountDownLatch hanging = new CountDownLatch(1);

    private final InputStream start;

    HangingStream(String start) {
        this.start = new ByteArrayInputStream(start.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public int read() throws IOException {
        int next = this.start.read();
        return (next != -1) ? next : hang();
    }

    @Override
    public int read(byte[] buffer, int offset, int length) throws IOException {
        int count = this.start.read(buffer, offset, length);
        return (count != -1) ? count : hang();
    }

    private int hang() throws IOException {
        this.hanging.countDown();
        try {
            new CountDownLatch(1).await();
        } catch (InterruptedException ex) {
            throw new InterruptedIOException("interrupted");
        }
        return -1;
    }

}
