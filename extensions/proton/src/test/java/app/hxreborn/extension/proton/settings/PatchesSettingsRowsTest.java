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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowActivity;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.accent.AccentColorRows;
import app.hxreborn.extension.proton.floatingbar.NavigationBarRows;
import app.hxreborn.extension.proton.loading.LoadingIndicatorRows;
import app.hxreborn.extension.proton.upselling.UpgradePromotionRows;
import app.hxreborn.extension.protonmail.layout.SidebarEntries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@SuppressWarnings("deprecation")
@Config(manifest = Config.NONE, sdk = 30)
public final class PatchesSettingsRowsTest {

    private static final List<String> FEATURE_ROW_TITLES = Arrays.asList("Hide upgrade promotions",
            "Floating navigation bar", "Custom accent color", "M3E loading indicator");

    private static final List<String> SECTION_TITLES = Arrays.asList("General", "Layout", "Appearance");

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void unfilledRowStubsShowNoFeatureRow() {
        final List<String> texts = texts(settings());

        for (String title : FEATURE_ROW_TITLES) {
            assertFalse(title, texts.contains(title));
        }
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, FilledRowStubs.class })
    public void filledRowStubsShowTheFeatureRowsUnderTheirSections() {
        final List<String> shown = new ArrayList<>();
        for (String text : texts(settings())) {
            if (FEATURE_ROW_TITLES.contains(text) || SECTION_TITLES.contains(text)) {
                shown.add(text);
            }
        }

        assertEquals(Arrays.asList("General", "Hide upgrade promotions", "Layout", "Floating navigation bar",
                "Appearance", "Custom accent color", "M3E loading indicator"), shown);
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, PatchedBuild.Switches.class,
            PatchedBuild.MailBinding.class, PatchedBuild.Mail.class, FilledRowStubs.class, SidebarPatched.class })
    public void twelveOrMoreRowsShowOnePageRowPerSection() {
        final List<String> texts = texts(settings());

        assertEquals(SECTION_TITLES, texts.stream().filter(SECTION_TITLES::contains).toList());
        assertTrue(texts.contains("Accounts, deletion, lists and upgrades"));
        assertTrue(texts.contains("Sidebar entries, Unread button and pictures"));
        assertTrue(texts.contains("Colors, theme, switches and loading"));
        assertFalse(texts.contains("Hide upgrade promotions"));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class })
    public void dimRaisedSurfacesShowsOnlyWhileAmoledIsOn() {
        PatchedBuild.setAmoledEnabled(false);
        final Activity activity = settings();
        final View dimRow = rowWithText(activity, "Dim raised surfaces");
        assertEquals(View.GONE, dimRow.getVisibility());

        rowWithText(activity, "AMOLED dark theme").performClick();

        assertEquals(View.VISIBLE, dimRow.getVisibility());
    }

    private static View rowWithText(Activity activity, String text) {
        View row = viewShowing(activity.findViewById(android.R.id.content), text);
        while (!row.hasOnClickListeners()) {
            row = (View) row.getParent();
        }
        return row;
    }

    private static View viewShowing(View view, String text) {
        if (view instanceof TextView label && text.contentEquals(label.getText())) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                final View found = viewShowing(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("resource")
    private static Activity settings() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    private static List<String> texts(Activity activity) {
        final List<String> texts = new ArrayList<>();
        collectTexts(activity.findViewById(android.R.id.content), texts);
        final int aboutIndex = texts.indexOf("About");
        return (aboutIndex < 0) ? texts : texts.subList(0, aboutIndex);
    }

    private static void collectTexts(View view, List<String> texts) {
        if (view instanceof TextView) {
            texts.add(((TextView) view).getText().toString());
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                collectTexts(group.getChildAt(index), texts);
            }
        }
    }

    @Implements(SidebarEntries.class)
    @SuppressWarnings("unused")
    public static final class SidebarPatched {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

    @Implements(PatchesSettingsActivity.class)
    @SuppressWarnings("unused")
    public static final class FilledRowStubs extends ShadowActivity {

        @Implementation
        public static void addUpgradePromotionRows(PatchesSettingsActivity activity, List<View> rows) {
            UpgradePromotionRows.add(activity, rows);
        }

        @Implementation
        public static void addNavigationRows(PatchesSettingsActivity activity, List<View> rows) {
            NavigationBarRows.add(activity, rows);
        }

        @Implementation
        public static void addAccentColorRows(PatchesSettingsActivity activity, List<View> rows) {
            AccentColorRows.add(activity, rows);
        }

        @Implementation
        public static void addLoadingIndicatorRows(PatchesSettingsActivity activity, List<View> rows) {
            LoadingIndicatorRows.add(activity, rows);
        }

    }

}
