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
package app.hxreborn.extension.shared.patchesmenu.motion.letters;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Layout;

final class Letter {

    private static final int[][] JOINED_SCRIPTS = { { 0x0600, 0x109F }, { 0x1700, 0x1CFF }, { 0xA800, 0xABFF },
            { 0xFB50, 0xFDFF }, { 0xFE70, 0xFEFC }, { 0x10A00, 0x11FFF }, { 0x1E900, 0x1E95F } };

    final float left;

    final float baseline;

    private final char[] characters;

    private final int start;

    private final int length;

    private final boolean rightToLeft;

    private Letter(Layout layout, char[] characters, int start, int end) {
        this.characters = characters;
        this.start = start;
        this.length = end - start;
        this.rightToLeft = layout.isRtlCharAt(start);
        this.baseline = layout.getLineBaseline(layout.getLineForOffset(start));
        float leadingEdge = leadingEdge(layout, start, this.rightToLeft);
        this.left = this.rightToLeft ? leadingEdge - layout.getPaint().measureText(characters, start, this.length)
                : leadingEdge;
    }

    private static float leadingEdge(Layout layout, int offset, boolean rightToLeft) {
        int line = layout.getLineForOffset(offset);
        boolean pageRightToLeft = layout.getParagraphDirection(line) == Layout.DIR_RIGHT_TO_LEFT;
        boolean opensRun = offset == layout.getLineStart(line) || layout.isRtlCharAt(offset - 1) != rightToLeft;
        return (opensRun && rightToLeft != pageRightToLeft) ? layout.getSecondaryHorizontal(offset)
                : layout.getPrimaryHorizontal(offset);
    }

    static List<Letter> all(Layout layout) {
        String text = layout.getText().toString();
        char[] characters = text.toCharArray();
        List<Letter> letters = new ArrayList<>(characters.length);
        BreakIterator boundaries = BreakIterator.getCharacterInstance();
        boundaries.setText(text);
        int start = boundaries.first();
        for (int end = boundaries.next(); end != BreakIterator.DONE; end = boundaries.next()) {
            if (!Character.isWhitespace(characters[start])) {
                letters.add(new Letter(layout, characters, start, end));
            }
            start = end;
        }
        return letters;
    }

    static boolean lettersStandAlone(CharSequence text) {
        for (int index = 0; index < text.length(); index++) {
            int codePoint = Character.codePointAt(text, index);
            for (int[] script : JOINED_SCRIPTS) {
                if (codePoint >= script[0] && codePoint <= script[1]) {
                    return false;
                }
            }
        }
        return true;
    }

    boolean looksLike(Letter other) {
        if (this.length != other.length) {
            return false;
        }
        for (int index = 0; index < this.length; index++) {
            if (this.characters[this.start + index] != other.characters[other.start + index]) {
                return false;
            }
        }
        return true;
    }

    void draw(Canvas canvas, float x, float y, Paint paint) {
        canvas.drawTextRun(this.characters, this.start, this.length, this.start, this.length, x, y, this.rightToLeft,
                paint);
    }

}
