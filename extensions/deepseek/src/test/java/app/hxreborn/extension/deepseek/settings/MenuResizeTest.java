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
package app.hxreborn.extension.deepseek.settings;

import android.content.res.Configuration;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class MenuResizeTest {

    private static final float FONT_SCALE = 1f;

    private static final float LARGER_FONT_SCALE = 1.3f;

    private static final int DENSITY_DPI = 420;

    private static final int LARGER_DENSITY_DPI = 480;

    @Test
    public void rebuildWhenFontOrDisplaySizeChanges() {
        Configuration built = configuration(FONT_SCALE, DENSITY_DPI);
        Assert.assertTrue(PatchesSettingsActivity.isResized(built, configuration(LARGER_FONT_SCALE, DENSITY_DPI)));
        Assert.assertTrue(PatchesSettingsActivity.isResized(built, configuration(FONT_SCALE, LARGER_DENSITY_DPI)));
    }

    @Test
    public void keepTheScreenWhenSizesStay() {
        Configuration built = configuration(FONT_SCALE, DENSITY_DPI);
        Assert.assertFalse(PatchesSettingsActivity.isResized(built, configuration(FONT_SCALE, DENSITY_DPI)));
    }

    private static Configuration configuration(float fontScale, int densityDpi) {
        Configuration configuration = new Configuration();
        configuration.fontScale = fontScale;
        configuration.densityDpi = densityDpi;
        return configuration;
    }

}
