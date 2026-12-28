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
package app.hxreborn.extension.hinducalendar.widget;

import java.text.BreakIterator;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.text.TextPaint;

final class FittedWords {

    private static final List<String> LATIN_SECOND_PARTS = Collections
        .unmodifiableList(Arrays.asList("dashi", "daśī", "shirsha", "śira", "pada"));

    private static final String VIRAMAS = "\u094D\u09CD\u0ACD\u0BCD\u0C4D\u0CCD\u0D4D";

    private final float textSize;

    private final Map<String, String> brokenWords;

    private FittedWords(float textSize, Map<String, String> brokenWords) {
        this.textSize = textSize;
        this.brokenWords = brokenWords;
    }

    static FittedWords fit(Collection<String> words, float width, float minTextSize, float maxTextSize,
            TextPaint paint) {
        paint.setTextSize(maxTextSize);
        float widest = 0;
        for (String word : words) {
            widest = Math.max(widest, paint.measureText(word));
        }
        if (widest * minTextSize <= width * maxTextSize) {
            float textSize = (widest <= width) ? maxTextSize : maxTextSize * width / widest;
            return new FittedWords(textSize, Collections.<String, String>emptyMap());
        }
        return breakLongWords(words, width, minTextSize, paint);
    }

    float textSize() {
        return this.textSize;
    }

    String lines(String word) {
        String broken = this.brokenWords.get(word);
        return (broken != null) ? broken : word;
    }

    private static FittedWords breakLongWords(Collection<String> words, float width, float textSize, TextPaint paint) {
        paint.setTextSize(textSize);
        Map<String, String> brokenWords = new HashMap<>();
        for (String word : words) {
            if (paint.measureText(word) <= width) {
                continue;
            }
            String broken = breakWord(word, paint);
            for (String line : broken.split("\n")) {
                if (paint.measureText(line) > width) {
                    return null;
                }
            }
            brokenWords.put(word, broken);
        }
        return new FittedWords(textSize, brokenWords);
    }

    private static String breakWord(String word, TextPaint paint) {
        for (String part : LATIN_SECOND_PARTS) {
            int start = word.indexOf(part);
            if (start > 0) {
                return word.substring(0, start) + "-\n" + word.substring(start);
            }
        }
        return isLatin(word) ? word : breakNearMiddle(word, paint);
    }

    private static boolean isLatin(String word) {
        return word.charAt(0) < '\u0900';
    }

    private static String breakNearMiddle(String word, TextPaint paint) {
        String best = word;
        float bestWidth = Float.MAX_VALUE;
        BreakIterator characters = BreakIterator.getCharacterInstance();
        characters.setText(word);
        characters.first();
        for (int end = characters.next(); end < word.length(); end = characters.next()) {
            if (VIRAMAS.indexOf(word.charAt(end - 1)) >= 0) {
                continue;
            }
            String start = word.substring(0, end);
            String rest = word.substring(end);
            float width = Math.max(paint.measureText(start), paint.measureText(rest));
            if (width < bestWidth) {
                best = start + "\n" + rest;
                bestWidth = width;
            }
        }
        return best;
    }

}
