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

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;

import android.content.Context;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

final class SortButtons {

    private static final String UNFILTERED = "All";

    private final Context context;

    private final ServerOrder selected;

    private final LatencyAvailability latency;

    SortButtons(Context context, ServerOrder order, LatencyAvailability latency) {
        this.context = context;
        this.latency = latency;
        this.selected = (latency == LatencyAvailability.AVAILABLE) ? order : ServerOrder.LOAD;
    }

    void show(float topPaddingDp, Object composer) {
        final int loadLabel = labelId("hx_protonvpn_sort_lowest_load");
        final int latencyLabel = labelId(this.latency.labelName);
        if (loadLabel != 0 && latencyLabel != 0) {
            showRow(Arrays.asList(button(ServerOrder.LOAD, loadLabel, false),
                    button(ServerOrder.LATENCY, latencyLabel, this.latency != LatencyAvailability.AVAILABLE)),
                    topPaddingDp, composer);
        }
    }

    private int labelId(String name) {
        return ResourceUtils.getIdentifier(this.context, ResourceType.STRING, name);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private Object button(ServerOrder order, int labelId, boolean dimmed) {
        final Object filter = Enum.valueOf((Class) filterType(), UNFILTERED);
        final Object onClick = Proxy.newProxyInstance(SortButtons.class.getClassLoader(),
                new Class<?>[] { clickType() }, new OrderClick(order));
        return filterButton(filter, labelId, order == this.selected, dimmed, onClick);
    }

    static Class<?> filterType() {
        return null;
    }

    static Class<?> clickType() {
        return null;
    }

    static Object filterButton(Object filter, int labelId, boolean selected, boolean dimmed, Object onClick) {
        return null;
    }

    static void showRow(List<?> buttons, float topPaddingDp, Object composer) {

    }

}
