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
package app.hxreborn.extension.protonvpn.country.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.protonvpn.country.OwnCountry;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { PatchedBuild.Vpn.class })
public final class MapStyleTest {

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void remembersTheChosenStyle() {
        MapStyle.select(MapStyle.TOUR);

        assertEquals(MapStyle.TOUR, MapStyle.current());
    }

    @Test
    public void spinsTheGlobeUntilAStyleIsChosen() {
        assertEquals(MapStyle.GLOBE, MapStyle.current());
        assertEquals(MapStyle.GLOBE, MapStyle.fromName("unknown"));
    }

    @Test
    @Config(sdk = 28)
    public void staysStillWhereTheMapCannotBeBent() {
        assertEquals(MapStyle.STILL, MapStyle.current());
    }

    @Test
    public void leavesTheMapToTheAppWhenStillOrNothingIsHidden() {
        HiddenMap.setColors(0, 1, 2, 3);
        final View view = new View(RuntimeEnvironment.getApplication());
        final Canvas canvas = new Canvas(Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888));

        OwnCountry.setHidden(false);
        assertFalse(HiddenMap.draw(view, canvas));

        OwnCountry.setHidden(true);
        MapStyle.select(MapStyle.STILL);
        assertFalse(HiddenMap.draw(view, canvas));
    }

    @Test
    public void leavesTheMapToTheAppWhenItsFileCannotBeRead() throws InterruptedException {
        HiddenMap.setColors(0, 1, 2, 3);
        final View view = new View(RuntimeEnvironment.getApplication());
        final Canvas canvas = new Canvas(Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888));

        boolean drawn = HiddenMap.draw(view, canvas);
        for (int attempt = 0; drawn && attempt < 100; attempt++) {
            Thread.sleep(20);
            drawn = HiddenMap.draw(view, canvas);
        }

        assertFalse(drawn);
    }

}
