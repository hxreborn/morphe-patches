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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.List;

import android.text.TextPaint;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class FittedWordsTest {

    private static final float MIN_SIZE = 8;

    private static final float MAX_SIZE = 10;

    private static final List<String> NAMES = Arrays.asList("Navami", "Chaturdashi");

    private static final TextPaint HALF_SIZE_WIDE_CHARACTERS = new TextPaint() {
        @Override
        public float measureText(String text) {
            return text.length() * getTextSize() / 2;
        }
    };

    private static FittedWords fit(List<String> words, float width) {
        return FittedWords.fit(words, width, MIN_SIZE, MAX_SIZE, HALF_SIZE_WIDE_CHARACTERS);
    }

    @Test
    public void wideCellKeepsLargestSize() {
        assertEquals(MAX_SIZE, fit(NAMES, 60).textSize(), 0);
    }

    @Test
    public void longestNameSetsOneSizeForAllNames() {
        FittedWords fitted = fit(NAMES, 49.5f);

        assertEquals(9, fitted.textSize(), 0.01f);
        assertEquals("Chaturdashi", fitted.lines("Chaturdashi"));
    }

    @Test
    public void narrowCellBreaksOnlyLongNames() {
        FittedWords fitted = fit(NAMES, 30);

        assertEquals("Chatur-\ndashi", fitted.lines("Chaturdashi"));
        assertEquals("Navami", fitted.lines("Navami"));
    }

    @Test
    public void indicNameNeverBreaksAfterVirama() {
        assertEquals("அமாவ\nஸ்யா", fit(Arrays.asList("அமாவஸ்யா"), 24).lines("அமாவஸ்யா"));
    }

    @Test
    public void unbreakableNameDoesNotFitNarrowCell() {
        assertNull(fit(Arrays.asList("Panchami"), 20));
    }

}
