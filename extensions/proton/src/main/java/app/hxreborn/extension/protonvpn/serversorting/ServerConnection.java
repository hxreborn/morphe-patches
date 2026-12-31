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
package app.hxreborn.extension.protonvpn.serversorting;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import android.net.Network;
import app.morphe.extension.shared.Utils;

final class ServerConnection implements LatencyProbe {

    private static final int HTTPS_PORT = 443;

    private static final int TIMEOUT_MS = 1_500;

    private static final int PARALLEL = 6;

    private static final long IDLE_SECONDS = 10L;

    @Override
    public int connectMs(String address) {
        final Network network = NetworkPath.directNetwork(Utils.getContext());
        if (network == null) {
            return UNKNOWN;
        }
        final int latencyMs = timedConnect(address);
        return network.equals(NetworkPath.directNetwork(Utils.getContext())) ? latencyMs : UNKNOWN;
    }

    static Executor threads() {
        final ThreadPoolExecutor threads = new ThreadPoolExecutor(PARALLEL, PARALLEL, IDLE_SECONDS, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>());
        threads.allowCoreThreadTimeOut(true);
        return threads;
    }

    private static int timedConnect(String address) {
        try (Socket socket = new Socket()) {
            final InetSocketAddress entry = new InetSocketAddress(InetAddress.getByName(address), HTTPS_PORT);
            final long startedAt = System.nanoTime();
            socket.connect(entry, TIMEOUT_MS);
            return Math.max(1, (int) TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
        } catch (IOException ex) {
            return NO_ANSWER;
        }
    }

}
