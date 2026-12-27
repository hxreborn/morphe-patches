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
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Set;

public final class HttpServer {

    private static final byte[] LOOPBACK = { 127, 0, 0, 1 };

    private static final int NO_PORT = 0;

    private static final int DISCARD_MS = 100;

    private static final int ACCEPT_RETRY_MS = 100;

    private static final int MAX_ACCEPT_FAILURES = 10;

    private static final int ACCEPTOR_EXIT_MS = 500;

    private final HeadCheck headCheck;

    private final HttpHandler handler;

    private final ServerLimits limits;

    private final ServerLog log;

    private final Object lock = new Object();

    private final Set<Connection> connections = new HashSet<>();

    private ServerSocket listener;

    private Thread acceptor;

    public HttpServer(HeadCheck headCheck, HttpHandler handler, ServerLimits limits, ServerLog log) {
        this.headCheck = headCheck;
        this.handler = handler;
        this.limits = limits;
        this.log = log;
    }

    public int start(int port) throws IOException {
        synchronized (this.lock) {
            if (this.listener != null) {
                throw new IllegalStateException("The server is already running");
            }
            ServerSocket opened = bind(port);
            try {
                this.acceptor = startDaemon("hx-local-api-accept", () -> acceptAll(opened));
            } catch (IOException ex) {
                opened.close();
                throw ex;
            }
            this.listener = opened;
            return opened.getLocalPort();
        }
    }

    public void stop() {
        Thread stopped;
        synchronized (this.lock) {
            if (this.listener == null) {
                return;
            }
            stopped = this.acceptor;
            stopListening(this.listener);
        }
        awaitExit(stopped);
    }

    public boolean isRunning() {
        synchronized (this.lock) {
            return this.listener != null;
        }
    }

    public int port() {
        synchronized (this.lock) {
            return (this.listener != null) ? this.listener.getLocalPort() : NO_PORT;
        }
    }

    InetAddress boundAddress() {
        synchronized (this.lock) {
            return (this.listener != null) ? this.listener.getInetAddress() : null;
        }
    }

    private static ServerSocket bind(int port) throws IOException {
        InetSocketAddress address = new InetSocketAddress(InetAddress.getByAddress(LOOPBACK), port);
        ServerSocket socket = new ServerSocket();
        try {
            socket.setReuseAddress(true);
            socket.bind(address);
            return socket;
        } catch (IOException ex) {
            socket.close();
            throw ex;
        }
    }

    private static Thread startDaemon(String name, Runnable work) throws IOException {
        Thread thread = new Thread(work, name);
        thread.setDaemon(true);
        try {
            thread.start();
        } catch (OutOfMemoryError ex) {
            throw new IOException("Starting a server thread failed", ex);
        }
        return thread;
    }

    private void acceptAll(ServerSocket source) {
        int failures = 0;
        while (failures < MAX_ACCEPT_FAILURES) {
            try {
                Socket socket = source.accept();
                failures = 0;
                admit(source, socket);
            } catch (IOException ex) {
                if (source.isClosed()) {
                    return;
                }
                failures++;
                this.log.warn("Accepting a connection failed");
                pauseAccepting();
            }
        }
        this.log.warn("The server stopped after repeated accept failures");
        synchronized (this.lock) {
            if (this.listener == source) {
                stopListening(source);
            }
        }
    }

    private void admit(ServerSocket source, Socket socket) throws IOException {
        Connection connection = new Connection(socket, this.headCheck, this.handler, this.limits, this.log);
        synchronized (this.lock) {
            if (this.listener != source) {
                connection.close();
                return;
            }
            if (this.connections.size() < this.limits.openConnections) {
                startServing(connection);
                return;
            }
        }
        connection.refuse(tooManyConnections(), DISCARD_MS);
        connection.close();
    }

    private void startServing(Connection connection) throws IOException {
        this.connections.add(connection);
        try {
            startDaemon("hx-local-api-request", () -> serve(connection));
        } catch (IOException ex) {
            this.connections.remove(connection);
            connection.close();
            throw ex;
        }
    }

    private void serve(Connection connection) {
        try {
            connection.serve();
        } finally {
            synchronized (this.lock) {
                this.connections.remove(connection);
            }
            connection.close();
        }
    }

    private void stopListening(ServerSocket source) {
        this.listener = null;
        this.acceptor = null;
        try {
            source.close();
        } catch (IOException ex) {
            this.log.warn("Closing the listening socket failed");
        }
        for (Connection connection : this.connections) {
            connection.close();
        }
        this.connections.clear();
    }

    private static HttpResponse tooManyConnections() {
        return ErrorResponses.of(HttpStatus.UNAVAILABLE, "Too many open connections").withHeader("Retry-After", "1");
    }

    private static void awaitExit(Thread acceptor) {
        try {
            acceptor.join(ACCEPTOR_EXIT_MS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static void pauseAccepting() {
        try {
            Thread.sleep(ACCEPT_RETRY_MS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

}
