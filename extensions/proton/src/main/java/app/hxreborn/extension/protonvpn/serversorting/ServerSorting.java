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

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class ServerSorting {

    private static final long RESULT_GROUP_MS = 300L;

    private static final int PAGE_REQUESTS = 12;

    private static final int OMITTED_SCROLL_STATE = 0x4;

    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static final Runnable SHOW_RESULTS = ServerSorting::showResults;

    private static final RedrawSignal ROW_REDRAW = new RedrawSignal();

    private static final OpenList PAGE = new OpenList(ServerSortingSettings.COUNTRIES_ORDER_KEY, PAGE_REQUESTS);

    private static final OpenList SHEET = new OpenList(ServerSortingSettings.CITIES_ORDER_KEY, Integer.MAX_VALUE);

    private static LatencyMeasurements measurements;

    static {
        setProbe(new ServerConnection(), ServerConnection.threads());
        NetworkPathCallback.register(Utils.getContext(), () -> MAIN_THREAD.post(ServerSorting::restart));
    }

    private ServerSorting() {

    }

    static void setProbe(LatencyProbe probe, Executor executor) {
        measurements = new LatencyMeasurements(probe, executor, () -> MAIN_THREAD.post(ServerSorting::groupResults));
    }

    public static void onSheetChanged() {
        SHEET.reset();
        measurements.stop();
        PAGE.redraw();
        ROW_REDRAW.redraw();
    }

    public static List<?> sortedItems(List<?> items, Object scrollState, int omittedParameters) {
        final OpenList list = ((omittedParameters & OMITTED_SCROLL_STATE) != 0) ? PAGE : SHEET;
        return list.sorted(items, scrollState, measurements);
    }

    public static Object showTitles(Object header, Object onOpenInfo, Object composer) {
        final boolean shown = SHEET.showTitles(header, onOpenInfo, composer, measurements)
                || PAGE.showTitles(header, onOpenInfo, composer, measurements);
        return shown ? null : HostUi.info(header);
    }

    static boolean showsMetrics(Object rowItem) {
        ROW_REDRAW.observe();
        final Object server = HostServers.server(rowItem);
        return server != null && HostServers.isOnline(server) && ServerSortingSettings.isEnabled();
    }

    public static void showPlaceMetrics(Object rowItem, Object composer) {
        if (!HostServers.isServerRow(rowItem) && showsMetrics(rowItem)) {
            metrics(HostServers.server(rowItem)).show(0f, composer);
        }
    }

    public static boolean showServerMetrics(Object rowItem, Object composer) {
        final boolean shown = showsMetrics(rowItem);
        if (shown) {
            metrics(HostServers.server(rowItem)).show(RowMetrics.SERVER_END_DP, composer);
        }
        return shown;
    }

    public static void showTags(Object rowItem, Object composer) {
        if (HostServers.isServerRow(rowItem) && showsMetrics(rowItem)) {
            HostUi.tagRow(rowItem, composer);
        }
    }

    public static void fillTagRow(Object rowItem, Object composer) {
        final Object server = HostServers.server(rowItem);
        ServerTags.show(server, SHEET.isBestScored(server), composer);
    }

    static RowMetrics metrics(Object server) {
        final String address = HostServers.entryAddress(server);
        return new RowMetrics(Math.round(HostServers.load(server)),
                (address != null) ? latencyMs(address) : LatencyProbe.UNKNOWN);
    }

    private static int latencyMs(String address) {
        measurements.request(address);
        final int latencyMs = measurements.latencyMs(address);
        return (latencyMs == LatencyProbe.UNKNOWN && !measurements.isDue(address)) ? RowMetrics.MEASURING : latencyMs;
    }

    static void restart() {
        measurements.stop();
        measurements.useCurrentNetwork(Utils.getContext());
        SHEET.reset();
        PAGE.reset();
        SHEET.redraw();
        PAGE.redraw();
        ROW_REDRAW.redraw();
    }

    private static void groupResults() {
        MAIN_THREAD.removeCallbacks(SHOW_RESULTS);
        MAIN_THREAD.postAtTime(SHOW_RESULTS, (SystemClock.uptimeMillis() / RESULT_GROUP_MS + 1) * RESULT_GROUP_MS);
    }

    private static void showResults() {
        ROW_REDRAW.redraw();
        final boolean sheetSettled = SHEET.showResultsUnlessScrolling(measurements);
        final boolean pageSettled = PAGE.showResultsUnlessScrolling(measurements);
        if (!sheetSettled || !pageSettled) {
            groupResults();
        }
    }

}
