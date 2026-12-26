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
package app.hxreborn.extension.bittorrent.settings;

import java.util.Set;

import android.content.Context;
import android.view.View;
import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowActivity;

import app.hxreborn.extension.bittorrent.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;
import app.hxreborn.extension.shared.torrent.HostSwitch;
import app.hxreborn.extension.shared.torrent.TorrentSettingsActivity;
import app.hxreborn.extension.shared.torrent.TorrentSettingsStyle;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30,
        shadows = { PatchesMenuAboutTest.HostColors.class, PatchesMenuAboutTest.HostSwitchView.class })
public final class PatchesMenuAboutTest {

    private static final String AMOLED_PATCH = "AMOLED dark theme";

    private static final String PREMIUM_PATCH = "Unlock premium";

    private static final String FIX_SCREEN_INSETS_PATCH = "Fix screen insets";

    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults();
    }

    @Test
    @Config(shadows = { AboutRowsShadow.class, AboutInfoShadow.class })
    public void filledStubReplacesTheOldSectionsWithTheAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(activity()));
    }

    @Test
    @Config(shadows = { MenuPatchApplied.class })
    public void switchStateFollowsTheAmoledSwitch() {
        // given
        PatchesSettingsActivity activity = activity();

        // when
        PatchSettings.setEnabled(false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, AMOLED_PATCH));
    }

    @Test
    @Config(shadows = { MenuPatchApplied.class })
    public void appliedPatchNamesListOnlyTheMenuPatchWithoutOtherPatches() {
        assertEquals(Set.of(AMOLED_PATCH), activity().appliedPatchNames());
    }

    @Test
    @Config(shadows = { EveryPatchApplied.class })
    public void appliedPatchNamesIncludePatchesWithoutASwitch() {
        assertEquals(Set.of(AMOLED_PATCH, PREMIUM_PATCH, FIX_SCREEN_INSETS_PATCH), activity().appliedPatchNames());
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(TorrentSettingsActivity.class)
    @SuppressWarnings("unused")
    public static final class MenuPatchApplied extends ShadowActivity {

        @Implementation
        protected static String amoledPatchName() {
            return AMOLED_PATCH;
        }

    }

    @Implements(TorrentSettingsActivity.class)
    @SuppressWarnings("unused")
    public static final class EveryPatchApplied extends ShadowActivity {

        @Implementation
        protected static String amoledPatchName() {
            return AMOLED_PATCH;
        }

        @Implementation
        protected static String premiumPatchName() {
            return PREMIUM_PATCH;
        }

        @Implementation
        protected static String fixScreenInsetsName() {
            return FIX_SCREEN_INSETS_PATCH;
        }

    }

    @Implements(TorrentSettingsStyle.class)
    @SuppressWarnings("unused")
    public static final class HostColors {

        @Implementation
        protected static int lightDividerId() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int lightTitleId() {
            return android.R.color.black;
        }

        @Implementation
        protected static int lightLabelId() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int lightAccentId() {
            return android.R.color.holo_blue_dark;
        }

    }

    @Implements(HostSwitch.class)
    @SuppressWarnings("unused")
    public static final class HostSwitchView {

        @Implementation
        protected static View create(Context context, int accent) {
            return new View(context);
        }

    }

}
