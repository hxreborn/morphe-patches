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
package app.hxreborn.extension.outlook.summarize.message;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class HtmlText {

    static final int MAX_INPUT_CHARS = 1_000_000;

    static final int MAX_OUTPUT_CHARS = 64_000;

    private static final int MAX_RAW_CHARS = 2 * MAX_OUTPUT_CHARS;

    private static final Set<String> SKIPPED_ELEMENTS = new HashSet<>(Arrays.asList("head", "style", "script"));

    private static final Set<String> LINE_ELEMENTS = new HashSet<>(Arrays.asList("br", "p", "div", "table", "ul", "ol",
            "h1", "h2", "h3", "h4", "h5", "h6", "blockquote", "hr", "section", "article", "header", "footer", "pre"));

    private static final Set<String> VOID_ELEMENTS = new HashSet<>(Arrays.asList("area", "base", "br", "col", "embed",
            "hr", "img", "input", "link", "meta", "source", "track", "wbr"));

    private static final List<String> HIDING_STYLES = Arrays.asList("display:none", "visibility:hidden");

    private static final String ROW_ELEMENT = "tr";

    private static final Set<String> CELL_ELEMENTS = new HashSet<>(Arrays.asList("td", "th"));

    private static final String LIST_ITEM_ELEMENT = "li";

    private static final String IMAGE_ELEMENT = "img";

    private static final String STYLE_ATTRIBUTE = "style";

    private static final String HIDDEN_ATTRIBUTE = "hidden";

    private static final String ALT_ATTRIBUTE = "alt";

    private static final String LIST_ITEM_PREFIX = "\n- ";

    private static final String COMMENT_START = "<!--";

    private static final String COMMENT_END = "-->";

    private static final String INVISIBLE_CHARACTERS = new String(
            new char[] { 0x00AD, 0x034F, 0x200B, 0x2060, 0xFEFF });

    private static final char ZERO_WIDTH_NON_JOINER = (char) 0x200C;

    private static final char ZERO_WIDTH_JOINER = (char) 0x200D;

    private static final char NO_BREAK_SPACE = (char) 0x00A0;

    private static final int MAX_ENTITY_LENGTH = 10;

    private static final int HEX_RADIX = 16;

    private static final int DECIMAL_RADIX = 10;

    private static final int UNKNOWN = -2;

    private static final int NOT_FOUND = -1;

    private static final Map<String, String> ENTITIES = new HashMap<>();

    static {
        ENTITIES.put("nbsp", " ");
        ENTITIES.put("amp", "&");
        ENTITIES.put("lt", "<");
        ENTITIES.put("gt", ">");
        ENTITIES.put("quot", "\"");
        ENTITIES.put("apos", "'");
        ENTITIES.put("zwnj", String.valueOf(ZERO_WIDTH_NON_JOINER));
        ENTITIES.put("zwj", String.valueOf(ZERO_WIDTH_JOINER));
        ENTITIES.put("shy", "");
        ENTITIES.put("hellip", character(0x2026));
        ENTITIES.put("mdash", character(0x2014));
        ENTITIES.put("ndash", character(0x2013));
        ENTITIES.put("lsquo", character(0x2018));
        ENTITIES.put("rsquo", character(0x2019));
        ENTITIES.put("ldquo", character(0x201C));
        ENTITIES.put("rdquo", character(0x201D));
        ENTITIES.put("bull", character(0x2022));
        ENTITIES.put("middot", character(0x00B7));
        ENTITIES.put("copy", character(0x00A9));
        ENTITIES.put("reg", character(0x00AE));
        ENTITIES.put("trade", character(0x2122));
        ENTITIES.put("euro", character(0x20AC));
        ENTITIES.put("pound", character(0x00A3));
    }

    private final String html;

    private final int end;

    private final StringBuilder text = new StringBuilder();

    private final Map<String, Integer> missingClosingFrom = new HashMap<>();

    private int position;

    private boolean truncated;

    private boolean quotesUnreliable;

    private int nextGreaterThan = UNKNOWN;

    private String hiddenName;

    private int hiddenDepth;

    private int hiddenStart;

    private HtmlText(String html) {
        this.html = html;
        this.end = Math.min(html.length(), MAX_INPUT_CHARS);
        this.truncated = html.length() > MAX_INPUT_CHARS;
    }

    static PlainText convert(String html) {
        if (html == null) {
            return new PlainText("", false);
        }
        HtmlText reader = new HtmlText(html);
        reader.read();
        String tidy = tidy(reader.text);
        if (tidy.length() <= MAX_OUTPUT_CHARS) {
            return new PlainText(tidy, reader.truncated);
        }
        return new PlainText(PlainText.prefix(tidy, MAX_OUTPUT_CHARS), true);
    }

    private static String character(int codePoint) {
        return String.valueOf((char) codePoint);
    }

    private void read() {
        while (this.position < this.end) {
            if (this.text.length() >= MAX_RAW_CHARS) {
                this.truncated = true;
                break;
            }
            char current = this.html.charAt(this.position);
            if (current == '<' && readMarkup()) {
                continue;
            }
            if (current == '&' && readEntity()) {
                continue;
            }
            appendCharacter(current);
            this.position++;
        }
        if (this.truncated && this.hiddenName != null) {
            this.text.setLength(this.hiddenStart);
        }
    }

    private void appendCharacter(char current) {
        if (!Character.isWhitespace(current)) {
            this.text.append(current);
        } else if (this.text.length() == 0 || this.text.charAt(this.text.length() - 1) != ' ') {
            this.text.append(' ');
        }
    }

    private boolean readMarkup() {
        if (this.html.startsWith(COMMENT_START, this.position)) {
            int commentEnd = this.html.indexOf(COMMENT_END, this.position + COMMENT_START.length());
            this.position = (commentEnd < 0 || commentEnd >= this.end) ? this.end : commentEnd + COMMENT_END.length();
            return true;
        }
        int nameStart = this.position + 1;
        boolean closing = nameStart < this.end && this.html.charAt(nameStart) == '/';
        if (closing) {
            nameStart++;
        }
        boolean declaration = nameStart < this.end && "!?".indexOf(this.html.charAt(nameStart)) >= 0;
        boolean named = nameStart < this.end && isAsciiLetter(this.html.charAt(nameStart));
        if (!named && !declaration) {
            return false;
        }
        int nameEnd = nameStart;
        while (named && nameEnd < this.end && Character.isLetterOrDigit(this.html.charAt(nameEnd))) {
            nameEnd++;
        }
        int tagEnd = findTagEnd(nameEnd);
        if (tagEnd < 0) {
            return false;
        }
        this.position = tagEnd + 1;
        if (!named) {
            return true;
        }
        String name = this.html.substring(nameStart, nameEnd).toLowerCase(Locale.ROOT);
        boolean empty = VOID_ELEMENTS.contains(name) || this.html.charAt(tagEnd - 1) == '/';
        if (closing) {
            if (name.equals(this.hiddenName) && --this.hiddenDepth == 0) {
                this.text.setLength(this.hiddenStart);
                this.hiddenName = null;
                return true;
            }
        } else if (this.hiddenName != null) {
            if (name.equals(this.hiddenName) && !empty) {
                this.hiddenDepth++;
            }
        } else if (isHidden(nameEnd, tagEnd)) {
            if (!empty) {
                this.hiddenName = name;
                this.hiddenDepth = 1;
                this.hiddenStart = this.text.length();
            }
            return true;
        }
        formatElement(name, closing, nameEnd, tagEnd);
        return true;
    }

    private void formatElement(String name, boolean closing, int attributesStart, int attributesEnd) {
        if (!closing && SKIPPED_ELEMENTS.contains(name)) {
            skipElement(name);
        } else if (LIST_ITEM_ELEMENT.equals(name)) {
            if (!closing) {
                this.text.append(LIST_ITEM_PREFIX);
            }
        } else if (ROW_ELEMENT.equals(name)) {
            if (closing) {
                this.text.append('\n');
            }
        } else if (LINE_ELEMENTS.contains(name)) {
            this.text.append('\n');
        } else if (CELL_ELEMENTS.contains(name)) {
            this.text.append(' ');
        } else if (IMAGE_ELEMENT.equals(name) && !closing) {
            appendAltText(attribute(ALT_ATTRIBUTE, attributesStart, attributesEnd));
        }
    }

    private void appendAltText(String alt) {
        if (alt == null) {
            return;
        }
        StringBuilder decoded = new StringBuilder(alt.length());
        int index = 0;
        while (index < alt.length()) {
            int next = (alt.charAt(index) == '&') ? appendEntity(alt, index, alt.length(), decoded) : NOT_FOUND;
            if (next < 0) {
                decoded.append(alt.charAt(index));
                index++;
            } else {
                index = next;
            }
        }
        if (decoded.toString().trim().isEmpty()) {
            return;
        }
        appendCharacter(' ');
        for (int character = 0; character < decoded.length(); character++) {
            appendCharacter(decoded.charAt(character));
        }
        appendCharacter(' ');
    }

    private boolean isHidden(int attributesStart, int attributesEnd) {
        if (attribute(HIDDEN_ATTRIBUTE, attributesStart, attributesEnd) != null) {
            return true;
        }
        String style = attribute(STYLE_ATTRIBUTE, attributesStart, attributesEnd);
        if (style == null) {
            return false;
        }
        StringBuilder compact = new StringBuilder(style.length());
        for (int index = 0; index < style.length(); index++) {
            char current = style.charAt(index);
            if (!Character.isWhitespace(current)) {
                compact.append(Character.toLowerCase(current));
            }
        }
        String normalized = compact.toString();
        for (String hiding : HIDING_STYLES) {
            if (normalized.contains(hiding)) {
                return true;
            }
        }
        return false;
    }

    private String attribute(String wanted, int from, int to) {
        int index = from;
        while (index < to) {
            char current = this.html.charAt(index);
            if (!isAttributeNameCharacter(current)) {
                index++;
                continue;
            }
            int nameStart = index;
            while (index < to && isAttributeNameCharacter(this.html.charAt(index))) {
                index++;
            }
            int nameEnd = index;
            index = skipWhitespace(index, to);
            String value = "";
            if (index < to && this.html.charAt(index) == '=') {
                index = skipWhitespace(index + 1, to);
                int valueStart = index;
                int valueEnd;
                char quote = (index < to) ? this.html.charAt(index) : 0;
                if (quote == '"' || quote == '\'') {
                    valueStart = index + 1;
                    valueEnd = valueStart;
                    while (valueEnd < to && this.html.charAt(valueEnd) != quote) {
                        valueEnd++;
                    }
                    index = Math.min(valueEnd + 1, to);
                } else {
                    while (index < to && !Character.isWhitespace(this.html.charAt(index))) {
                        index++;
                    }
                    valueEnd = index;
                }
                value = this.html.substring(valueStart, valueEnd);
            }
            if (nameEnd - nameStart == wanted.length()
                    && this.html.regionMatches(true, nameStart, wanted, 0, wanted.length())) {
                return value;
            }
        }
        return null;
    }

    private static boolean isAttributeNameCharacter(char character) {
        return !Character.isWhitespace(character) && character != '=' && character != '/' && character != '>';
    }

    private int skipWhitespace(int from, int to) {
        int index = from;
        while (index < to && Character.isWhitespace(this.html.charAt(index))) {
            index++;
        }
        return index;
    }

    private static boolean isAsciiLetter(char character) {
        return (character >= 'a' && character <= 'z') || (character >= 'A' && character <= 'Z');
    }

    private int findTagEnd(int from) {
        if (!this.quotesUnreliable) {
            char quote = 0;
            for (int index = from; index < this.end; index++) {
                char current = this.html.charAt(index);
                if (quote != 0) {
                    if (current == quote) {
                        quote = 0;
                    }
                } else if (current == '"' || current == '\'') {
                    quote = current;
                } else if (current == '>') {
                    return index;
                }
            }
            this.quotesUnreliable = true;
        }
        return nextGreaterThan(from);
    }

    private int nextGreaterThan(int from) {
        if (this.nextGreaterThan == NOT_FOUND || this.nextGreaterThan >= from) {
            return this.nextGreaterThan;
        }
        int found = this.html.indexOf('>', from);
        this.nextGreaterThan = (found < 0 || found >= this.end) ? NOT_FOUND : found;
        return this.nextGreaterThan;
    }

    private void skipElement(String name) {
        Integer missingFrom = this.missingClosingFrom.get(name);
        if (missingFrom != null && missingFrom <= this.position) {
            return;
        }
        String closingTag = "</" + name;
        int search = this.position;
        while (search < this.end) {
            int candidate = this.html.indexOf("</", search);
            if (candidate < 0 || candidate >= this.end) {
                break;
            }
            if (this.html.regionMatches(true, candidate, closingTag, 0, closingTag.length())) {
                int closeEnd = this.html.indexOf('>', candidate);
                this.position = (closeEnd < 0 || closeEnd >= this.end) ? this.end : closeEnd + 1;
                return;
            }
            search = candidate + 1;
        }
        this.missingClosingFrom.put(name, this.position);
    }

    private boolean readEntity() {
        int next = appendEntity(this.html, this.position, this.end, this.text);
        if (next < 0) {
            return false;
        }
        this.position = next;
        return true;
    }

    private static int appendEntity(String source, int start, int limit, StringBuilder out) {
        int searchEnd = Math.min(limit, start + MAX_ENTITY_LENGTH + 1);
        int semicolon = NOT_FOUND;
        for (int index = start + 1; index < searchEnd; index++) {
            if (source.charAt(index) == ';') {
                semicolon = index;
                break;
            }
        }
        if (semicolon < 0) {
            return NOT_FOUND;
        }
        String name = source.substring(start + 1, semicolon);
        String replacement = name.startsWith("#") ? numericEntity(name.substring(1)) : ENTITIES.get(name);
        if (replacement == null) {
            return NOT_FOUND;
        }
        out.append(replacement);
        return semicolon + 1;
    }

    private static String numericEntity(String digits) {
        boolean hex = digits.startsWith("x") || digits.startsWith("X");
        try {
            int codePoint = Integer.parseInt(hex ? digits.substring(1) : digits, hex ? HEX_RADIX : DECIMAL_RADIX);
            if (codePoint <= 0 || !Character.isValidCodePoint(codePoint)) {
                return null;
            }
            return new String(Character.toChars(codePoint));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String tidy(CharSequence raw) {
        StringBuilder tidy = new StringBuilder(raw.length());
        int pendingLineBreaks = 0;
        boolean pendingSpace = false;
        for (int index = 0; index < raw.length(); index++) {
            char current = raw.charAt(index);
            if (INVISIBLE_CHARACTERS.indexOf(current) >= 0) {
                continue;
            }
            if (current == ZERO_WIDTH_JOINER || current == ZERO_WIDTH_NON_JOINER) {
                boolean joins = pendingLineBreaks == 0 && !pendingSpace && tidy.length() > 0 && index + 1 < raw.length()
                        && isVisible(Character.codePointBefore(tidy, tidy.length()))
                        && isVisible(Character.codePointAt(raw, index + 1));
                if (joins) {
                    tidy.append(current);
                }
                continue;
            }
            if (current == '\n') {
                pendingLineBreaks++;
                pendingSpace = false;
            } else if (current == ' ' || current == NO_BREAK_SPACE) {
                pendingSpace = true;
            } else {
                if (tidy.length() > 0) {
                    if (pendingLineBreaks > 0) {
                        tidy.append((pendingLineBreaks > 1) ? "\n\n" : "\n");
                    } else if (pendingSpace) {
                        tidy.append(' ');
                    }
                }
                pendingLineBreaks = 0;
                pendingSpace = false;
                tidy.append(current);
            }
        }
        return tidy.toString();
    }

    private static boolean isVisible(int codePoint) {
        if (Character.isLetterOrDigit(codePoint)) {
            return true;
        }
        int type = Character.getType(codePoint);
        return type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK || type == Character.OTHER_SYMBOL
                || type == Character.MODIFIER_SYMBOL;
    }

}
