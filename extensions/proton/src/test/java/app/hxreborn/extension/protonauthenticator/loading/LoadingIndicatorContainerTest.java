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
package app.hxreborn.extension.protonauthenticator.loading;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class LoadingIndicatorContainerTest {

    private static final int GRAY = 0xFF808080;

    private static final int ACCENT = 0xFF6D4AFF;

    private static final float MAX_CHROMA = 36f;

    private static final float LIGHT_TONE = 90f;

    private static final float DARK_TONE = 30f;

    private static final int LIGHT_CHANNEL_MIN = 200;

    private static final int DARK_CHANNEL_MAX = 110;

    @Test
    public void grayStaysNeutralAtDarkTone() {
        final int container = LoadingIndicatorContainer.toneWithMaxChroma(GRAY, MAX_CHROMA, DARK_TONE);

        assertEquals(Color.red(container), Color.green(container));
        assertEquals(Color.green(container), Color.blue(container));
    }

    @Test
    public void extremeTonesWithoutChromaGiveWhiteAndBlack() {
        assertEquals(Color.WHITE, LoadingIndicatorContainer.toneWithMaxChroma(ACCENT, 0f, 100f));
        assertEquals(Color.BLACK, LoadingIndicatorContainer.toneWithMaxChroma(ACCENT, 0f, 0f));
    }

    @Test
    public void lightToneTurnsAccentIntoPaleContainer() {
        final int container = LoadingIndicatorContainer.toneWithMaxChroma(ACCENT, MAX_CHROMA, LIGHT_TONE);

        assertTrue(Color.red(container) > LIGHT_CHANNEL_MIN);
        assertTrue(Color.green(container) > LIGHT_CHANNEL_MIN);
        assertTrue(Color.blue(container) > Color.green(container));
    }

    @Test
    public void darkToneTurnsAccentIntoDeepContainer() {
        final int container = LoadingIndicatorContainer.toneWithMaxChroma(ACCENT, MAX_CHROMA, DARK_TONE);

        assertTrue(Color.red(container) < DARK_CHANNEL_MAX);
        assertTrue(Color.green(container) < DARK_CHANNEL_MAX);
        assertTrue(Color.blue(container) > Color.green(container));
    }

}
