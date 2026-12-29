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
package app.hxreborn.extension.tradingview.settings;

import java.util.List;

import android.app.Activity;
import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;
import app.hxreborn.extension.tradingview.PatchSettings;
import app.hxreborn.extension.tradingview.chart.ChartRefreshRate;
import app.hxreborn.extension.tradingview.navigation.StartTab;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, shadows = { AboutInfoShadow.class, PatchesMenuAboutTest.CommunityMenuRowsAndAdsApplied.class,
        PatchesMenuAboutTest.ThemeAttributes.class })
public final class PatchesMenuAboutTest {

    private static final String COMMUNITY_PATCH = "Hide Community tab";

    private static final String MENU_ROWS_PATCH = "Hide menu rows";

    private static final String ADS_PATCH = "Hide ads";

    private static final String CHART_REFRESH_ROW = "Chart refresh speed";

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    private final PatchesSettingsDialog menu = new PatchesSettingsDialog(this.activity);

    @After
    public void resetSettings() {
        PatchSettings.resetToDefaults(this.activity);
    }

    @Test
    @Config(shadows = AboutRowsShadow.class)
    public void filledStubReplacesTheOldSectionsWithOneAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(this.menu.createContent()));
    }

    @Test
    public void appliedNamesIncludePatchesWithoutASwitch() {
        Assert.assertTrue(this.menu.appliedPatchNames().contains(ADS_PATCH));
        Assert.assertTrue(this.menu.appliedPatchNames().contains(COMMUNITY_PATCH));
    }

    @Test
    public void switchStateFollowsThePatchSwitch() {
        this.menu.createContent();

        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_COMMUNITY_TAB, false);
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(this.menu, COMMUNITY_PATCH));

        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_COMMUNITY_TAB, true);
        Assert.assertEquals(SwitchState.ON, AboutAssertions.switchState(this.menu, COMMUNITY_PATCH));
        Assert.assertEquals(SwitchState.NONE, AboutAssertions.switchState(this.menu, ADS_PATCH));
    }

    @Test
    public void menuRowsPatchIsOffOnlyWithBothRowsShown() {
        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_REFER_FRIEND, false);
        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_RATE_US, false);
        this.menu.createContent();
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(this.menu, MENU_ROWS_PATCH));

        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_RATE_US, true);
        this.menu.createContent();
        Assert.assertEquals(SwitchState.ON, AboutAssertions.switchState(this.menu, MENU_ROWS_PATCH));
    }

    @Test
    public void chartRefreshRowNeedsUnlockChartFeatures() {
        Assert.assertFalse(ViewTexts.texts(this.menu.createContent()).contains(CHART_REFRESH_ROW));
    }

    @Test
    @Config(shadows = UnlockChartFeaturesApplied.class)
    public void chartRefreshRowShowsTheSavedSpeed() {
        Assert.assertTrue(ViewTexts.texts(this.menu.createContent())
            .containsAll(List.of(CHART_REFRESH_ROW, ChartRefreshRate.EVERY_SECOND.label())));

        PatchSettings.setChartRefreshRate(this.activity, ChartRefreshRate.EVERY_10_SECONDS);

        Assert
            .assertTrue(ViewTexts.texts(this.menu.createContent()).contains(ChartRefreshRate.EVERY_10_SECONDS.label()));
    }

    @Test
    public void startTabLeavesOutHiddenCommunityTab() {
        PatchSettings.setStartTab(this.activity, StartTab.COMMUNITY);
        Assert.assertEquals(StartTab.COMMUNITY, StartTab.selected(this.activity));

        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_COMMUNITY_TAB, true);

        Assert.assertEquals(StartTab.WATCHLIST, StartTab.selected(this.activity));
        Assert.assertFalse(StartTab.shownTabs(this.activity).contains(StartTab.COMMUNITY));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void fullMenuListsSectionsAsRows() {
        List<String> expected = List.of("materialYouColors", "Chart", "Interface", "Menu tab", "Prompts");
        this.menu.show();
        List<String> texts = ViewTexts.latestDialogTexts();

        Assert.assertFalse(texts.contains("startTab"));
        texts.retainAll(expected);

        Assert.assertEquals(expected, texts);
    }

    @Test
    @Config(shadows = ShortMenuApplied.class)
    public void menuListsSectionsAndRowsInOrder() {
        List<String> expected = List.of("Chart", CHART_REFRESH_ROW, "hideBuySellBar", "Interface", "startTab",
                "hideCommunityTab", "hideBrokerUi", "hideMindsIdeasTabs", "hideWatchlistBar", "floatingNavigationBar",
                "Menu tab", "Hide Refer a friend", "Hide Rate us");
        List<String> texts = ViewTexts.texts(this.menu.createContent());

        texts.retainAll(expected);

        Assert.assertEquals(expected, texts);
    }

    @Test
    @Config(shadows = PromptPatchesApplied.class)
    public void promptsSectionListsItsSwitchesInOrder() {
        List<String> expected = List.of("Prompts", "hideUpgradePromotions", "skipChartTour", "removeRatingPrompt",
                "skipSignUp");
        List<String> texts = ViewTexts.texts(this.menu.createContent());

        texts.retainAll(expected);

        Assert.assertEquals(expected, texts);
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class PromptPatchesApplied {

        private static final List<String> APPLIED = List.of(AppliedPatches.HIDE_UPGRADE_PROMOTIONS,
                AppliedPatches.SKIP_CHART_TOUR, AppliedPatches.REMOVE_RATING_PROMPT, AppliedPatches.SKIP_SIGN_UP);

        @Implementation
        protected static String metadata(String key, boolean description) {
            return APPLIED.contains(key) ? EveryPatchApplied.metadata(key, description) : null;
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class EveryPatchApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return description ? "Description." : key;
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class ShortMenuApplied {

        private static final List<String> LEFT_OUT = List.of(AppliedPatches.MATERIAL_YOU_COLORS,
                AppliedPatches.SHOW_ULTIMATE_BADGE, AppliedPatches.HIDE_UPGRADE_PROMOTIONS,
                AppliedPatches.SKIP_CHART_TOUR, AppliedPatches.REMOVE_RATING_PROMPT, AppliedPatches.SKIP_SIGN_UP);

        @Implementation
        protected static String metadata(String key, boolean description) {
            return LEFT_OUT.contains(key) ? null : EveryPatchApplied.metadata(key, description);
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class UnlockChartFeaturesApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return AppliedPatches.UNLOCK_CHART_FEATURES.equals(key) ? "Unlock chart features" : null;
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class CommunityMenuRowsAndAdsApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            switch (key) {
                case AppliedPatches.HIDE_COMMUNITY_TAB:
                    return description ? "Removes the Community tab." : COMMUNITY_PATCH;
                case AppliedPatches.HIDE_MENU_ROWS:
                    return description ? "Removes menu rows." : MENU_ROWS_PATCH;
                case "hideAds":
                    return description ? "Removes ads." : ADS_PATCH;
                default:
                    return null;
            }
        }

    }

    @Implements(value = SettingsStyle.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class ThemeAttributes {

        @Implementation
        protected static int backgroundAttr() {
            return android.R.attr.colorBackground;
        }

        @Implementation
        protected static int cardAttr() {
            return android.R.attr.colorBackground;
        }

        @Implementation
        protected static int textAttr() {
            return android.R.attr.textColorPrimary;
        }

        @Implementation
        protected static int secondaryTextAttr() {
            return android.R.attr.textColorSecondary;
        }

        @Implementation
        protected static int accentAttr() {
            return android.R.attr.colorAccent;
        }

        @Implementation
        protected static int rippleAttr() {
            return android.R.attr.colorControlHighlight;
        }

    }

}
