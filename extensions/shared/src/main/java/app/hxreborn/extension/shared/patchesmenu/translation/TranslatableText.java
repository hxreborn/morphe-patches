/*
 * Copyright 2026 Morphe.
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from MorpheApp/morphe-manager:
 * https://github.com/MorpheApp/morphe-manager/commit/158e4305bad40e2424e165a9df6d3a767cb88f72
 * Commit 158e4305bad40e2424e165a9df6d3a767cb88f72 (2026-12-27),
 * app/src/main/java/app/morphe/manager/domain/translation/ContentTranslator.kt
 * Changed for this project in 2026.
 */
package app.hxreborn.extension.shared.patchesmenu.translation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TranslatableText {

    private static final String ZERO_WIDTH_SPACE = "\u200b";

    private static final String CODE_MARK = "`";

    private static final Pattern CODE_SPAN = Pattern.compile("`([^`]+)`");

    private static final Pattern NUMBER = Pattern
        .compile("(?<!\\w)(?:v?\\d+(?:\\.\\d+)+\\w*(?:[.-]\\w+)*|\\w*\\d\\w*)");

    private static final Pattern WORD = Pattern.compile("\\p{L}[\\p{L}\\p{N}]*");

    private static final List<String> FULL_STOPS = List.of(".", "\u3002");

    private TranslatableText() {
    }

    static String request(String source) {
        return source.replace(CODE_MARK, "");
    }

    static String clean(String translation) {
        return translation.replace(ZERO_WIDTH_SPACE, "").trim();
    }

    static String accept(String source, String answer) {
        String request = request(source);
        String translated = withoutAddedFullStop(request, answer);
        Matcher number = NUMBER.matcher(request);
        while (number.find()) {
            if (!containsNumber(translated, number.group())) {
                return source;
            }
        }
        String marked = markCode(source, translated);
        return (marked != null) ? restoreNameCasingOutsideCode(source, marked) : source;
    }

    private static String restoreNameCasingOutsideCode(String source, String marked) {
        StringBuilder restored = new StringBuilder();
        Matcher code = CODE_SPAN.matcher(marked);
        int position = 0;
        while (code.find()) {
            restored.append(restoreNameCasing(source, marked.substring(position, code.start()))).append(code.group());
            position = code.end();
        }
        return restored.append(restoreNameCasing(source, marked.substring(position))).toString();
    }

    private static String markCode(String source, String translated) {
        Set<String> contents = new HashSet<>();
        Matcher code = CODE_SPAN.matcher(source);
        while (code.find()) {
            contents.add(code.group(1));
        }
        if (contents.isEmpty()) {
            return translated;
        }
        List<String> longestFirst = new ArrayList<>(contents);
        Collections.sort(longestFirst, (first, second) -> second.length() - first.length());
        StringBuilder alternatives = new StringBuilder();
        for (String content : longestFirst) {
            alternatives.append((alternatives.length() > 0) ? "|" : "").append(Pattern.quote(content));
        }
        StringBuffer marked = new StringBuffer();
        Matcher found = Pattern.compile(alternatives.toString()).matcher(translated);
        while (found.find()) {
            contents.remove(found.group());
            found.appendReplacement(marked, Matcher.quoteReplacement(CODE_MARK + found.group() + CODE_MARK));
        }
        found.appendTail(marked);
        return contents.isEmpty() ? marked.toString() : null;
    }

    private static boolean containsNumber(String text, String number) {
        return Pattern.compile("(?<![\\d.])" + Pattern.quote(number) + "(?!\\.?\\d)").matcher(text).find();
    }

    static String restoreNameCasing(String source, String translated) {
        Map<String, String> names = new HashMap<>();
        Matcher word = WORD.matcher(source);
        while (word.find()) {
            String name = word.group();
            String lowercase = name.toLowerCase(Locale.ROOT);
            if (name.length() > 1 && !name.equals(lowercase)) {
                names.put(lowercase, name);
            }
        }
        StringBuilder restored = new StringBuilder();
        Matcher candidate = WORD.matcher(translated);
        int position = 0;
        while (candidate.find()) {
            String name = names.get(candidate.group().toLowerCase(Locale.ROOT));
            if (name != null) {
                restored.append(translated, position, candidate.start()).append(name);
                position = candidate.end();
            }
        }
        return restored.append(translated, position, translated.length()).toString();
    }

    static List<List<String>> chunks(List<String> texts, int maxChars) {
        List<List<String>> chunks = new ArrayList<>();
        List<String> chunk = new ArrayList<>();
        int size = 0;
        for (String text : texts) {
            if (!chunk.isEmpty() && size + text.length() > maxChars) {
                chunks.add(chunk);
                chunk = new ArrayList<>();
                size = 0;
            }
            chunk.add(text);
            size += text.length() + 1;
        }
        if (!chunk.isEmpty()) {
            chunks.add(chunk);
        }
        return chunks;
    }

    private static String withoutAddedFullStop(String request, String answer) {
        for (String fullStop : FULL_STOPS) {
            if (answer.length() > fullStop.length() && answer.endsWith(fullStop) && !request.endsWith(fullStop)) {
                return answer.substring(0, answer.length() - fullStop.length()).trim();
            }
        }
        return answer;
    }

}
