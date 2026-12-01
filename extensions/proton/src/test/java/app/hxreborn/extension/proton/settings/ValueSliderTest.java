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
package app.hxreborn.extension.proton.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public final class ValueSliderTest {

    private static final int GLASS_MINIMUM = 1;

    private static final int MAXIMUM = 25;

    private static final int DEFAULT = 7;

    private final List<Integer> written = new ArrayList<>();

    @Test
    public void progressStartsAtTheMinimumValue() {
        final ValueSlider slider = slider(GLASS_MINIMUM, 12, true);

        assertEquals(MAXIMUM - GLASS_MINIMUM, slider.max());
        assertEquals(11, slider.read(null));
        assertEquals(DEFAULT - GLASS_MINIMUM, slider.defaultValue());
    }

    @Test
    public void writingProgressReportsTheValueAboveTheMinimum() {
        final ValueSlider slider = slider(GLASS_MINIMUM, 12, true);

        slider.write(null, 3);

        assertEquals(Collections.singletonList(4), this.written);
    }

    @Test
    public void zeroReadsOffAndOtherValuesReadAgainstTheMaximum() {
        final ValueSlider slider = slider(0, 0, true);

        assertEquals("Off", slider.label(0));
        assertEquals("7 / 25", slider.label(7));
    }

    @Test
    public void disabledSliderIsUnsupported() {
        assertTrue(slider(0, 7, true).isSupported());
        assertFalse(slider(0, 7, false).isSupported());
    }

    private ValueSlider slider(int min, int value, boolean enabled) {
        return new ValueSlider(PatchesIcons.BLUR_MEDIUM, "Blur strength", min, MAXIMUM, DEFAULT, value, enabled,
                this.written::add);
    }

}
