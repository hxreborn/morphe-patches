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
package app.hxreborn.extension.tradingview.chart;

public enum ChartRefreshRate {

    EVERY_SECOND("Every second", 0),

    EVERY_2_SECONDS("Every 2 seconds", 2000),

    EVERY_5_SECONDS("Every 5 seconds", 5000),

    EVERY_10_SECONDS("Every 10 seconds", 10000);

    private final String label;

    private final int holdMillis;

    ChartRefreshRate(String label, int holdMillis) {
        this.label = label;
        this.holdMillis = holdMillis;
    }

    public String label() {
        return this.label;
    }

    String script() {
        return "window.hxChartRefreshMs=" + this.holdMillis;
    }

    public static ChartRefreshRate fromName(String name) {
        for (ChartRefreshRate rate : values()) {
            if (rate.name().equals(name)) {
                return rate;
            }
        }
        return EVERY_SECOND;
    }

}
