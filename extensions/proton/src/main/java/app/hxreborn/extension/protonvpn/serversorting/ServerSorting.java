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

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

@SuppressWarnings("unused")
public final class ServerSorting {

    private static final long RESULT_GROUP_MS = 300L;

    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static final Runnable SHOW_RESULTS = ServerSorting::showResults;

    private static final RedrawSignal LIST = new RedrawSignal();

    private static final RedrawSignal CAPTIONS = new RedrawSignal();

    private static final RowOrder ROW_ORDER = new RowOrder();

    private static LatencyMeasurements measurements;

    private static ServerList openList = ServerList.CLOSED;

    static {
        setProbe(new ServerConnection(), ServerConnection.threads());
        NetworkPath.watch(Utils.getContext(), () -> MAIN_THREAD.post(ServerSorting::restart));
    }

    private ServerSorting() {

    }

    static void setProbe(LatencyProbe probe, Executor executor) {
        measurements = new LatencyMeasurements(probe, executor, () -> MAIN_THREAD.post(ServerSorting::groupResults));
    }

    public static void onListChanged() {
        openList = ServerList.CLOSED;
        measurements.stop();
        ROW_ORDER.reset();
        MAIN_THREAD.removeCallbacks(SHOW_RESULTS);
    }

    public static List<?> sortedItems(List<?> items, Object scrollState) {
        LIST.observe();
        openList = ServerSortingSettings.isEnabled() ? ServerList.of(items, scrollState) : ServerList.CLOSED;
        if (openList == ServerList.CLOSED) {
            return items;
        }
        final boolean byLatency = ServerSortingSettings.isByLatency();
        if (measurements.useCurrentNetwork(Utils.getContext()) && byLatency) {
            for (String address : openList.addresses()) {
                measurements.request(address);
            }
        }
        if (!ROW_ORDER.isStarted()) {
            ROW_ORDER.start(byLatency ? measurements.results() : Collections.emptyMap());
        }
        return openList.sorted(ROW_ORDER);
    }

    public static void addSortButtons(Object header, Object composer) {
        LIST.observe();
        if (openList.isBelow(header)) {
            final boolean latencyAvailable = measurements.useCurrentNetwork(Utils.getContext())
                    || !Collections.disjoint(measurements.results().keySet(), openList.addresses());
            SortButtons.show(Utils.getContext(), latencyAvailable, !openList.startsWithHeader(), composer);
        }
    }

    public static String caption(Object rowItem, String original) {
        CAPTIONS.observe();
        final Object server = HostServers.server(rowItem);
        final String address = (server != null) ? HostServers.entryAddress(server) : null;
        if (address == null || original != null || !ServerSortingSettings.isEnabled()) {
            return original;
        }
        final Context context = Utils.getContext();
        if (measurements.isDue(address) && measurements.useCurrentNetwork(context)) {
            measurements.request(address);
        }
        final int latencyMs = measurements.latencyMs(address);
        return switch (latencyMs) {
            case LatencyProbe.UNKNOWN -> measurements.isDue(address) ? null
                    : MenuStrings.text(context, "hx_protonvpn_latency_measuring", "… ms");
            case LatencyProbe.NO_ANSWER -> MenuStrings.text(context, "hx_protonvpn_latency_no_answer", "No answer");
            default -> MenuStrings.text(context, "hx_protonvpn_latency", "%1$d ms", latencyMs);
        };
    }

    static void restart() {
        measurements.stop();
        measurements.useCurrentNetwork(Utils.getContext());
        ROW_ORDER.reset();
        LIST.redraw();
        CAPTIONS.redraw();
    }

    private static void groupResults() {
        MAIN_THREAD.removeCallbacks(SHOW_RESULTS);
        MAIN_THREAD.postAtTime(SHOW_RESULTS, (SystemClock.uptimeMillis() / RESULT_GROUP_MS + 1) * RESULT_GROUP_MS);
    }

    private static void showResults() {
        CAPTIONS.redraw();
        if (!ServerSortingSettings.isByLatency() || !ROW_ORDER.isStarted()
                || !(measurements.isFinished() || ROW_ORDER.isFirstUpdateDue())) {
            return;
        }
        if (openList.isScrolling()) {
            groupResults();
            return;
        }
        ROW_ORDER.update(measurements.results());
        LIST.redraw();
    }

}
