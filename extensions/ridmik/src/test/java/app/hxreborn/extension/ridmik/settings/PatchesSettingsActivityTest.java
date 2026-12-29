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
package app.hxreborn.extension.ridmik.settings;

import java.util.List;

import android.app.Application;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.ridmik.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30, shadows = PatchesSettingsActivityTest.EveryPatchApplied.class)
public final class PatchesSettingsActivityTest {

    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults(RuntimeEnvironment.getApplication());
    }

    @Test
    public void listsBothSwitchesUnderOneHeader() {
        List<String> texts = ViewTexts.texts(activity());

        int header = texts.indexOf("Held keys");
        int letters = texts.indexOf(AppliedPatches.DISABLE_LONG_PRESS_EDITING);
        int spaceBar = texts.indexOf(AppliedPatches.DISABLE_SPACE_BAR_CURSOR);

        Assert.assertTrue(header >= 0 && header < letters && letters < spaceBar);
        Assert.assertFalse(texts.contains("removeAds"));
    }

    @Test
    public void tappingARowSavesItsSwitch() {
        View screen = activity().findViewById(android.R.id.content);
        Application application = RuntimeEnvironment.getApplication();
        for (PatchToggle toggle : PatchToggle.values()) {
            boolean before = toggle.isEnabled(application);

            row(screen, toggle.patchName()).performClick();

            Assert.assertEquals(!before, toggle.isEnabled(application));
        }
    }

    private static View row(View view, String title) {
        if (view instanceof TextView && title.contentEquals(((TextView) view).getText())) {
            View row = view;
            while (!row.hasOnClickListeners()) {
                row = (View) row.getParent();
            }
            return row;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = row(group.getChildAt(index), title);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class EveryPatchApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return key;
        }

    }

}
