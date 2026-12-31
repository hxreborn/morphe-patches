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

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

@SuppressWarnings("unused")
public final class ServerSorting {

    static final String KEY = "vpn_sort_servers";

    static final String ORDER_KEY = "vpn_server_order";

    private static final int PARALLEL_MEASUREMENTS = 6;

    private static final long IDLE_THREAD_SECONDS = 10L;

    private static final long RESULT_GROUP_MS = 300L;

    private static final float PADDING_BELOW_INFO_CARD_DP = 12f;

    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static final Runnable SHOW_RESULTS = ServerSorting::showResults;

    private static final RedrawSignal SETTINGS = new RedrawSignal();

    private static final RedrawSignal RESULTS = new RedrawSignal();

    private static final RedrawSignal ORDER = new RedrawSignal();

    private static final NetworkPath NETWORK_PATH = new NetworkPath(ServerSorting::onNetworkReplaced,
            ServerSorting::onPathChanged);

    private static LatencyMeasurements measurements;

    private static LatencyOrder latencyOrder;

    private static boolean resultsScheduled;

    private static ServerList openList = ServerList.CLOSED;

    static {
        setProbe(new ServerConnection(), measurementThreads());
    }

    private ServerSorting() {

    }

    static boolean isEnabled() {
        return PatchSettings.isEnabled(KEY, true);
    }

    static void setEnabled(boolean enabled) {
        PatchSettings.setEnabled(KEY, enabled);
        onSettingsChanged();
    }

    static ServerOrder order() {
        return ServerOrder.LATENCY.name().equals(PatchSettings.getString(ORDER_KEY, null)) ? ServerOrder.LATENCY
                : ServerOrder.LOAD;
    }

    static void setOrder(ServerOrder order) {
        PatchSettings.setString(ORDER_KEY, order.name());
        onSettingsChanged();
    }

    static void setProbe(LatencyProbe probe, Executor executor) {
        measurements = new LatencyMeasurements(probe, executor, () -> MAIN_THREAD.post(ServerSorting::onResult));
        latencyOrder = new LatencyOrder(measurements);
    }

    public static void onListChanged() {
        openList = ServerList.CLOSED;
        measurements.stop();
        latencyOrder.reset();
        MAIN_THREAD.removeCallbacks(SHOW_RESULTS);
        resultsScheduled = false;
    }

    public static List<?> sortedItems(List<?> items, Object scrollState) {
        SETTINGS.observe();
        ORDER.observe();
        final ServerList list = isEnabled() ? ServerList.of(items, scrollState) : null;
        if (list == null) {
            return items;
        }
        openList = list;
        NETWORK_PATH.observe(Utils.getContext());
        final List<Object> byLoad = list.onlineFirst();
        if (order() == ServerOrder.LOAD) {
            return list.withServers(byLoad);
        }
        if (NETWORK_PATH.isDirect(Utils.getContext())) {
            for (Object row : list.servers) {
                final String address = HostServers.listedAddress(row);
                if (address != null) {
                    measurements.request(address);
                }
            }
        }
        return list.withServers(latencyOrder.sorted(byLoad));
    }

    public static void addSortButtons(Object header, Object composer) {
        SETTINGS.observe();
        ORDER.observe();
        final Context context = Utils.getContext();
        if (!isEnabled() || !openList.isBelow(header)) {
            return;
        }
        final SortButtons buttons = new SortButtons(context, order(), latencyAvailability(context));
        buttons.show(openList.startsWithHeader() ? 0f : PADDING_BELOW_INFO_CARD_DP, composer);
    }

    public static String caption(Object rowItem, String original) {
        SETTINGS.observe();
        final Object server = HostServers.server(rowItem);
        final Context context = Utils.getContext();
        if (server == null || original != null || !isEnabled()) {
            return original;
        }
        final String address = HostServers.entryAddress(server);
        if (address == null) {
            return null;
        }
        RESULTS.observe();
        NETWORK_PATH.observe(context);
        final boolean direct = NETWORK_PATH.isDirect(context);
        if (direct) {
            measurements.request(address);
        }
        final int latencyMs = measurements.latencyMs(address);
        return (direct || latencyMs != LatencyProbe.UNKNOWN) ? latencyText(context, latencyMs) : null;
    }

    private static String latencyText(Context context, int latencyMs) {
        return switch (latencyMs) {
            case LatencyProbe.UNKNOWN -> MenuStrings.text(context, "hx_protonvpn_latency_measuring", "… ms");
            case LatencyProbe.NO_ANSWER -> MenuStrings.text(context, "hx_protonvpn_latency_no_answer", "No answer");
            default -> MenuStrings.text(context, "hx_protonvpn_latency", "%1$d ms", latencyMs);
        };
    }

    private static LatencyAvailability latencyAvailability(Context context) {
        if (NETWORK_PATH.isDirect(context)) {
            return LatencyAvailability.AVAILABLE;
        }
        for (Object row : openList.servers) {
            final String address = HostServers.listedAddress(row);
            if (address != null && measurements.latencyMs(address) != LatencyProbe.UNKNOWN) {
                return LatencyAvailability.AVAILABLE;
            }
        }
        return NETWORK_PATH.isDirectAfterDisconnecting(context) ? LatencyAvailability.NEEDS_DISCONNECT
                : LatencyAvailability.UNAVAILABLE;
    }

    private static void onSettingsChanged() {
        latencyOrder.reset();
        if (!isEnabled()) {
            measurements.stop();
        }
        SETTINGS.redraw();
    }

    private static void onNetworkReplaced() {
        measurements.forgetResults();
        onPathChanged();
    }

    private static void onPathChanged() {
        measurements.stop();
        latencyOrder.reset();
        RESULTS.redraw();
        ORDER.redraw();
    }

    private static void onResult() {
        latencyOrder.onResults();
        showResultsSoon();
    }

    private static void showResultsSoon() {
        if (!resultsScheduled) {
            resultsScheduled = true;
            MAIN_THREAD.postDelayed(SHOW_RESULTS, RESULT_GROUP_MS);
        }
    }

    private static void showResults() {
        resultsScheduled = false;
        RESULTS.redraw();
        if (!latencyOrder.isUpdateDue()) {
            return;
        }
        if (openList.isScrolling()) {
            showResultsSoon();
            return;
        }
        latencyOrder.update(openList.servers);
        ORDER.redraw();
    }

    private static Executor measurementThreads() {
        final ThreadPoolExecutor threads = new ThreadPoolExecutor(PARALLEL_MEASUREMENTS, PARALLEL_MEASUREMENTS,
                IDLE_THREAD_SECONDS, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
        threads.allowCoreThreadTimeOut(true);
        return threads;
    }

}
