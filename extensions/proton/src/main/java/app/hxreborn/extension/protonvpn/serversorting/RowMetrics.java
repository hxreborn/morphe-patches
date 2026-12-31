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

import android.content.Context;
import android.content.res.Configuration;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class RowMetrics {

    static final int MEASURING = -3;

    static final float LATENCY_BAR_DP = 23f;

    static final float COLUMN_GAP_DP = 12f;

    static final float SERVER_END_DP = 48f;

    static final float NAME_GAP_DP = 8f;

    private static final float LOAD_BAR_DP = 44f;

    private static final float PERCENT_GAP_DP = 8f;

    private static final float WIDTH_WITH_LOAD_BAR_DP = 400f;

    private static final int[] SIGNAL_LIMITS_MS = { 200, 120, 50 };

    private static final int[] SIGNAL_ICONS = new int[SIGNAL_LIMITS_MS.length + 2];

    private static final int LATENCY = identifier(ResourceType.STRING, "hx_protonvpn_latency");

    private static final int LATENCY_MEASURING = identifier(ResourceType.STRING, "hx_protonvpn_latency_measuring");

    private static final int LATENCY_UNKNOWN = identifier(ResourceType.STRING, "hx_protonvpn_latency_unknown");

    static {
        for (int level = 0; level < SIGNAL_ICONS.length; level++) {
            SIGNAL_ICONS[level] = identifier(ResourceType.DRAWABLE, "hx_protonvpn_signal_" + level);
        }
    }

    final int loadPercent;

    final int latencyMs;

    RowMetrics(int loadPercent, int latencyMs) {
        this.loadPercent = loadPercent;
        this.latencyMs = latencyMs;
    }

    public static int latencyText(int latencyMs) {
        if (latencyMs >= 0) {
            return LATENCY;
        }
        return (latencyMs == MEASURING) ? LATENCY_MEASURING : LATENCY_UNKNOWN;
    }

    static int signalIcon(int latencyMs) {
        return SIGNAL_ICONS[signalLevel(latencyMs)];
    }

    static int signalLevel(int latencyMs) {
        if (latencyMs < 0) {
            return 0;
        }
        int level = 1;
        for (int limitMs : SIGNAL_LIMITS_MS) {
            level += (latencyMs <= limitMs) ? 1 : 0;
        }
        return level;
    }

    private static int identifier(ResourceType type, String name) {
        return ResourceUtils.getIdentifier(Utils.getContext(), type, name);
    }

    static float loadBarDp(Context context) {
        final Configuration configuration = context.getResources().getConfiguration();
        return (configuration.screenWidthDp >= WIDTH_WITH_LOAD_BAR_DP * configuration.fontScale) ? LOAD_BAR_DP : 0f;
    }

    void show(float endDp, Object composer) {
        HostUi.latency(this.latencyMs, HostUi.padding(HostUi.modifier(), NAME_GAP_DP, 0f, 0f, 0f), composer);
        if (loadBarDp(Utils.getContext()) > 0) {
            HostUi.load(this.loadPercent, HostUi.padding(HostUi.modifier(), COLUMN_GAP_DP, 0f, endDp, 0f), composer);
        } else {
            HostUi.loadWithoutBar(this.loadPercent,
                    HostUi.padding(HostUi.modifier(), COLUMN_GAP_DP - PERCENT_GAP_DP, 0f, endDp, 0f), composer);
        }
    }

    public static void showSignal(int latencyMs, Object composer) {
        HostUi.icon(signalIcon(latencyMs), null, HostUi.modifier(), HostUi.NO_TINT, composer);
    }

}
