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
package app.hxreborn.extension.deepseek.localapi.server;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.TimeUnit;

final class UnreadInput {

    private static final int BUFFER_BYTES = 8 * 1024;

    private UnreadInput() {
    }

    static void discard(Socket socket, int limitMs) throws IOException {
        long deadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(limitMs);
        byte[] ignored = new byte[BUFFER_BYTES];
        InputStream input = socket.getInputStream();
        socket.shutdownOutput();
        try {
            long remainingNanos = deadlineNanos - System.nanoTime();
            while (remainingNanos > 0) {
                socket.setSoTimeout((int) TimeUnit.NANOSECONDS.toMillis(remainingNanos) + 1);
                if (input.read(ignored) < 0) {
                    return;
                }
                remainingNanos = deadlineNanos - System.nanoTime();
            }
        } catch (SocketTimeoutException ex) {
            return;
        }
    }

}
