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
package app.hxreborn.extension.shared.patchesmenu;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SearchText {

    private static final char SOFT_HYPHEN = '-';

    private static final int FIRST_CJK = 0x2E80;

    private static final int LAST_CJK = 0x9FFF;

    private static final int FIRST_HANGUL = 0xAC00;

    private static final int LAST_HANGUL = 0xD7A3;

    private static final int MIN_INSIDE_LENGTH = 4;

    private static final int MIN_NEAR_LENGTH = 5;

    private static final int MIN_TWO_TYPOS_LENGTH = 8;

    private static final int MIN_NEAR_PREFIX_LENGTH = 3;

    private final String folded;

    private final int[] sourceIndexes;

    public SearchText(String source) {
        String text = (source != null) ? source : "";
        StringBuilder folding = new StringBuilder(text.length());
        List<Integer> indexes = new ArrayList<>(text.length());
        for (int index = 0; index < text.length(); index++) {
            String letters = Normalizer.normalize(text.substring(index, index + 1), Normalizer.Form.NFD)
                .toLowerCase(Locale.ROOT);
            for (int part = 0; part < letters.length(); part++) {
                if (Character.getType(letters.charAt(part)) != Character.NON_SPACING_MARK) {
                    folding.append(letters.charAt(part));
                    indexes.add(index);
                }
            }
        }
        this.folded = folding.toString();
        this.sourceIndexes = new int[indexes.size()];
        for (int index = 0; index < this.sourceIndexes.length; index++) {
            this.sourceIndexes[index] = indexes.get(index);
        }
    }

    public boolean matches(String query) {
        for (String word : new SearchText(query).words()) {
            if (starts(word).isEmpty() && inside(word).isEmpty() && near(word).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    List<String> words() {
        List<String> words = new ArrayList<>();
        for (int start = nextWord(0); start < this.folded.length(); start = nextWord(wordEnd(start))) {
            words.add(this.folded.substring(start, wordEnd(start)));
        }
        return words;
    }

    List<TextRange> find(String word, MatchPrecision precision) {
        return switch (precision) {
            case STARTS -> starts(word);
            case INSIDE -> inside(word);
            case NEAR -> near(word);
        };
    }

    private List<TextRange> starts(String word) {
        List<TextRange> ranges = new ArrayList<>();
        for (int start = 0; start < this.folded.length(); start++) {
            if (!startsWord(start)) {
                continue;
            }
            int end = matchEnd(start, word);
            if (end > start) {
                ranges.add(range(start, end));
            }
        }
        return ranges;
    }

    private int matchEnd(int start, String word) {
        int position = start;
        int matched = 0;
        while (matched < word.length() && position < this.folded.length()) {
            char character = this.folded.charAt(position);
            if (character == word.charAt(matched)) {
                matched++;
            } else if (matched == 0 || (character != SOFT_HYPHEN && !Character.isWhitespace(character))) {
                return start;
            }
            position++;
        }
        return (matched == word.length()) ? position : start;
    }

    private List<TextRange> inside(String word) {
        List<TextRange> ranges = new ArrayList<>();
        if (word.length() < MIN_INSIDE_LENGTH) {
            return ranges;
        }
        for (int start = this.folded.indexOf(word); start >= 0; start = this.folded.indexOf(word, start + 1)) {
            ranges.add(range(start, start + word.length()));
        }
        return ranges;
    }

    private List<TextRange> near(String word) {
        List<TextRange> ranges = new ArrayList<>();
        if (word.length() < MIN_NEAR_LENGTH) {
            return ranges;
        }
        int allowed = (word.length() < MIN_TWO_TYPOS_LENGTH) ? 1 : 2;
        for (int start = nextWord(0); start < this.folded.length(); start = nextWord(wordEnd(start))) {
            int end = wordEnd(start);
            if (this.folded.charAt(start) == word.charAt(0)
                    && isNear(this.folded.substring(start, end), word, allowed)) {
                ranges.add(range(start, end));
            }
        }
        return ranges;
    }

    private static boolean isNear(String candidate, String word, int allowed) {
        int longest = Math.min(candidate.length(), word.length() + allowed);
        for (int length = Math.max(MIN_NEAR_PREFIX_LENGTH, word.length() - allowed); length <= longest; length++) {
            if (editDistance(candidate.substring(0, length), word) <= allowed) {
                return true;
            }
        }
        return false;
    }

    private static int editDistance(String first, String second) {
        int[][] distances = new int[first.length() + 1][second.length() + 1];
        for (int row = 0; row <= first.length(); row++) {
            for (int column = 0; column <= second.length(); column++) {
                if (row == 0 || column == 0) {
                    distances[row][column] = row + column;
                    continue;
                }
                int substitution = (first.charAt(row - 1) == second.charAt(column - 1)) ? 0 : 1;
                int distance = Math.min(distances[row - 1][column - 1] + substitution,
                        1 + Math.min(distances[row - 1][column], distances[row][column - 1]));
                if (row > 1 && column > 1 && first.charAt(row - 1) == second.charAt(column - 2)
                        && first.charAt(row - 2) == second.charAt(column - 1)) {
                    distance = Math.min(distance, 1 + distances[row - 2][column - 2]);
                }
                distances[row][column] = distance;
            }
        }
        return distances[first.length()][second.length()];
    }

    private boolean startsWord(int index) {
        char character = this.folded.charAt(index);
        return Character.isLetterOrDigit(character)
                && (index == 0 || !Character.isLetterOrDigit(this.folded.charAt(index - 1)) || isCjk(character));
    }

    private int nextWord(int from) {
        int index = from;
        while (index < this.folded.length() && !Character.isLetterOrDigit(this.folded.charAt(index))) {
            index++;
        }
        return index;
    }

    private int wordEnd(int start) {
        int index = start;
        while (index < this.folded.length() && Character.isLetterOrDigit(this.folded.charAt(index))) {
            index++;
        }
        return index;
    }

    private TextRange range(int start, int end) {
        return new TextRange(this.sourceIndexes[start], this.sourceIndexes[end - 1] + 1);
    }

    private static boolean isCjk(char character) {
        return (character >= FIRST_CJK && character <= LAST_CJK)
                || (character >= FIRST_HANGUL && character <= LAST_HANGUL);
    }

}
