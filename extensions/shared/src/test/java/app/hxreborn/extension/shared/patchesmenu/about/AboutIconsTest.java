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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class AboutIconsTest {

    private static final int SIZE_PX = 48;

    @Test
    public void everyIconDraws() {
        Drawable[] icons = { AboutIcons.info(Color.BLACK), AboutIcons.warning(Color.BLACK),
                AboutIcons.checkCircle(Color.BLACK), AboutIcons.checklist(Color.BLACK), AboutIcons.history(Color.BLACK),
                AboutIcons.bug(Color.BLACK), AboutIcons.heart(Color.BLACK), AboutIcons.sparkle(Color.BLACK),
                AboutIcons.wrench(Color.BLACK), AboutIcons.upArrow(Color.BLACK), AboutIcons.code(Color.BLACK),
                AboutIcons.copy(Color.BLACK), AboutIcons.chevron(Color.BLACK), AboutIcons.expand(Color.BLACK) };
        for (Drawable icon : icons) {
            Canvas canvas = new Canvas(Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888));
            icon.setBounds(0, 0, SIZE_PX, SIZE_PX);

            icon.draw(canvas);
        }
        Assertions.assertThat(icons).doesNotContainNull();
    }

}
