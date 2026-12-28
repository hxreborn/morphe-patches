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
package app.hxreborn.extension.botim.settings;

import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Looper;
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
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowDialog;

import app.hxreborn.extension.botim.PatchSettings;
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

    @Before
    public void attachSettings() {
        PatchSettings.attach(this.activity.getApplication());
    }

    @After
    public void clearSettings() {
        PatchSettings.resetToDefaults(this.activity);
    }

    @Test
    public void onlyTheTabSwitchesStartOff() {
        PatchesSettingsDialog dialog = show();

        assertEquals(SwitchState.OFF, state(dialog, PatchToggle.HIDE_HOME_TAB));
        assertEquals(SwitchState.OFF, state(dialog, PatchToggle.HIDE_ALL_TAB));
        assertEquals(SwitchState.ON, state(dialog, PatchToggle.REMOVE_HOME_SECTIONS));
        assertEquals(SwitchState.ON, state(dialog, PatchToggle.REMOVE_BOTIM_AI));
        assertEquals(SwitchState.ON, state(dialog, PatchToggle.DISABLE_BACKGROUND_LOGGING));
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
    public void appliedPatchNamesIncludePatchesWithoutASwitch() {
        assertEquals(AppliedPatches.keys().size(), show().appliedPatchNames().size());
    }

    @Test
    public void tappingASwitchSavesItAndAsksToRestart() {
        show();

        tap(PatchToggle.REMOVE_HOME_SECTIONS.patchName());

        assertFalse(PatchSettings.areHomeSectionsRemoved());
        assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    public void resetRestoresEveryDefault() {
        // given
        for (PatchToggle toggle : PatchToggle.values()) {
            toggle.save(this.activity, !toggle.isEnabled(this.activity));
        }
        show();

        // when
        tap(PatchesMenuText.RESET_TITLE);
        ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        // then
        assertFalse(PatchSettings.isHomeTabHidden());
        assertFalse(PatchSettings.isAllTabHidden());
        assertTrue(PatchSettings.areHomeSectionsRemoved());
        assertTrue(PatchSettings.isBotimAiRemoved());
        assertTrue(PatchSettings.preferences(this.activity).getAll().isEmpty());
    }

    private PatchesSettingsDialog show() {
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(this.activity);
        dialog.show();
        return dialog;
    }

    private static SwitchState state(PatchesSettingsDialog dialog, PatchToggle toggle) {
        return AboutAssertions.switchState(dialog, toggle.patchName());
    }

    private static void tap(String text) {
        View view = findText(ShadowDialog.getLatestDialog().getWindow().getDecorView(), text);
        while (!view.hasOnClickListeners()) {
            view = (View) view.getParent();
        }
        view.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static View findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = findText(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

}
