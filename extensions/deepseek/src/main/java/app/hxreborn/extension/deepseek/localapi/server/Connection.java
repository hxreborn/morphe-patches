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
import java.io.OutputStream;
import java.net.Socket;

final class Connection {

    private static final int DISCARD_MS = 1_000;

    private final String requestId = RequestId.create();

    private final Socket socket;

    private final HeadCheck headCheck;

    private final HttpHandler handler;

    private final ServerLimits limits;

    private final ServerLog log;

    Connection(Socket socket, HeadCheck headCheck, HttpHandler handler, ServerLimits limits, ServerLog log) {
        this.socket = socket;
        this.headCheck = headCheck;
        this.handler = handler;
        this.limits = limits;
        this.log = log;
    }

    void serve() {
        try {
            this.socket.setTcpNoDelay(true);
            RequestInput input = new RequestInput(this.socket, this.limits.requestMs);
            if (input.awaitMore()) {
                serve(new RequestReader(input, this.socket.getOutputStream(), this.limits));
            }
        } catch (RequestRejectedException ex) {
            refuse(ex.response(), DISCARD_MS);
        } catch (IOException | RuntimeException ex) {
            this.log.warn("A connection ended before its answer was complete");
        } catch (OutOfMemoryError ex) {
            this.log.warn("Not enough memory to serve a request");
        }
    }

    void close() {
        try {
            this.socket.close();
        } catch (IOException ex) {
            this.log.warn("Closing a connection failed");
        }
    }

    private void serve(RequestReader reader) throws IOException {
        RequestHead head = reader.readHead();
        byte[] refusal = encodedRefusal(head);
        if (refusal != null) {
            sendRefusal(refusal, DISCARD_MS);
        } else {
            answer(head.requestLine, reader.readRequest(head));
        }
    }

    private byte[] encodedRefusal(RequestHead head) {
        boolean withBody = !"HEAD".equals(head.requestLine.method);
        try {
            HttpResponse refusal = this.headCheck.refusalOf(head.withBody(new byte[0]));
            return (refusal != null) ? ResponseEncoder.encode(refusal, this.requestId, withBody) : null;
        } catch (Exception | StackOverflowError | LinkageError ex) {
            this.log.warn("The head check failed");
            return ResponseEncoder.encode(
                    ErrorResponses.of(HttpStatus.INTERNAL_ERROR, "The request could not be answered"), this.requestId,
                    withBody);
        }
    }

    private void answer(RequestLine requestLine, HttpRequest request) throws IOException {
        SocketExchange exchange = new SocketExchange(this.socket, requestLine, this.requestId);
        try {
            this.handler.handle(request, exchange);
        } catch (IOException ex) {
            throw ex;
        } catch (Exception | StackOverflowError | LinkageError ex) {
            this.log.warn("The request handler failed");
            exchange.abort();
        }
        if (exchange.isAnswered()) {
            exchange.finish();
        } else {
            exchange.send(ErrorResponses.of(HttpStatus.INTERNAL_ERROR, "The request could not be answered"));
        }
    }

    void refuse(HttpResponse refusal, int discardMs) {
        sendRefusal(ResponseEncoder.encode(refusal, this.requestId, true), discardMs);
    }

    private void sendRefusal(byte[] encodedRefusal, int discardMs) {
        try {
            OutputStream output = this.socket.getOutputStream();
            output.write(encodedRefusal);
            output.flush();
            UnreadInput.discard(this.socket, discardMs);
        } catch (IOException ex) {
            this.log.warn("Sending a refusal failed");
        }
    }

}
