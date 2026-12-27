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
package app.hxreborn.extension.proton.settings;

import static org.junit.Assert.assertEquals;

import android.graphics.Insets;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

import app.hxreborn.extension.proton.PatchedBuild;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class PatchesSettingsActivityTest {

    private static final int SIDE_BAR_PX = 48;

    private static final int STATUS_BAR_PX = 24;

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void keepsTheMainMenuClearOfSideSystemBars() {
        final ViewGroup content = MenuViews.activity().findViewById(android.R.id.content);
        final View screen = content.getChildAt(0);

        screen.dispatchApplyWindowInsets(new WindowInsets.Builder()
            .setInsets(WindowInsets.Type.systemBars(), Insets.of(0, STATUS_BAR_PX, SIDE_BAR_PX, 0))
            .build());

        assertEquals(SIDE_BAR_PX, screen.getPaddingRight());
        assertEquals(STATUS_BAR_PX, screen.getPaddingTop());
    }

}
