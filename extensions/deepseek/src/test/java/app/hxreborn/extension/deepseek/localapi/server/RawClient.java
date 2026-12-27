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

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

public final class RawClient implements Closeable {

    private static final int READ_TIMEOUT_MS = 5_000;

    private static final int BUFFER_BYTES = 4096;

    private final Socket socket;

    public RawClient(int port) throws IOException {
        this.socket = new Socket(InetAddress.getByName("127.0.0.1"), port);
        this.socket.setSoTimeout(READ_TIMEOUT_MS);
    }

    public static String exchange(int port, String request) throws IOException {
        try (RawClient client = new RawClient(port)) {
            client.send(request);
            return client.readToEnd();
        }
    }

    public void send(String text) throws IOException {
        this.socket.getOutputStream().write(text.getBytes(StandardCharsets.ISO_8859_1));
        this.socket.getOutputStream().flush();
    }

    void endInput() throws IOException {
        this.socket.shutdownOutput();
    }

    void resetOnClose() throws IOException {
        this.socket.setSoLinger(true, 0);
    }

    String readToEnd() throws IOException {
        ByteArrayOutputStream received = new ByteArrayOutputStream();
        byte[] buffer = new byte[BUFFER_BYTES];
        int count = this.socket.getInputStream().read(buffer);
        while (count >= 0) {
            received.write(buffer, 0, count);
            count = this.socket.getInputStream().read(buffer);
        }
        return new String(received.toByteArray(), StandardCharsets.UTF_8);
    }

    public String readUntil(String ending) throws IOException {
        StringBuilder received = new StringBuilder();
        while (!received.toString().endsWith(ending)) {
            int next = this.socket.getInputStream().read();
            if (next < 0) {
                throw new IOException("The server closed the connection early");
            }
            received.append((char) next);
        }
        return received.toString();
    }

    boolean answersWithin(int waitMs) throws IOException {
        this.socket.setSoTimeout(waitMs);
        try {
            return this.socket.getInputStream().read() >= 0;
        } catch (SocketTimeoutException ex) {
            return false;
        } finally {
            this.socket.setSoTimeout(READ_TIMEOUT_MS);
        }
    }

    @Override
    public void close() throws IOException {
        this.socket.close();
    }

}
