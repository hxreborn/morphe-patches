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

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

@SuppressWarnings("unused")
public final class ServerSorting {

    private static final long RESULT_GROUP_MS = 300L;

    private static final int PAGE_REQUESTS = 12;

    private static final int OMITTED_SCROLL_STATE = 0x4;

    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static final Runnable SHOW_RESULTS = ServerSorting::showResults;

    private static final RedrawSignal CAPTIONS = new RedrawSignal();

    private static final OpenList PAGE = new OpenList(PAGE_REQUESTS);

    private static final OpenList SHEET = new OpenList(Integer.MAX_VALUE);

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
        CAPTIONS.redraw();
    }

    public static List<?> sortedItems(List<?> items, Object scrollState, int omittedParameters) {
        final OpenList list = ((omittedParameters & OMITTED_SCROLL_STATE) != 0) ? PAGE : SHEET;
        return list.sorted(items, scrollState, measurements);
    }

    public static void addSortButtons(Object header, Object composer) {
        if (!SHEET.addSortButtons(header, composer, measurements)) {
            PAGE.addSortButtons(header, composer, measurements);
        }
    }

    public static String caption(Object rowItem, String original) {
        CAPTIONS.observe();
        final Object server = HostServers.server(rowItem);
        if (server == null || original != null || !HostServers.isOnline(server) || !ServerSortingSettings.isEnabled()) {
            return original;
        }
        final Context context = Utils.getContext();
        final String address = HostServers.entryAddress(server);
        final String latency = (address != null) ? latency(address, context) : null;
        if (HostServers.isServerRow(rowItem)) {
            return latency;
        }
        final String load = MenuStrings.text(context, "hx_protonvpn_load", "Load %1$d%%",
                Math.round(HostServers.load(server)));
        return (latency != null) ? load + ", " + latency : load;
    }

    private static String latency(String address, Context context) {
        if (measurements.isDue(address)) {
            measurements.useCurrentNetwork(context);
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
        SHEET.reset();
        PAGE.reset();
        SHEET.redraw();
        PAGE.redraw();
        CAPTIONS.redraw();
    }

    private static void groupResults() {
        MAIN_THREAD.removeCallbacks(SHOW_RESULTS);
        MAIN_THREAD.postAtTime(SHOW_RESULTS, (SystemClock.uptimeMillis() / RESULT_GROUP_MS + 1) * RESULT_GROUP_MS);
    }

    private static void showResults() {
        CAPTIONS.redraw();
        final boolean sheetShown = SHEET.showResults(measurements);
        if (!PAGE.showResults(measurements) || !sheetShown) {
            groupResults();
        }
    }

}
