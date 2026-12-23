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
package app.hxreborn.extension.tradingview.theme;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hxreborn.extension.tradingview.WebAssets;

final class ChartFrameStyle {

    private static final int RGB_MASK = 0xFFFFFF;

    private static final int HEX_RADIX = 16;

    private static final Pattern HOST_COLOR = Pattern.compile("recolor\\(#([0-9a-f]{6})\\)");

    private ChartFrameStyle() {
    }

    static String script(HostColorMapper mapper) {
        Matcher hostColor = HOST_COLOR.matcher(WebAssets.CHART_FRAME_COLORS);
        StringBuffer sb = new StringBuffer();
        while (hostColor.find()) {
            int rgb = mapper.recolor(Integer.parseInt(hostColor.group(1), HEX_RADIX)) & RGB_MASK;
            hostColor.appendReplacement(sb, String.format(Locale.ROOT, "#%06x", rgb));
        }
        return hostColor.appendTail(sb).toString();
    }

}
