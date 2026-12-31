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
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.Utils;

final class ServerConnection implements LatencyProbe {

    private static final int HTTPS_PORT = 443;

    private static final int TIMEOUT_MS = 1_500;

    @Override
    public int connectMs(String address) {
        if (!NetworkPath.isDirectNow(Utils.getContext())) {
            return UNKNOWN;
        }
        final int latencyMs = timedConnect(address);
        return NetworkPath.isDirectNow(Utils.getContext()) ? latencyMs : UNKNOWN;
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
