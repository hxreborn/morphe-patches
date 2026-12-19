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
package app.hxreborn.extension.deepseek.wallpaper;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(manifest = Config.NONE, sdk = 28)
public final class WallpaperFitDrawTest {

    private static final int PICTURE_SIZE = 4;

    private static final int CANVAS_SIZE = 10;

    @Test
    public void topHalfPaintsOnlyTheUpperHalf() {
        Bitmap target = draw(WallpaperFit.TOP_HALF);

        Assert.assertEquals(Color.RED, target.getPixel(CANVAS_SIZE / 2, 1));
        Assert.assertEquals(Color.TRANSPARENT, target.getPixel(CANVAS_SIZE / 2, CANVAS_SIZE - 2));
    }

    @Test
    public void bottomHalfPaintsOnlyTheLowerHalf() {
        Bitmap target = draw(WallpaperFit.BOTTOM_HALF);

        Assert.assertEquals(Color.TRANSPARENT, target.getPixel(CANVAS_SIZE / 2, 1));
        Assert.assertEquals(Color.RED, target.getPixel(CANVAS_SIZE / 2, CANVAS_SIZE - 2));
    }

    private static Bitmap draw(WallpaperFit fit) {
        Bitmap picture = Bitmap.createBitmap(PICTURE_SIZE, PICTURE_SIZE, Bitmap.Config.ARGB_8888);
        picture.eraseColor(Color.RED);
        Bitmap target = Bitmap.createBitmap(CANVAS_SIZE, CANVAS_SIZE, Bitmap.Config.ARGB_8888);
        fit.draw(new Canvas(target), picture, CANVAS_SIZE, CANVAS_SIZE, new Paint());
        return target;
    }

}
