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
package app.hxreborn.extension.redreader.settings;

import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import org.robolectric.shadows.ShadowActivity;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = AboutInfoShadow.class)
public final class PatchesMenuAboutTest {

    private static final String FILTER_POSTS_TITLE = "Filter posts";

    private static final String FIX_LOGIN_TITLE = "Fix login";

    @Test
    @Config(shadows = AboutRowsShadow.class)
    public void filledStubReplacesTheOldSectionsWithOneAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(activity()));
    }

    @Test
    @Config(shadows = FilterPostsApplied.class)
    public void appliedNamesHoldFilterPostsWithoutFixLogin() {
        PatchesSettingsActivity activity = activity();

        Assert.assertTrue(activity.appliedPatchNames().contains(FILTER_POSTS_TITLE));
        Assert.assertFalse(activity.appliedPatchNames().contains(FIX_LOGIN_TITLE));
    }

    @Test
    @Config(shadows = FilterPostsAndFixLoginApplied.class)
    public void appliedNamesIncludeFixLoginWhenThePatchFillsItsName() {
        Assert.assertTrue(activity().appliedPatchNames().contains(FIX_LOGIN_TITLE));
    }

    @Test
    public void unfilledNameStubsLeaveNoAppliedNames() {
        Assert.assertTrue(activity().appliedPatchNames().isEmpty());
    }

    @Test
    public void filterRowsAreListedInOrderUnderFeed() {
        List<String> texts = ViewTexts.texts(activity());

        int previous = texts.indexOf("Feed");
        Assert.assertTrue(previous >= 0);
        for (FilterRow row : FilterRow.values()) {
            Assert.assertTrue(texts.indexOf(row.title) > previous);
            previous = texts.indexOf(row.title);
        }
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(value = PatchesSettingsActivity.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class FilterPostsApplied extends ShadowActivity {

        @Implementation
        protected static String filterPostsName() {
            return FILTER_POSTS_TITLE;
        }

    }

    @Implements(value = PatchesSettingsActivity.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class FilterPostsAndFixLoginApplied extends ShadowActivity {

        @Implementation
        protected static String filterPostsName() {
            return FILTER_POSTS_TITLE;
        }

        @Implementation
        protected static String fixLoginName() {
            return FIX_LOGIN_TITLE;
        }

    }

}
