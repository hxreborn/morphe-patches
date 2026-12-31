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

    private static final float PADDING_BELOW_INFO_CARD_DP = 12f;

    private SortButtons() {

    }

    static void show(Context context, SortOrder shown, boolean latencyAvailable, boolean belowInfoCard,
            Object composer) {
        final String latencyLabel = latencyAvailable ? "hx_protonvpn_sort_lowest_latency"
                : "hx_protonvpn_sort_latency_vpn_on";
        showRow(Arrays.asList(button(context, "hx_protonvpn_sort_lowest_load", SortOrder.LOAD, shown, false),
                button(context, latencyLabel, SortOrder.LATENCY, shown, !latencyAvailable)),
                belowInfoCard ? PADDING_BELOW_INFO_CARD_DP : 0f, composer);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Object button(Context context, String label, SortOrder order, SortOrder shown, boolean dimmed) {
        final boolean selected = order == shown;
        final Object filter = Enum.valueOf((Class) filterType(), UNFILTERED);
        final Object onClick = Proxy.newProxyInstance(SortButtons.class.getClassLoader(),
                new Class<?>[] { clickType() }, new OrderClick(selected ? SortOrder.HOST : order));
        final int labelId = ResourceUtils.getIdentifier(context, ResourceType.STRING, label);
        return filterButton(filter, labelId, selected, dimmed, onClick);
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
