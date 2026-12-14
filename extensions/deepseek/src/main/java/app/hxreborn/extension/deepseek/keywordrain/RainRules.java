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
package app.hxreborn.extension.deepseek.keywordrain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

final class RainRules {

    static final int MAX_RULES = 10;

    static final int MAX_WORD = 40;

    static final int MAX_EMOJI = 8;

    static final int MAX_TEXT = MAX_RULES * (MAX_WORD + 2 * MAX_EMOJI + 2);

    private static final char SEPARATOR = '=';

    private static final String LINE_BREAK = "\n";

    private static final String SUMMARY_SEPARATOR = ", ";

    private final List<RainRule> rules;

    private RainRules(List<RainRule> rules) {
        this.rules = Collections.unmodifiableList(rules);
    }

    static RainRules parse(String text) {
        List<RainRule> parsed = new ArrayList<>();
        if (text == null) {
            return new RainRules(parsed);
        }
        for (String line : text.split("\\R")) {
            RainRule rule = parseLine(line);
            if (rule != null) {
                parsed.add(rule);
            }
            if (parsed.size() == MAX_RULES) {
                break;
            }
        }
        return new RainRules(parsed);
    }

    static List<Integer> rejectedLines(String text) {
        List<Integer> rejected = new ArrayList<>();
        if (text == null) {
            return rejected;
        }
        String[] lines = text.split("\\R");
        int accepted = 0;
        for (int index = 0; index < lines.length; index++) {
            if (lines[index].trim().isEmpty()) {
                continue;
            }
            if (accepted < MAX_RULES && parseLine(lines[index]) != null) {
                accepted++;
            } else {
                rejected.add(index + 1);
            }
        }
        return rejected;
    }

    private static RainRule parseLine(String line) {
        int separator = line.indexOf(SEPARATOR);
        if (separator < 0) {
            return null;
        }
        String word = line.substring(0, separator).trim();
        String emoji = line.substring(separator + 1).trim();
        boolean emojiFits = !emoji.isEmpty() && emoji.codePointCount(0, emoji.length()) <= MAX_EMOJI;
        if (word.isEmpty() || word.length() > MAX_WORD || !emojiFits) {
            return null;
        }
        return new RainRule(word, emoji);
    }

    String emojiFor(String prompt) {
        if (prompt == null || prompt.trim().isEmpty()) {
            return null;
        }
        String lowered = prompt.toLowerCase(Locale.ROOT);
        for (RainRule rule : this.rules) {
            if (lowered.contains(rule.word().toLowerCase(Locale.ROOT))) {
                return rule.emoji();
            }
        }
        return null;
    }

    boolean isEmpty() {
        return this.rules.isEmpty();
    }

    String toText() {
        StringBuilder text = new StringBuilder();
        for (RainRule rule : this.rules) {
            if (text.length() > 0) {
                text.append(LINE_BREAK);
            }
            text.append(rule.word()).append(SEPARATOR).append(rule.emoji());
        }
        return text.toString();
    }

    String summary() {
        StringBuilder summary = new StringBuilder();
        for (RainRule rule : this.rules) {
            if (summary.length() > 0) {
                summary.append(SUMMARY_SEPARATOR);
            }
            summary.append(rule.word()).append(' ').append(rule.emoji());
        }
        return summary.toString();
    }

}
