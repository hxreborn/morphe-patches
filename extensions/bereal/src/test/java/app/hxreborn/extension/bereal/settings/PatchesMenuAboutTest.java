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
package app.hxreborn.extension.bereal.settings;

import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.bereal.PatchSettings;
import app.hxreborn.extension.bereal.download.DownloadFolder;
import app.hxreborn.extension.bereal.feed.SponsoredPosts;
import app.hxreborn.extension.bereal.gallery.GalleryPhotos;
import app.hxreborn.extension.shared.patchesmenu.about.AboutInfo;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;
import app.morphe.extension.shared.Utils;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { PatchesMenuAboutTest.IncludedGalleryPhotos.class, PatchesMenuAboutTest.IncludedSponsoredPosts.class,
        PatchesMenuAboutTest.IncludedDownloadFolder.class })
public final class PatchesMenuAboutTest {

    private static final String GALLERY_PATCH = "Post from gallery";

    private static final String REMOVE_ADS_PATCH = "Remove ads";

    private static final String DOWNLOAD_LOCATION_PATCH = "Change download location";

    private static final String PATCH_DESCRIPTION = "Injected description.";

    private static final Pattern HEADER_APPLIED = Pattern.compile("(\\d+) applied$");

    private static final Pattern STATUS_APPLIED = Pattern.compile("^(\\d+) of \\d+ applied$");

    @Before
    public void attachSettings() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @After
    public void restoreDefaults() {
        PatchSettings.GALLERY_PHOTOS.resetToDefault();
    }

    @Test
    @Config(shadows = { AboutRowsShadow.class, AboutInfoShadow.class })
    public void filledStubReplacesTheVersionRowsWithTheAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(activity()));
    }

    @Test
    public void switchStateFollowsThePatchSwitch() {
        // given
        PatchSettings.GALLERY_PHOTOS.save(true);
        PatchesSettingsActivity activity = activity();

        // when
        PatchSettings.GALLERY_PHOTOS.save(false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, GALLERY_PATCH));
    }

    @Test
    public void alwaysOnPatchReportsOn() {
        assertEquals(SwitchState.ON, AboutAssertions.switchState(activity(), REMOVE_ADS_PATCH));
    }

    @Test
    public void appliedPatchNamesUseTheDownloadLocationPatchName() {
        assertEquals(Set.of(GALLERY_PATCH, REMOVE_ADS_PATCH, DOWNLOAD_LOCATION_PATCH), activity().appliedPatchNames());
    }

    @Test
    @Config(shadows = { AboutRowsShadow.class, CatalogAboutInfo.class })
    public void patchStatusCountsTheAppliedPatchesTheHeaderCounts() {
        PatchesSettingsActivity activity = activity();
        int headerApplied = appliedCount(ViewTexts.texts(activity), HEADER_APPLIED);

        clickText(activity.getWindow().getDecorView(), AboutInfoShadow.APP_NAME);

        assertEquals(headerApplied, appliedCount(ViewTexts.texts(activity), STATUS_APPLIED));
    }

    private static int appliedCount(List<String> texts, Pattern pattern) {
        for (String text : texts) {
            Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        }
        throw new AssertionError("No applied count in " + texts);
    }

    private static boolean clickText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            View clickable = view;
            while (clickable != null && !clickable.isClickable()) {
                clickable = (View) clickable.getParent();
            }
            return clickable != null && clickable.performClick();
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                if (clickText(group.getChildAt(index), text)) {
                    return true;
                }
            }
        }
        return false;
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(AboutInfo.class)
    @SuppressWarnings("unused")
    public static final class CatalogAboutInfo {

        @Implementation
        protected static String appName() {
            return AboutInfoShadow.APP_NAME;
        }

        @Implementation
        protected static String bundleVersion() {
            return AboutInfoShadow.BUNDLE_VERSION;
        }

        @Implementation
        protected static String supportState() {
            return "SUPPORTED";
        }

        @Implementation
        protected static String targetVersion() {
            return AboutInfoShadow.TARGET_VERSION;
        }

        @Implementation
        protected static String catalog() {
            return GALLERY_PATCH + "\t\n" + REMOVE_ADS_PATCH + "\t\n" + DOWNLOAD_LOCATION_PATCH + "\t\nUnselected patch\t";
        }

        @Implementation
        protected static String changelogScopes() {
            return AboutInfoShadow.APP_NAME;
        }

        @Implementation
        protected static String familyScopes() {
            return "Shared";
        }

        @Implementation
        protected static String familyPatchNames() {
            return "";
        }

        @Implementation
        protected static boolean updateCheckEnabled() {
            return false;
        }

    }

    @Implements(GalleryPhotos.class)
    @SuppressWarnings("unused")
    public static final class IncludedGalleryPhotos {

        @Implementation
        protected static boolean isPatchIncluded() {
            return true;
        }

        @Implementation
        protected static String patchName() {
            return GALLERY_PATCH;
        }

        @Implementation
        protected static String patchDescription() {
            return PATCH_DESCRIPTION;
        }

    }

    @Implements(SponsoredPosts.class)
    @SuppressWarnings("unused")
    public static final class IncludedSponsoredPosts {

        @Implementation
        protected static boolean isPatchIncluded() {
            return true;
        }

        @Implementation
        protected static String patchName() {
            return REMOVE_ADS_PATCH;
        }

        @Implementation
        protected static String patchDescription() {
            return PATCH_DESCRIPTION;
        }

    }

    @Implements(DownloadFolder.class)
    @SuppressWarnings("unused")
    public static final class IncludedDownloadFolder {

        @Implementation
        protected static boolean isPatchIncluded() {
            return true;
        }

        @Implementation
        protected static String patchName() {
            return DOWNLOAD_LOCATION_PATCH;
        }

    }

}
