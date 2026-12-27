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
package app.hxreborn.extension.liftoff.settings;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public final class AppliedPatchesTest {

    @Test
    public void reportNothingBeforePatchesAreApplied() {
        Assert.assertFalse(AppliedPatches.isApplied(AppliedPatches.UNLOCK_PREMIUM_PATCH));
        Assert.assertFalse(AppliedPatches.isApplied(AppliedPatches.UNLOCK_CUSTOMIZATIONS_PATCH));
    }

    @Test
    @Config(shadows = OnlyCustomizationsApplied.class)
    public void reportOnlySelectedPatch() {
        Assert.assertTrue(AppliedPatches.isApplied(AppliedPatches.UNLOCK_CUSTOMIZATIONS_PATCH));
        Assert.assertFalse(AppliedPatches.isApplied(AppliedPatches.UNLOCK_PREMIUM_PATCH));
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class OnlyCustomizationsApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return AppliedPatches.UNLOCK_CUSTOMIZATIONS_PATCH.equals(key) ? AppliedPatches.UNLOCK_CUSTOMIZATIONS : null;
        }

    }

}
