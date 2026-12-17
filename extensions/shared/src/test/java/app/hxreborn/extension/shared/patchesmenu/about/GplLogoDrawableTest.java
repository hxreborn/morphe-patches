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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.graphics.Path;
import android.graphics.RectF;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class GplLogoDrawableTest {

    private static RectF bounds(String data) {
        Path path = GplLogoDrawable.parseLayer(data);
        RectF bounds = new RectF();
        path.computeBounds(bounds, true);
        return bounds;
    }

    @Test
    public void markLayerFitsTheViewport() {
        RectF mark = bounds(GplLogoDrawable.MARK);

        Assertions.assertThat(mark.left).isGreaterThanOrEqualTo(0f);
        Assertions.assertThat(mark.top).isGreaterThanOrEqualTo(0f);
        Assertions.assertThat(mark.right).isLessThanOrEqualTo(GplLogoDrawable.VIEWPORT_WIDTH);
        Assertions.assertThat(mark.bottom).isLessThanOrEqualTo(GplLogoDrawable.VIEWPORT_HEIGHT);
        Assertions.assertThat(mark.width()).isGreaterThan(GplLogoDrawable.VIEWPORT_WIDTH / 2);
    }

    @Test
    public void lettersLayerFitsTheViewport() {
        RectF letters = bounds(GplLogoDrawable.LETTERS);

        Assertions.assertThat(letters.left).isGreaterThanOrEqualTo(0f);
        Assertions.assertThat(letters.right).isLessThanOrEqualTo(GplLogoDrawable.VIEWPORT_WIDTH);
        Assertions.assertThat(letters.bottom).isLessThanOrEqualTo(GplLogoDrawable.VIEWPORT_HEIGHT);
        Assertions.assertThat(letters.height()).isGreaterThan(0f);
    }

}
