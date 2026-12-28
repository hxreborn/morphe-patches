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
package app.hxreborn.extension.protonpass.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.RecordingSettingsScreen;
import app.hxreborn.extension.protonpass.autofill.SaveExclusions;
import app.hxreborn.extension.protonpass.layout.LayoutComponents;

@RunWith(RobolectricTestRunner.class)
public final class PassSettingsTest {

    private final RecordingSettingsScreen screen = new RecordingSettingsScreen();

    @Test
    public void unpatchedBuildAddsNoRowAndNoName() {
        final PassSettings settings = new PassSettings();

        assertTrue(this.screen.rowsFrom(settings, "layout").isEmpty());
        assertTrue(settings.appliedPatchIcons().isEmpty());
    }

    @Test
    @Config(shadows = { PatchedBuild.Pass.class })
    public void patchedBuildListsThePromotionAndAccountPatches() {
        assertEquals(Arrays.asList("Hide promotional messages", "Remove free accounts limit"),
                new ArrayList<>(new PassSettings().appliedPatchIcons().keySet()));
    }

    @Test
    @Config(shadows = { LayoutShadow.class })
    public void patchedBuildAddsTheLayoutRowsInOrder() {
        final PassSettings settings = new PassSettings();

        this.screen.rowsFrom(settings, "layout");

        assertEquals(Arrays.asList("Hide Help center", "Hide Spread the word", "Hide About"), this.screen.titles());
        assertEquals(Arrays.asList(PatchesIcons.HELP, PatchesIcons.SHARE, PatchesIcons.POLICY), this.screen.icons());
        assertTrue(settings.hasLayoutComponents());
    }

    @Test
    @Config(shadows = { SaveExclusionsShadow.class })
    public void patchedBuildAddsTheNeverSaveRow() {
        this.screen.rowsFrom(new PassSettings(), "general");

        assertEquals(Collections.singletonList(PatchesIcons.KEY_OFF), this.screen.icons());
    }

    @org.robolectric.annotation.Implements(SaveExclusions.class)
    @SuppressWarnings("unused")
    public static final class SaveExclusionsShadow {

        @org.robolectric.annotation.Implementation
        public static boolean isPatched() {
            return true;
        }

    }

    @org.robolectric.annotation.Implements(LayoutComponents.class)
    @SuppressWarnings("unused")
    public static final class LayoutShadow {

        @org.robolectric.annotation.Implementation
        public static boolean isPatched() {
            return true;
        }

        @org.robolectric.annotation.Implementation
        public static boolean hasSpreadTheWord() {
            return true;
        }

    }

}
