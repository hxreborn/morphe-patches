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
import java.nio.charset.StandardCharsets;
import java.util.Set;

final class RequestReader {

    private static final Set<String> METHODS_WITH_BODY = Set.of("POST", "PUT", "PATCH");

    private static final byte[] CONTINUE = "HTTP/1.1 100 Continue\r\n\r\n".getBytes(StandardCharsets.US_ASCII);

    private final RequestInput input;

    private final OutputStream output;

    private final ServerLimits limits;

    RequestReader(RequestInput input, OutputStream output, ServerLimits limits) {
        this.input = input;
        this.output = output;
        this.limits = limits;
    }

    RequestHead readHead() throws IOException {
        HeaderLines lines = new HeaderLines(this.input, this.limits.headerBytes);
        RequestLine requestLine = RequestLine.parse(lines.next());
        HeaderFields headers = new HeaderFields();
        String line = lines.next();
        while (!line.isEmpty()) {
            headers.add(line);
            line = lines.next();
        }
        return new RequestHead(requestLine, headers);
    }

    HttpRequest readRequest(RequestHead head) throws IOException {
        return head.withBody(readBody(head.requestLine, head.headers));
    }

    private byte[] readBody(RequestLine requestLine, HeaderFields headers) throws IOException {
        String contentLength = headers.value("content-length");
        String transferEncoding = headers.value("transfer-encoding");
        BodyReader body = new BodyReader(this.input, this.limits);
        if (transferEncoding != null) {
            if (contentLength != null || requestLine.http10) {
                throw RequestRejectedException.malformed("Transfer-Encoding is not allowed in this request");
            }
            if (!"chunked".equalsIgnoreCase(transferEncoding)) {
                throw new RequestRejectedException(HttpStatus.NOT_IMPLEMENTED,
                        "Only the chunked transfer encoding is supported");
            }
            answerExpectation(requestLine, headers);
            return body.readChunked();
        }
        if (contentLength == null) {
            if (METHODS_WITH_BODY.contains(requestLine.method)) {
                throw new RequestRejectedException(HttpStatus.LENGTH_REQUIRED, "The request needs a Content-Length");
            }
            return new byte[0];
        }
        int length = body.declaredLength(contentLength);
        if (length > 0) {
            answerExpectation(requestLine, headers);
        }
        return body.readFixed(length);
    }

    private void answerExpectation(RequestLine requestLine, HeaderFields headers) throws IOException {
        String expectation = headers.value("expect");
        if (expectation == null || requestLine.http10) {
            return;
        }
        if (!"100-continue".equalsIgnoreCase(expectation)) {
            throw new RequestRejectedException(HttpStatus.EXPECTATION_FAILED, "Only Expect: 100-continue is supported");
        }
        this.output.write(CONTINUE);
        this.output.flush();
    }

}
