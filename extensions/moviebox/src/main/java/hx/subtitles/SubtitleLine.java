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
package hx.subtitles;

import java.util.Locale;
import java.util.regex.Pattern;

final class SubtitleLine {

    private static final Pattern BREAKS = Pattern.compile("(?:\\\\[Nn]|<br ?/?>|\\s)+");

    private static final Pattern MARKUP = Pattern.compile("<[^>]*>|\\{[^}]*\\}");

    private static final int SECOND_MS = 1000;

    private static final int MINUTE_SECONDS = 60;

    private static final int HOUR_SECONDS = 3600;

    final long startMs;

    private final String text;

    SubtitleLine(long startMs, String text) {
        this.startMs = startMs;
        this.text = text;
    }

    String label() {
        String singleLine = BREAKS.matcher(this.text).replaceAll(" ");
        String spoken = MARKUP.matcher(singleLine).replaceAll("").trim();
        return time() + "  " + spoken;
    }

    private String time() {
        long seconds = this.startMs / SECOND_MS;
        long hours = seconds / HOUR_SECONDS;
        long minutes = seconds % HOUR_SECONDS / MINUTE_SECONDS;
        long rest = seconds % MINUTE_SECONDS;
        return (hours > 0) ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, rest)
                : String.format(Locale.ROOT, "%d:%02d", minutes, rest);
    }

}
