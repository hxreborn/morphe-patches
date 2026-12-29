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
package hx.loopback;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import hx.dash.CdnFile;
import hx.dash.CdnRelay;
import hx.dash.DashFile;
import hx.util.Logs;

public final class DashServer implements Runnable {

    static final int PORT = 47291;

    private static final byte[] LOOPBACK = { 127, 0, 0, 1 };

    private static final int ANY_FREE_PORT = 0;

    private static final int BACKLOG = 16;

    private static final int WORKERS = 8;

    private static final int QUEUED_REQUESTS = 64;

    private static final int SOCKET_TIMEOUT_MS = 30000;

    private static final int OUTPUT_BUFFER_BYTES = 1 << 16;

    private static volatile int boundPort = PORT;

    private final DashFileSource source;

    private final ServerSocket serverSocket;

    private final ThreadPoolExecutor workers = new ThreadPoolExecutor(WORKERS, WORKERS, 0L, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(QUEUED_REQUESTS));

    private boolean started;

    private DashServer(DashFileSource source, ServerSocket serverSocket) {
        this.source = source;
        this.serverSocket = serverSocket;
    }

    public static DashServer bind(DashFileSource source) throws IOException {
        return bind(source, PORT);
    }

    public static DashServer bind(DashFileSource source, int port) throws IOException {
        ServerSocket serverSocket = openSocket(port);
        boundPort = serverSocket.getLocalPort();
        return new DashServer(source, serverSocket);
    }

    private static ServerSocket openSocket(int port) throws IOException {
        InetAddress loopback = InetAddress.getByAddress(LOOPBACK);
        try {
            return new ServerSocket(port, BACKLOG, loopback);
        } catch (BindException ex) {
            Log.w(Logs.TAG, "loopback port " + port + " is taken, using a free port");
            return new ServerSocket(ANY_FREE_PORT, BACKLOG, loopback);
        }
    }

    public boolean isOnDefaultPort() {
        return this.serverSocket.getLocalPort() == PORT;
    }

    public static String buildUrl(String subjectId, int season, int episode, int height, String origin, long originSize,
            String resourceId) {
        return urlPrefix() + "dash/" + subjectId + "/" + season + "/" + episode + "/" + height + ".mp4?"
                + LoopbackRequest.ORIGIN_PARAMETER + "=" + Uri.encode(origin) + "&"
                + LoopbackRequest.ORIGIN_SIZE_PARAMETER + "=" + originSize + ((resourceId != null)
                        ? "&" + LoopbackRequest.RESOURCE_ID_PARAMETER + "=" + Uri.encode(resourceId) : "");
    }

    public static String buildCdnUrl(String subjectId, int season, int episode, String fileName) {
        return urlPrefix() + "cdn/" + subjectId + "/" + season + "/" + episode + "/" + fileName;
    }

    public static String asDownload(String cdnUrl) {
        return cdnUrl + "?" + LoopbackRequest.DOWNLOAD_PARAMETER + "=1";
    }

    public static boolean isLoopbackUrl(String url) {
        return url.startsWith(urlPrefix());
    }

    private static String urlPrefix() {
        return "http://127.0.0.1:" + boundPort + "/";
    }

    public synchronized void start() {
        if (this.started) {
            throw new IllegalStateException("already started");
        }
        this.started = true;
        Thread acceptor = new Thread(this, "hx-dash-server");
        acceptor.setDaemon(true);
        acceptor.start();
    }

    public void close() {
        try {
            this.serverSocket.close();
        } catch (IOException ignored) {
        }
        this.workers.shutdownNow();
    }

    @Override
    public void run() {
        while (!this.serverSocket.isClosed()) {
            Socket client = accept();
            if (client == null) {
                return;
            }
            dispatch(client);
        }
    }

    private Socket accept() {
        try {
            return this.serverSocket.accept();
        } catch (IOException ex) {
            if (!this.serverSocket.isClosed()) {
                Log.e(Logs.TAG, "DASH server stopped", ex);
            }
            close();
            return null;
        }
    }

    private void dispatch(Socket client) {
        try {
            this.workers.execute(() -> serve(client));
        } catch (RejectedExecutionException ex) {
            closeQuietly(client);
        }
    }

    private void serve(Socket client) {
        try {
            client.setSoTimeout(SOCKET_TIMEOUT_MS);
            LoopbackRequest request = LoopbackRequest.parse(LoopbackRequest.readHead(client.getInputStream()));
            OutputStream out = new BufferedOutputStream(client.getOutputStream(), OUTPUT_BUFFER_BYTES);
            respond(request, out);
            out.flush();
        } catch (SocketException ex) {
            Log.i(Logs.TAG, "DASH request ended by the client: " + ex.getMessage());
        } catch (Throwable ex) {
            Log.w(Logs.TAG, "DASH request failed", ex);
        } finally {
            closeQuietly(client);
        }
    }

    private void respond(LoopbackRequest request, OutputStream out) throws IOException {
        if (request == null) {
            LoopbackResponse.writeNotFound(out);
            return;
        }
        if (request.cdnFileName != null) {
            if (request.download && request.isPartial() && !request.headOnly && this.source.relaysDownloads()) {
                relayCdnFile(request, out);
            } else {
                writeCdnFile(request, out);
            }
            return;
        }
        DashFile file;
        try {
            file = this.source.open(request.subjectId, request.season, request.episode, request.height, request.origin,
                    request.originSize, request.resourceId, request.startsAtBeginning());
        } catch (RedirectException ex) {
            LoopbackResponse.writeRedirect(out, ex.location);
            return;
        } catch (UnavailableException ex) {
            Log.i(Logs.TAG, "unavailable " + request.path + ": " + ex.getMessage());
            LoopbackResponse.writeNotFound(out);
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot open " + request.path, ex);
            LoopbackResponse.writeUnavailable(out);
            return;
        }
        if (file == null) {
            writeOriginOrNotFound(request, out);
            return;
        }
        if (isSizedForAnotherFile(request, file)) {
            Log.w(Logs.TAG, "unavailable " + request.path + ": file is " + file.length + " bytes, the app expects "
                    + request.originSize);
            LoopbackResponse.writeNotFound(out);
            return;
        }
        writeFile(request, file, out);
    }

    private void writeCdnFile(LoopbackRequest request, OutputStream out) throws IOException {
        long started = SystemClock.elapsedRealtime();
        long start = (request.range != null) ? request.range.first : 0;
        CdnFile file;
        try {
            file = this.source.openCdnFile(request.subjectId, request.season, request.episode, request.cdnFileName,
                    start, request.download);
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot open " + request.path, ex);
            LoopbackResponse.writeUnavailable(out);
            return;
        }
        ByteRange range = request.rangeWithin(file.length);
        LoopbackResponse.writeHeaders(out, range, file.length, request.isPartial());
        if (!request.headOnly) {
            file.write(out, range.end);
        }
        logServed(request, range, started);
    }

    private static void logServed(LoopbackRequest request, ByteRange range, long started) {
        Log.i(Logs.TAG, "CDN file " + request.cdnFileName + ": " + range.size() + " bytes in "
                + (SystemClock.elapsedRealtime() - started) + " ms");
    }

    private void relayCdnFile(LoopbackRequest request, OutputStream out) throws IOException {
        long started = SystemClock.elapsedRealtime();
        try (CdnRelay relay = openRelay(request, out)) {
            if (relay == null) {
                return;
            }
            ByteRange range = request.rangeWithin(relay.length);
            LoopbackResponse.writeHeaders(out, range, relay.length, true);
            relay.write(out);
            logServed(request, range, started);
        }
    }

    private CdnRelay openRelay(LoopbackRequest request, OutputStream out) throws IOException {
        try {
            return this.source.openCdnRelay(request.subjectId, request.season, request.episode, request.cdnFileName,
                    request.range.value, request.startsAtBeginning());
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot open " + request.path, ex);
            LoopbackResponse.writeUnavailable(out);
            return null;
        }
    }

    private static boolean isSizedForAnotherFile(LoopbackRequest request, DashFile file) {
        return request.origin == null && request.originSize > 0 && request.originSize != file.length;
    }

    private static void writeOriginOrNotFound(LoopbackRequest request, OutputStream out) throws IOException {
        if (request.origin == null) {
            LoopbackResponse.writeNotFound(out);
        } else {
            LoopbackResponse.writeRedirect(out, request.origin);
        }
    }

    private static void writeFile(LoopbackRequest request, DashFile file, OutputStream out) throws IOException {
        ByteRange range = request.rangeWithin(file.length);
        if (!range.isSatisfiable()) {
            LoopbackResponse.writeUnsatisfiable(out, file.length);
            return;
        }
        LoopbackResponse.writeHeaders(out, range, file.length, request.isPartial());
        if (!request.headOnly) {
            file.write(out, range.start, range.end);
        }
    }

    private static void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    public static final class RedirectException extends IOException {

        @SuppressWarnings("MissingSerialAnnotation")
        private static final long serialVersionUID = 1L;

        final String location;

        public RedirectException(String location) {
            super("redirect to " + Logs.hostAndPath(location));
            this.location = location;
        }

    }

    public static final class UnavailableException extends IOException {

        @SuppressWarnings("MissingSerialAnnotation")
        private static final long serialVersionUID = 1L;

        public UnavailableException(String message) {
            super(message);
        }

    }

}
