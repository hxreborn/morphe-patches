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
package app.hxreborn.extension.netanalyzer.patchesmenu;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import android.content.Intent;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = PatchesMenuAboutTest.SpeedTestAndExportApplied.class)
public final class PatchesMenuAboutTest {

    private static final String SPEED_TEST_TITLE = "Speed test";

    private static final String EXPORT_TITLE = "Export results";

    private static final String APPLIED_PATCHES = SPEED_TEST_TITLE + "\n" + EXPORT_TITLE;

    private static final String MENU_ENTRIES = "Tools|Speed Test|app.hxreborn.extension.netanalyzer.speedtest.SpeedTestActivity";

    @Test
    @Config(shadows = { AboutInfoShadow.class, AboutRowsShadow.class })
    public void filledStubReplacesTheOldSectionsWithTheAboutRow() {
        try (ActivityController<PatchesMenuActivity> controller = menu()) {
            List<String> texts = ViewTexts.texts(controller.get());

            AboutAssertions.assertAboutRowReplacesOldSections(texts);
            Assert.assertFalse(texts.contains(EXPORT_TITLE));
        }
    }

    @Test
    public void appliedNamesComeFromTheAppliedPatches() {
        try (ActivityController<PatchesMenuActivity> controller = menu()) {
            Assert.assertEquals(new LinkedHashSet<>(Arrays.asList(SPEED_TEST_TITLE, EXPORT_TITLE)),
                    controller.get().appliedPatchNames());
        }
    }

    @Test
    public void menuAndAboutPagesUseTheLargeTopAppBar() {
        try (ActivityController<PatchesMenuActivity> controller = menu()) {
            Assert.assertTrue(controller.get().usesLargeTopAppBar());
        }
    }

    private static ActivityController<PatchesMenuActivity> menu() {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), PatchesMenuActivity.class)
            .putExtra(PatchesMenuActivity.EXTRA_ENTRIES, MENU_ENTRIES);
        return Robolectric.buildActivity(PatchesMenuActivity.class, intent).setup();
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class SpeedTestAndExportApplied {

        @Implementation
        protected static String entries() {
            return APPLIED_PATCHES;
        }

    }

}
