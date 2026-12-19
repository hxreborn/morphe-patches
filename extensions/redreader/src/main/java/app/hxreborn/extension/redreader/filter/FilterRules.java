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
package app.hxreborn.extension.redreader.filter;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class FilterRules {

    private final Map<FilterField, List<Pattern>> patterns = new EnumMap<>(FilterField.class);

    public FilterRules(Map<FilterField, String> text) {
        for (FilterField field : FilterField.values()) {
            String lines = text.get(field);
            this.patterns.put(field, compile((lines != null) ? lines : "", field));
        }
    }

    public boolean matches(Map<FilterField, String> post) {
        for (Map.Entry<FilterField, String> entry : post.entrySet()) {
            if (matches(this.patterns.get(entry.getKey()), entry.getValue())) {
                return true;
            }
        }
        return false;
    }

    private static boolean matches(List<Pattern> patterns, String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (Pattern pattern : patterns) {
            if (pattern.matcher(value).find()) {
                return true;
            }
        }
        return false;
    }

    private static List<Pattern> compile(String text, FilterField field) {
        List<Pattern> patterns = new ArrayList<>();
        String[] lines = text.split("\\r?\\n");
        for (int index = 0; index < lines.length; index++) {
            String rule = lines[index].trim();
            if (rule.isEmpty()) {
                continue;
            }
            boolean isRegex = rule.startsWith("/") && rule.endsWith("/") && rule.length() > 1;
            String expression = isRegex ? rule.substring(1, rule.length() - 1) : field.literalExpression(rule);
            if (expression.isEmpty()) {
                throw invalidRule(field, index, "enter a non-empty expression");
            }
            try {
                patterns.add(Pattern.compile(expression, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE));
            } catch (PatternSyntaxException ex) {
                throw invalidRule(field, index, "invalid regular expression");
            }
        }
        return patterns;
    }

    private static IllegalArgumentException invalidRule(FilterField field, int index, String reason) {
        return new IllegalArgumentException(
                field.name().toLowerCase(Locale.ROOT) + " line " + (index + 1) + ": " + reason);
    }

}
