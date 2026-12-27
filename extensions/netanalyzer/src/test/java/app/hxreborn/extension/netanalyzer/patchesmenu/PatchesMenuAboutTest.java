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
package app.hxreborn.extension.netanalyzer.patchesmenu;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import android.content.Intent;
import android.graphics.Color;
import android.widget.TextView;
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

    private static final String TWO_SECTION_ENTRIES = "Network|Bonjour Browser|BonjourActivity;" + MENU_ENTRIES;

    private static final String UNKNOWN_SECTION_ENTRIES = MENU_ENTRIES + ";Other|Wake on LAN|WakeOnLanActivity";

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

    @Test
    public void menuTitleIsLargerThanTheRows() {
        try (ActivityController<PatchesMenuActivity> controller = menu()) {
            TextView headline = controller.get().style().text("Title", 36f, Color.BLACK, null);
            TextView row = controller.get().style().text("Row", 16f, Color.BLACK, null);

            Assert.assertTrue(headline.getTextSize() > 2 * row.getTextSize());
        }
    }

    @Test
    public void entriesAreListedUnderTheirSections() {
        try (ActivityController<PatchesMenuActivity> controller = menu(TWO_SECTION_ENTRIES)) {
            List<String> texts = ViewTexts.texts(controller.get());

            Assert.assertTrue(texts.indexOf("Network") < texts.indexOf("Bonjour Browser"));
            Assert.assertTrue(texts.indexOf("Bonjour Browser") < texts.indexOf("Tools"));
            Assert.assertTrue(texts.indexOf("Tools") < texts.indexOf("Speed Test"));
            Assert.assertFalse(texts.contains("Settings"));
        }
    }

    @Test
    public void entryFromAnUnknownSectionIsListedInTheLastSection() {
        try (ActivityController<PatchesMenuActivity> controller = menu(UNKNOWN_SECTION_ENTRIES)) {
            List<String> texts = ViewTexts.texts(controller.get());

            Assert.assertTrue(texts.indexOf("Settings") >= 0);
            Assert.assertTrue(texts.indexOf("Settings") < texts.indexOf("Wake on LAN"));
        }
    }

    private static ActivityController<PatchesMenuActivity> menu() {
        return menu(MENU_ENTRIES);
    }

    private static ActivityController<PatchesMenuActivity> menu(String entries) {
        Intent intent = new Intent(RuntimeEnvironment.getApplication(), PatchesMenuActivity.class)
            .putExtra(PatchesMenuActivity.EXTRA_ENTRIES, entries);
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
