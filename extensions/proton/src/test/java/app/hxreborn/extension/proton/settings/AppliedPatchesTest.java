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

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public final class AppliedPatchesTest {

    private static int assertEveryAccessor(boolean expected) throws ReflectiveOperationException {
        int accessors = 0;
        for (Method method : AppliedPatches.class.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers()) && Modifier.isStatic(method.getModifiers())
                    && method.getParameterCount() == 0 && method.getReturnType() == boolean.class) {
                assertEquals(method.getName(), expected, method.invoke(null));
                accessors++;
            }
        }
        return accessors;
    }

    @Test
    public void unpatchedBuildListsNoAppliedPatch() {
        assertTrue(AppliedPatches.iconsByName().isEmpty());
    }

    @Test
    public void everyAccessorReportsUnpatched() throws ReflectiveOperationException {
        assertTrue(assertEveryAccessor(false) > 0);
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void patchedBuildListsTheSharedPatchesInDisplayOrder() {
        // when
        List<String> names = new ArrayList<>(AppliedPatches.iconsByName().keySet());

        // then
        assertEquals(Arrays.asList("Custom accent color", "AMOLED dark theme", "Hide upgrade promotions",
                "M3E loading indicator", "Floating navigation bar"), names);
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void everyAccessorReportsPatched() throws ReflectiveOperationException {
        assertTrue(assertEveryAccessor(true) > 0);
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void themeAccessorsFollowTheirOwnPatchFlag() {
        assertTrue(AppliedPatches.accentColor());
        assertTrue(AppliedPatches.amoledDarkTheme());
        assertTrue(AppliedPatches.hideUpgradePromotions());
        assertFalse(AppliedPatches.iconsByName().isEmpty());
    }

    @Test
    @Config(shadows = { PatchedBuild.Amoled.class, PatchedBuild.Accent.class, PatchedBuild.Upselling.class,
            PatchedBuild.Applied.class })
    public void appliedNamesAreExactlyTheListedPatchNames() {
        // then
        assertEquals(new ArrayList<>(AppliedPatches.iconsByName().keySet()),
                new ArrayList<>(AppliedPatches.appliedNames()));
        assertEquals(5, AppliedPatches.appliedNames().size());
    }

    @Test
    public void unpatchedBuildHasNoAppliedNames() {
        assertTrue(AppliedPatches.appliedNames().isEmpty());
    }

    @Test
    @Config(shadows = { PatchedBuild.Indicator.class, PatchedBuild.Applied.class })
    public void patchedBuildListsTheLoadingIndicator() {
        assertTrue(AppliedPatches.iconsByName().containsKey("M3E loading indicator"));
    }

}
