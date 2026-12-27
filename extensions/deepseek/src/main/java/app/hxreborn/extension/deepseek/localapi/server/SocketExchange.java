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
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;

final class SocketExchange implements HttpExchange {

    private static final int PROBE_MS = 1;

    private static final int PROBE_BYTES = 1024;

    private static final int MAX_PROBE_READS = 64;

    private final Socket socket;

    private final InputStream input;

    private final OutputStream output;

    private final String requestId;

    private final boolean headRequest;

    private final boolean chunkedAllowed;

    private boolean answered;

    private boolean gone;

    private SocketEventStream stream;

    SocketExchange(Socket socket, RequestLine requestLine, String requestId) throws IOException {
        this.socket = socket;
        this.input = socket.getInputStream();
        this.output = socket.getOutputStream();
        this.requestId = requestId;
        this.headRequest = "HEAD".equals(requestLine.method);
        this.chunkedAllowed = !requestLine.http10;
    }

    @Override
    public void send(HttpResponse response) throws IOException {
        requireUnanswered();
        byte[] encoded = ResponseEncoder.encode(response, this.requestId, !this.headRequest);
        this.answered = true;
        this.output.write(encoded);
        this.output.flush();
    }

    @Override
    public EventStream openEventStream() throws IOException {
        requireUnanswered();
        this.answered = true;
        this.stream = new SocketEventStream(this.output, this.chunkedAllowed);
        this.stream.open(this.requestId);
        return this.stream;
    }

    @Override
    public boolean clientGone() {
        if (!this.gone) {
            this.gone = inputEnded();
        }
        return this.gone;
    }

    boolean isAnswered() {
        return this.answered;
    }

    void finish() throws IOException {
        if (this.stream != null) {
            this.stream.end();
        }
    }

    void abort() {
        if (this.stream != null) {
            this.stream.abort();
        }
    }

    private boolean inputEnded() {
        byte[] ignored = new byte[PROBE_BYTES];
        try {
            this.socket.setSoTimeout(PROBE_MS);
            for (int reads = 0; reads < MAX_PROBE_READS; reads++) {
                if (this.input.read(ignored) < 0) {
                    return true;
                }
            }
            return false;
        } catch (SocketTimeoutException ex) {
            return false;
        } catch (IOException ex) {
            return true;
        }
    }

    private void requireUnanswered() {
        if (this.answered) {
            throw new IllegalStateException("The request was already answered");
        }
    }

}
