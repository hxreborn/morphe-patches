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
package app.hxreborn.extension.deepseek.chat.exportmarkdown;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Pattern;

public final class ChatMarkdown {

    static final int HEADING_MAX_CHARACTERS = 80;

    static final int FILE_HEADING_MAX_CHARACTERS = 60;

    static final int CLIPBOARD_MAX_BYTES = 500 * 1024;

    private static final String DEFAULT_HEADING = "Chat";

    private static final String USER_TITLE = "You";

    private static final String ASSISTANT_TITLE = "DeepSeek";

    private static final String FILTERED_PLACEHOLDER = "[Removed by the content filter]";

    private static final String UNFINISHED_NOTE = "[unfinished]";

    private static final String STAMP_PATTERN = "yyyy-MM-dd HH:mm";

    private static final String FILE_STAMP_PATTERN = "yyyyMMdd-HHmmss";

    private static final String FILE_EXTENSION = ".md";

    private static final Pattern UNSAFE_FILE_CHARACTERS = Pattern.compile("[\\\\/:*?\"<>|\\p{Cntrl}]");

    private static final Pattern LEADING_MARKS = Pattern.compile("^[#\\s]+");

    private static final Pattern EDGE_NEWLINES = Pattern.compile("^[\\r\\n]+|\\s+$");

    private static final Pattern FILE_EDGES = Pattern.compile("^[\\s.]+|[\\s.]+$");

    private ChatMarkdown() {
    }

    static String format(List<ExportedMessage> messages, String exported) {
        return format(heading(messages), messages, exported);
    }

    public static String format(String heading, List<ExportedMessage> messages, String exported) {
        StringBuilder markdown = new StringBuilder();
        markdown.append("# ").append(heading).append("\n\nExported ").append(exported).append('\n');
        for (ExportedMessage message : messages) {
            String body = body(message);
            if (body.isEmpty()) {
                continue;
            }
            markdown.append("\n## ").append(message.fromUser ? USER_TITLE : ASSISTANT_TITLE).append("\n\n")
                .append(body)
                .append('\n');
        }
        return markdown.toString();
    }

    public static String heading(List<ExportedMessage> messages) {
        for (ExportedMessage message : messages) {
            if (message.fromUser && message.state != MessageState.FILTERED) {
                String line = firstLine(message.text);
                if (!line.isEmpty()) {
                    return limit(line, HEADING_MAX_CHARACTERS);
                }
            }
        }
        return DEFAULT_HEADING;
    }

    static String fileName(String heading, long timeMillis, TimeZone zone) {
        return fileName(heading, timeMillis, zone, FILE_EXTENSION);
    }

    public static String fileName(String heading, long timeMillis, TimeZone zone, String extension) {
        String safe = FILE_EDGES.matcher(UNSAFE_FILE_CHARACTERS.matcher(heading).replaceAll("_")).replaceAll("");
        String limited = FILE_EDGES.matcher(limit(safe, FILE_HEADING_MAX_CHARACTERS)).replaceAll("");
        return (limited.isEmpty() ? DEFAULT_HEADING : limited) + "-" + format(FILE_STAMP_PATTERN, timeMillis, zone)
                + extension;
    }

    public static String stamp(long timeMillis, TimeZone zone) {
        return format(STAMP_PATTERN, timeMillis, zone);
    }

    static boolean fitsClipboard(String markdown) {
        return markdown.getBytes(StandardCharsets.UTF_8).length <= CLIPBOARD_MAX_BYTES;
    }

    public static String body(ExportedMessage message) {
        if (message.state == MessageState.FILTERED) {
            return FILTERED_PLACEHOLDER;
        }
        String text = EDGE_NEWLINES.matcher(message.text).replaceAll("");
        if (text.isEmpty()) {
            return "";
        }
        return (message.state == MessageState.UNFINISHED) ? text + "\n\n" + UNFINISHED_NOTE : text;
    }

    private static String firstLine(String text) {
        for (String line : text.split("\\r?\\n")) {
            String cleaned = LEADING_MARKS.matcher(line).replaceAll("").trim();
            if (!cleaned.isEmpty()) {
                return cleaned;
            }
        }
        return "";
    }

    public static String limit(String text, int maxCharacters) {
        if (text.codePointCount(0, text.length()) <= maxCharacters) {
            return text;
        }
        return text.substring(0, text.offsetByCodePoints(0, maxCharacters));
    }

    private static String format(String pattern, long timeMillis, TimeZone zone) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern, Locale.ROOT);
        formatter.setTimeZone(zone);
        return formatter.format(new Date(timeMillis));
    }

}
