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
package hx.loopback;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.net.Uri;

final class LoopbackRequest {

    static final String ORIGIN_PARAMETER = "origin";

    static final String ORIGIN_SIZE_PARAMETER = "size";

    static final String RESOURCE_ID_PARAMETER = "resourceId";

    static final String DOWNLOAD_PARAMETER = "download";

    private static final int MAX_HEAD_BYTES = 8192;

    private static final byte[] HEAD_END = "\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1);

    private static final String RANGE_HEADER = "Range:";

    private static final Pattern PATH = Pattern.compile("^/dash/(\\d{1,19})/(\\d{1,9})/(\\d{1,9})/(\\d{1,9})\\.mp4$");

    private static final Pattern CDN_PATH = Pattern
        .compile("^/cdn/(\\d{1,19})/(\\d{1,9})/(\\d{1,9})/([A-Za-z0-9_-]{1,64}\\.(?:mpd|m4s|mp4))$");

    private static final char DEL = 0x7F;

    final boolean headOnly;

    final String path;

    final String subjectId;

    final int season;

    final int episode;

    final int height;

    final String cdnFileName;

    final String origin;

    final long originSize;

    final String resourceId;

    final boolean download;

    final RangeHeader range;

    @SuppressWarnings("DataFlowIssue")
    private LoopbackRequest(boolean headOnly, Matcher pathMatch, Uri uri, RangeHeader range) {
        this.headOnly = headOnly;
        this.path = pathMatch.group();
        this.subjectId = pathMatch.group(1);
        this.season = Integer.parseInt(pathMatch.group(2));
        this.episode = Integer.parseInt(pathMatch.group(3));
        this.cdnFileName = (pathMatch.pattern() == CDN_PATH) ? pathMatch.group(4) : null;
        this.height = (this.cdnFileName == null) ? Integer.parseInt(pathMatch.group(4)) : 0;
        this.origin = validOrigin(uri.getQueryParameter(ORIGIN_PARAMETER));
        this.originSize = parseSize(uri.getQueryParameter(ORIGIN_SIZE_PARAMETER));
        this.resourceId = uri.getQueryParameter(RESOURCE_ID_PARAMETER);
        this.download = uri.getQueryParameter(DOWNLOAD_PARAMETER) != null;
        this.range = range;
    }

    static String readHead(InputStream in) throws IOException {
        byte[] head = new byte[MAX_HEAD_BYTES];
        int length = 0;
        while (length < head.length) {
            int next = in.read();
            if (next < 0) {
                break;
            }
            head[length++] = (byte) next;
            if (endsWithHeadEnd(head, length)) {
                return new String(head, 0, length - HEAD_END.length, StandardCharsets.ISO_8859_1);
            }
        }
        throw new IOException("request head missing or over " + MAX_HEAD_BYTES + " bytes");
    }

    static LoopbackRequest parse(String head) {
        String[] lines = head.split("\r\n");
        String[] request = lines[0].split(" ");
        if (request.length < 2) {
            return null;
        }
        boolean headOnly = "HEAD".equals(request[0]);
        Uri uri = Uri.parse("http://127.0.0.1" + request[1]);
        String requestPath = uri.getPath();
        if (requestPath == null || !(headOnly || "GET".equals(request[0]))) {
            return null;
        }
        Matcher path = CDN_PATH.matcher(requestPath);
        if (!path.matches()) {
            path = PATH.matcher(requestPath);
        }
        if (!path.matches()) {
            return null;
        }
        return new LoopbackRequest(headOnly, path, uri, RangeHeader.parse(findRange(lines)));
    }

    boolean startsAtBeginning() {
        return this.range == null || this.range.first == 0;
    }

    boolean isPartial() {
        return this.range != null;
    }

    ByteRange rangeWithin(long length) {
        return (this.range != null) ? this.range.within(length) : new ByteRange(0, length - 1);
    }

    private static boolean endsWithHeadEnd(byte[] head, int length) {
        if (length < HEAD_END.length) {
            return false;
        }
        for (int i = 0; i < HEAD_END.length; i++) {
            if (head[length - HEAD_END.length + i] != HEAD_END[i]) {
                return false;
            }
        }
        return true;
    }

    private static String findRange(String[] lines) {
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].regionMatches(true, 0, RANGE_HEADER, 0, RANGE_HEADER.length())) {
                return lines[i].substring(RANGE_HEADER.length()).trim();
            }
        }
        return null;
    }

    private static String validOrigin(String origin) {
        if (origin == null || !(origin.startsWith("http://") || origin.startsWith("https://"))) {
            return null;
        }
        for (int i = 0; i < origin.length(); i++) {
            char c = origin.charAt(i);
            if (c <= ' ' || c >= DEL) {
                return null;
            }
        }
        return origin;
    }

    private static long parseSize(String value) {
        if (value == null) {
            return 0;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

}
