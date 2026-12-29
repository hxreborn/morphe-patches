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
package app.hxreborn.extension.kick.settings;

import java.util.List;

import android.app.Activity;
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

import app.hxreborn.extension.kick.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuText;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 24, shadows = { HostStyle.class, EveryPatchApplied.class })
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class PatchesSettingsDialogTest {

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    @After
    public void clearSettings() {
        PatchSettings.preferences(this.activity).edit().clear().commit();
    }

    @Test
    public void everySwitchStartsOn() {
        PatchesSettingsDialog dialog = show();

        for (PatchToggle toggle : PatchToggle.values()) {
            assertEquals(SwitchState.ON, AboutAssertions.switchState(dialog, toggle.patchName()));
        }
    }

    @Test
    public void storedChoiceWins() {
        PatchToggle.KEEP_PLAYING.save(this.activity, false);

        assertEquals(SwitchState.OFF, AboutAssertions.switchState(show(), PatchToggle.KEEP_PLAYING.patchName()));
    }

    @Test
    @Config(shadows = { AboutRowsShadow.class, AboutInfoShadow.class })
    public void aboutRowFollowsTheResetButton() {
        show();

        List<String> texts = ViewTexts.latestDialogTexts();

        AboutAssertions.assertAboutRowReplacesOldSections(texts);
        assertTrue(texts.contains(PatchesMenuText.RESET_TITLE));
    }

    @Test
    public void appliedPatchNamesListEveryPatch() {
        assertEquals(AppliedPatches.keys().size(), show().appliedPatchNames().size());
    }

    @Test
    public void onlyTheMenuLinkOpensTheMenu() {
        assertTrue(PatchesMenu.open(this.activity, PatchesMenu.LINK));
        assertFalse(PatchesMenu.open(this.activity, "https://kick.com"));
        assertFalse(PatchesMenu.open(null, PatchesMenu.LINK));
    }

    @Test
    public void resetKeepsTheChosenVideoQuality() {
        for (PatchToggle toggle : PatchToggle.values()) {
            toggle.save(this.activity, false);
        }
        PatchSettings.preferences(this.activity).edit().putInt(PatchSettings.VIDEO_QUALITY, 720).commit();

        PatchSettings.resetToDefaults(this.activity);

        for (PatchToggle toggle : PatchToggle.values()) {
            assertTrue(toggle.isEnabled(this.activity));
        }
        assertEquals(720, PatchSettings.preferences(this.activity).getInt(PatchSettings.VIDEO_QUALITY, 0));
    }

    private PatchesSettingsDialog show() {
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(this.activity);
        dialog.show();
        return dialog;
    }

}
