/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.outlook.summarize.panel;

import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;

final class MarkdownText {

    private static final String MONOSPACE_FAMILY = "monospace";

    private static final String FENCE = "```";

    private static final String BOLD_MARK = "**";

    private static final char CODE_MARK = '`';

    private static final int MAX_HEADING_LEVEL = 6;

    private static final int MAX_FENCE_INDENT = 3;

    private static final char BULLET = (char) 0x2022;

    private static final String DASH_MARKER = "- ";

    private static final String STAR_MARKER = "* ";

    private MarkdownText() {
    }

    static CharSequence render(String markdown) {
        SpannableStringBuilder output = new SpannableStringBuilder();
        if (markdown == null) {
            return output;
        }
        String[] lines = markdown.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        int fenceLength = 0;
        int fenceIndent = 0;
        boolean firstLine = true;
        for (String line : lines) {
            String trimmed = line.trim();
            if (fenceLength == 0 && trimmed.startsWith(FENCE)
                    && trimmed.indexOf(CODE_MARK, codeMarkRun(trimmed, 0)) < 0) {
                fenceLength = codeMarkRun(trimmed, 0);
                fenceIndent = leadingSpaces(line);
                continue;
            }
            if (fenceLength > 0 && trimmed.length() >= fenceLength && codeMarkRun(trimmed, 0) == trimmed.length()
                    && leadingSpaces(line) <= Math.max(fenceIndent, MAX_FENCE_INDENT)) {
                fenceLength = 0;
                continue;
            }
            if (!firstLine) {
                output.append('\n');
            }
            firstLine = false;
            if (fenceLength > 0) {
                appendSpanned(output, line, new TypefaceSpan(MONOSPACE_FAMILY));
            } else {
                appendLine(output, line);
            }
        }
        return output;
    }

    private static void appendLine(SpannableStringBuilder output, String line) {
        int hashes = leadingHashes(line);
        if (hashes > 0) {
            int start = output.length();
            appendInline(output, line.substring(hashes + 1));
            setSpan(output, new StyleSpan(Typeface.BOLD), start, output.length());
        } else if (line.startsWith(DASH_MARKER) || line.startsWith(STAR_MARKER)) {
            output.append(BULLET).append(' ');
            appendInline(output, line.substring(DASH_MARKER.length()));
        } else {
            appendInline(output, line);
        }
    }

    private static int leadingSpaces(String line) {
        int count = 0;
        while (count < line.length() && line.charAt(count) == ' ') {
            count++;
        }
        return count;
    }

    private static int leadingHashes(String line) {
        int count = 0;
        while (count < line.length() && line.charAt(count) == '#') {
            count++;
        }
        boolean heading = count > 0 && count <= MAX_HEADING_LEVEL && count < line.length() && line.charAt(count) == ' ';
        return heading ? count : 0;
    }

    private static void appendInline(SpannableStringBuilder output, String text) {
        int index = 0;
        int plainStart = 0;
        while (index < text.length()) {
            if (text.startsWith(BOLD_MARK, index)) {
                int close = boldClose(text, index + BOLD_MARK.length());
                if (close > index + BOLD_MARK.length()) {
                    output.append(text, plainStart, index);
                    int start = output.length();
                    appendInline(output, text.substring(index + BOLD_MARK.length(), close));
                    setSpan(output, new StyleSpan(Typeface.BOLD), start, output.length());
                    index = close + BOLD_MARK.length();
                    plainStart = index;
                    continue;
                }
            } else if (text.charAt(index) == CODE_MARK) {
                int run = codeMarkRun(text, index);
                int close = closingCodeRun(text, index + run, run);
                if (close > index + run) {
                    output.append(text, plainStart, index);
                    appendSpanned(output, text.substring(index + run, close), new TypefaceSpan(MONOSPACE_FAMILY));
                    index = close + run;
                    plainStart = index;
                } else {
                    index += run;
                }
                continue;
            }
            index++;
        }
        output.append(text, plainStart, text.length());
    }

    private static int boldClose(String text, int from) {
        int index = from;
        while (index < text.length()) {
            if (text.startsWith(BOLD_MARK, index)) {
                return index;
            }
            if (text.charAt(index) == CODE_MARK) {
                int run = codeMarkRun(text, index);
                int close = closingCodeRun(text, index + run, run);
                index = (close > index + run) ? close + run : index + run;
                continue;
            }
            index++;
        }
        return -1;
    }

    private static int codeMarkRun(String text, int start) {
        int end = start;
        while (end < text.length() && text.charAt(end) == CODE_MARK) {
            end++;
        }
        return end - start;
    }

    private static int closingCodeRun(String text, int from, int length) {
        int index = text.indexOf(CODE_MARK, from);
        while (index >= 0) {
            int run = codeMarkRun(text, index);
            if (run == length) {
                return index;
            }
            index = text.indexOf(CODE_MARK, index + run);
        }
        return -1;
    }

    private static void appendSpanned(SpannableStringBuilder output, String text, Object span) {
        int start = output.length();
        output.append(text);
        setSpan(output, span, start, output.length());
    }

    private static void setSpan(SpannableStringBuilder output, Object span, int start, int end) {
        if (end > start) {
            output.setSpan(span, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

}
