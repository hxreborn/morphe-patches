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
package app.hxreborn.extension.kick.download;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class Playlist {

    private static final String RENDITION_TAG = "#EXT-X-STREAM-INF:";

    private static final String BYTE_RANGE_TAG = "#EXT-X-BYTERANGE:";

    private static final String END_TAG = "#EXT-X-ENDLIST";

    private static final Pattern RESOLUTION = Pattern.compile("RESOLUTION=(\\d+)x(\\d+)");

    private final URI url;

    private final String[] lines;

    Playlist(String url, String text) {
        this.url = URI.create(url);
        this.lines = text.split("\\r?\\n");
    }

    String renditionUrl(int maxQuality) {
        String best = null;
        int bestQuality = 0;
        for (int i = 0; i < this.lines.length - 1; i++) {
            if (!this.lines[i].startsWith(RENDITION_TAG)) {
                continue;
            }
            int quality = quality(this.lines[i]);
            if (best == null || isCloser(quality, bestQuality, maxQuality)) {
                best = resolve(this.lines[i + 1]);
                bestQuality = quality;
            }
        }
        return best;
    }

    boolean isComplete() {
        for (String line : this.lines) {
            if (line.startsWith(END_TAG)) {
                return true;
            }
        }
        return false;
    }

    List<Segment> segments() {
        List<Segment> segments = new ArrayList<>();
        long offset = 0;
        long length = Segment.WHOLE_FILE;
        for (String line : this.lines) {
            if (line.startsWith(BYTE_RANGE_TAG)) {
                String[] range = line.substring(BYTE_RANGE_TAG.length()).split("@");
                length = Long.parseLong(range[0]);
                offset = Long.parseLong(range[1]);
            } else if (!line.isEmpty() && line.charAt(0) != '#') {
                segments.add(new Segment(resolve(line), offset, length));
                length = Segment.WHOLE_FILE;
            }
        }
        return segments;
    }

    private static boolean isCloser(int quality, int bestQuality, int maxQuality) {
        if (quality <= maxQuality) {
            return quality > bestQuality || bestQuality > maxQuality;
        }
        return quality < bestQuality;
    }

    private String resolve(String reference) {
        return this.url.resolve(reference).toString();
    }

    private static int quality(String rendition) {
        Matcher resolution = RESOLUTION.matcher(rendition);
        return resolution.find()
                ? Math.min(Integer.parseInt(resolution.group(1)), Integer.parseInt(resolution.group(2))) : 0;
    }

}
