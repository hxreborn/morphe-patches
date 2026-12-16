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
package app.hxreborn.extension.deepseek.wallpaper;

import android.graphics.Rect;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class WallpaperFitTest {

    private static final int SCREEN_WIDTH = 1080;

    private static final int SCREEN_HEIGHT = 2400;

    @Test
    public void fillCoversTheWholeScreen() {
        Assert.assertEquals(new Rect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT),
                WallpaperFit.FILL.destination(SCREEN_WIDTH, SCREEN_HEIGHT));
    }

    @Test
    public void topHalfCoversTheUpperHalf() {
        Assert.assertEquals(new Rect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT / 2),
                WallpaperFit.TOP_HALF.destination(SCREEN_WIDTH, SCREEN_HEIGHT));
    }

    @Test
    public void bottomHalfCoversTheLowerHalf() {
        Assert.assertEquals(new Rect(0, SCREEN_HEIGHT / 2, SCREEN_WIDTH, SCREEN_HEIGHT),
                WallpaperFit.BOTTOM_HALF.destination(SCREEN_WIDTH, SCREEN_HEIGHT));
    }

    @Test
    public void cropSidesOfAWidePictureOnATallScreen() {
        Rect crop = WallpaperFit.centerCrop(2000, 1000, new Rect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT));

        Assert.assertEquals(new Rect(775, 0, 1225, 1000), crop);
    }

    @Test
    public void cropTopAndBottomOfATallPictureOnAWideDestination() {
        Rect crop = WallpaperFit.centerCrop(1000, 2000, new Rect(0, 0, 1000, 500));

        Assert.assertEquals(new Rect(0, 750, 1000, 1250), crop);
    }

    @Test
    public void keepTheWholePictureWhenTheRatiosMatch() {
        Rect crop = WallpaperFit.centerCrop(540, 1200, new Rect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT));

        Assert.assertEquals(new Rect(0, 0, 540, 1200), crop);
    }

    @Test
    public void keepTheWholePictureForAnEmptyDestination() {
        Rect crop = WallpaperFit.centerCrop(800, 600, new Rect(0, 0, 0, 0));

        Assert.assertEquals(new Rect(0, 0, 800, 600), crop);
    }

    @Test
    public void keepOnePixelColumnForAnExtremelyTallDestination() {
        Rect crop = WallpaperFit.centerCrop(2000, 1, new Rect(0, 0, 1, 1000));

        Assert.assertEquals(new Rect(999, 0, 1000, 1), crop);
    }

    @Test
    public void keepOnePixelRowForAnExtremelyWideDestination() {
        Rect crop = WallpaperFit.centerCrop(1, 2000, new Rect(0, 0, 1000, 1));

        Assert.assertEquals(new Rect(0, 999, 1, 1000), crop);
    }

    @Test
    public void fallBackToFillForAnUnknownIndex() {
        Assert.assertEquals(WallpaperFit.FILL, WallpaperFit.fromIndex(7));
        Assert.assertEquals(WallpaperFit.FILL, WallpaperFit.fromIndex(-1));
        Assert.assertEquals(WallpaperFit.BOTTOM_HALF, WallpaperFit.fromIndex(2));
    }

}
