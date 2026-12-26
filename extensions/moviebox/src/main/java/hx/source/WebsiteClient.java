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
package hx.source;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSocket;

import hx.util.Streams;

final class WebsiteClient {

    static final int CONNECT_TIMEOUT_MS = 3000;

    private static final int READ_TIMEOUT_MS = 10000;

    private static final int MAX_ANSWER_BYTES = 65536;

    private static final Pattern STATUS_LINE = Pattern.compile("HTTP/1\\.[01] ([0-9]{3})\\b");

    private static final String HEADERS_END = "\r\n\r\n";

    private WebsiteClient() {
    }

    static WebsiteAnswer get(String address, List<String> headers) throws IOException {
        URL url = new URL(address);
        StringBuilder request = new StringBuilder("GET ").append(url.getFile())
            .append(" HTTP/1.0\r\nHost: ")
            .append(url.getAuthority());
        for (String header : headers) {
            request.append("\r\n").append(header);
        }
        request.append(HEADERS_END);
        try (Socket socket = open(url); InputStream in = socket.getInputStream()) {
            socket.getOutputStream().write(request.toString().getBytes(StandardCharsets.ISO_8859_1));
            return parse(readAnswer(in));
        }
    }

    private static byte[] readAnswer(InputStream in) throws IOException {
        byte[] buffer = new byte[MAX_ANSWER_BYTES + 1];
        int length = Streams.readUpTo(in, buffer);
        if (length > MAX_ANSWER_BYTES) {
            throw new IOException("HTTP answer exceeds " + MAX_ANSWER_BYTES + " bytes");
        }
        return Arrays.copyOf(buffer, length);
    }

    private static WebsiteAnswer parse(byte[] answer) throws IOException {
        String text = new String(answer, StandardCharsets.ISO_8859_1);
        Matcher status = STATUS_LINE.matcher(text);
        int headersEnd = text.indexOf(HEADERS_END);
        if (headersEnd < 0 || !status.lookingAt()) {
            throw new IOException("no HTTP answer in " + answer.length + " bytes");
        }
        int bodyStart = headersEnd + HEADERS_END.length();
        return new WebsiteAnswer(Integer.parseInt(status.group(1)),
                new String(answer, bodyStart, answer.length - bodyStart, StandardCharsets.UTF_8));
    }

    private static Socket open(URL url) throws IOException {
        int port = (url.getPort() != -1) ? url.getPort() : url.getDefaultPort();
        Socket socket = connect(url.getHost(), port);
        try {
            socket.setSoTimeout(READ_TIMEOUT_MS);
            return "https".equals(url.getProtocol()) ? secure(socket, url.getHost(), port) : socket;
        } catch (IOException ex) {
            socket.close();
            throw ex;
        }
    }

    private static Socket connect(String host, int port) throws IOException {
        IOException failure = null;
        for (InetAddress address : InetAddress.getAllByName(host)) {
            Socket socket = new Socket();
            try {
                socket.connect(new InetSocketAddress(address, port), CONNECT_TIMEOUT_MS);
                return socket;
            } catch (IOException ex) {
                socket.close();
                failure = ex;
            }
        }
        throw new IOException("no address of " + host + " answered", failure);
    }

    private static Socket secure(Socket socket, String host, int port) throws IOException {
        SSLSocket secured = (SSLSocket) HttpsURLConnection.getDefaultSSLSocketFactory()
            .createSocket(socket, host, port, true);
        secured.startHandshake();
        if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(host, secured.getSession())) {
            throw new SSLPeerUnverifiedException("certificate does not match " + host);
        }
        return secured;
    }

}
