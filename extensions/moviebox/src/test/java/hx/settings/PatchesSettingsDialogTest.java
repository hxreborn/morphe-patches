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
package hx.settings;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import hx.testing.ViewTexts;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, shadows = PatchesSettingsDialogTest.MidnightAndPremiumApplied.class)
public final class PatchesSettingsDialogTest {

    @Test
    public void rowsSitUnderTheirSectionsInMenuOrder() {
        // given
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        // when
        new PatchesSettingsDialog(activity, Color.BLACK).show();
        Dialog dialog = ShadowDialog.getLatestDialog();
        List<String> texts = ViewTexts.texts(dialog.getWindow().getDecorView());

        // then
        Assertions.assertThat(texts)
            .containsSubsequence("Patches", "Hide Midnight tab", "Videos at once", "Faster downloads",
                    "Download connections", "Content", "Region");
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static class MidnightAndPremiumApplied {

        @Implementation
        protected static Set<String> names() {
            return new LinkedHashSet<>(Arrays.asList("Hide Midnight tab", "Unlock premium"));
        }

    }

}
