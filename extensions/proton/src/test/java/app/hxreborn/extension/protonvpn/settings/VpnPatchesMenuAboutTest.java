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
package app.hxreborn.extension.protonvpn.settings;

import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.MenuViews;
import app.hxreborn.extension.proton.settings.PatchesSettingsActivity;

import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;

import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class VpnPatchesMenuAboutTest {

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = { PatchedBuild.VpnBinding.class, PatchedBuild.Vpn.class, AboutInfoShadow.class,
            AboutRowsShadow.class })
    public void filledStubShowsOneAboutRowInsteadOfTheOldSections() {
        // when
        final List<String> texts = ViewTexts.texts(MenuViews.activity());

        // then
        AboutAssertions.assertAboutRowReplacesOldSections(texts);
    }

    @Test
    @Config(shadows = { PatchedBuild.VpnBinding.class, PatchedBuild.Vpn.class })
    public void appliedNamesListTheVpnPatchesWithoutASwitch() {
        // when
        final PatchesSettingsActivity activity = MenuViews.activity();

        // then
        assertTrue(activity.appliedPatchNames().contains("Unlock NetShield"));
        assertTrue(activity.appliedPatchNames().contains("Split tunneling rules"));
        assertTrue(activity.appliedPatchNames().contains("Enable guest mode"));
    }

}
