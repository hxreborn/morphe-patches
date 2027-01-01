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
package app.hxreborn.extension.proton.accent;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;

import android.view.View;
import android.widget.SeekBar;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.MenuViews;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
        PatchedBuild.Applied.class, PatchedBuild.VpnBinding.class })
public final class AccentColorDialogTest {

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    private static SeekBar openSlider(String preset, String name) {
        AccentColor.setPreset(preset);
        AccentColorDialog.show(MenuViews.activity(), () -> {
        });

        final ArrayList<View> sliders = new ArrayList<>();
        ShadowDialog.getLatestDialog()
            .getWindow()
            .getDecorView()
            .findViewsWithText(sliders, name, View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
        return (SeekBar) sliders.get(0);
    }

    @Test
    public void fullBrightnessPresetOpensWithTheSliderAtTheEnd() {
        final SeekBar brightness = openSlider("#FF0000", "Brightness");

        assertEquals(brightness.getMax(), brightness.getProgress());
    }

    @Test
    public void darkPresetOpensWithTheSliderAtItsBrightness() {
        assertEquals(25, openSlider("#0040BF", "Brightness").getProgress());
        assertEquals(0, openSlider("#000080", "Brightness").getProgress());
    }

    @Test
    public void sliderKeepsRoomForTheThumbAtBothEnds() {
        final SeekBar brightness = openSlider("#000080", "Brightness");

        assertEquals(16, brightness.getPaddingLeft());
        assertEquals(16, brightness.getPaddingRight());
    }

    @Test
    public void savedHueAndSaturationOpenAtTheirValues() {
        assertEquals(220, openSlider("#0055FF", "Hue").getProgress());
        assertEquals(30, openSlider("#FF8080", "Saturation").getProgress());
    }

}
