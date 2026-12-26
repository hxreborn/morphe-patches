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
package app.hxreborn.extension.photoeditorpro.settings;

import java.util.List;

import android.app.Activity;

import app.morphe.extension.shared.Utils;
import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.photoeditorpro.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, shadows = FakeHostAccent.class)
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class PatchesMenuAboutTest {

    private static final String SPOOF_SIGNATURE_KEY = "pep_spoof_signature";

    private static final String HIDE_ADS_NAME = "Hide ads";

    @Before
    public void installSpoofSignature() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        PatchPanel.markInstalled(SPOOF_SIGNATURE_KEY);
    }

    @Test
    @Config(shadows = { AboutRowsShadow.class, AboutInfoShadow.class })
    public void aboutRowReplacesTheOldSections() {
        // when
        List<String> texts = shownTexts();

        // then
        AboutAssertions.assertAboutRowReplacesOldSections(texts);
    }

    @Test
    @Config(shadows = { FakeHostAccent.class, PatchesMenuAboutTest.HideAdsNamed.class })
    public void appliedSwitchesAreListedUnderTheirSection() {
        // given
        PatchPanel.markInstalled(PatchSettings.HIDE_ADS.key);

        // when
        List<String> texts = shownTexts();

        // then
        Assert.assertTrue(texts.indexOf("General") < texts.indexOf(HIDE_ADS_NAME));
        Assert.assertFalse(texts.contains("Diagnostics"));
    }

    private static List<String> shownTexts() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        PatchPanel.show(activity);
        return ViewTexts.latestDialogTexts();
    }

    @Implements(PatchPanel.class)
    @SuppressWarnings("unused")
    public static final class HideAdsNamed {

        @Implementation
        protected static String hideAdsName() {
            return HIDE_ADS_NAME;
        }

        @Implementation
        protected static String hideAdsDescription() {
            return "Injected description.";
        }

    }

}
