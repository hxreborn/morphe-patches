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
package app.hxreborn.extension.showly.settings;

import java.util.Map;
import java.util.Set;

import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;
import app.hxreborn.extension.showly.PatchSettings;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30,
        shadows = { PatchesMenuAboutTest.HostAccent.class, PatchesMenuAboutTest.AppliedPatchMetadata.class })
public final class PatchesMenuAboutTest {

    private static final String AMOLED_PATCH = "AMOLED dark theme";

    private static final String FLOATING_NAVIGATION_BAR_PATCH = "Floating navigation bar";

    private static final Map<String, String> APPLIED_NAMES = Map.of("amoledDarkTheme", AMOLED_PATCH,
            "floatingNavigationBar", FLOATING_NAVIGATION_BAR_PATCH);

    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults(RuntimeEnvironment.getApplication());
    }

    @Test
    @Config(shadows = { AboutRowsShadow.class, AboutInfoShadow.class })
    public void filledStubReplacesTheOldSectionsWithTheAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(activity()));
    }

    @Test
    public void switchStateFollowsTheFloatingNavigationBarSwitch() {
        // given
        PatchesSettingsActivity activity = activity();

        // when
        PatchSettings.setFloatingNavigationBarEnabled(activity, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, FLOATING_NAVIGATION_BAR_PATCH));
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, AMOLED_PATCH));
    }

    @Test
    public void appliedPatchNamesFollowTheAppliedPatchMetadata() {
        assertEquals(Set.of(AMOLED_PATCH, FLOATING_NAVIGATION_BAR_PATCH), activity().appliedPatchNames());
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedPatchMetadata {

        @Implementation
        protected static String metadata(String key, boolean description) {
            String name = APPLIED_NAMES.get(key);
            if (name == null || !description) {
                return name;
            }
            return "Injected description.";
        }

    }

    @Implements(SettingsStyle.class)
    @SuppressWarnings("unused")
    public static final class HostAccent {

        @Implementation
        protected static int accentColor() {
            return android.R.color.holo_blue_dark;
        }

    }

}
