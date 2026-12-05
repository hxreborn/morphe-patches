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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class MenuStringsTest {

    private static final String MISSING_NAME = "hx_menu_missing_for_test";

    @Test
    public void returnsEnglishWhenTheAppHasNoString() {
        // given
        Context context = RuntimeEnvironment.getApplication();

        // when
        String text = MenuStrings.text(context, MISSING_NAME, "Restart required");

        // then
        Assertions.assertThat(text).isEqualTo("Restart required");
    }

    @Test
    public void formatsEnglishWithPositionalArguments() {
        // given
        Context context = RuntimeEnvironment.getApplication();

        // when
        String text = MenuStrings.text(context, MISSING_NAME, "%1$d changes for %2$s", 3, "Viber");

        // then
        Assertions.assertThat(text).isEqualTo("3 changes for Viber");
    }

    @Test
    public void namesPatchDescriptionAfterThePatchName() {
        // when
        String name = MenuStrings.patchDescriptionName("Hide Viber Out and channel promotions");

        // then
        Assertions.assertThat(name).isEqualTo("hx_patch_description_hide_viber_out_and_channel_promotions");
    }

    @Test
    public void dropsSeparatorsAroundPatchDescriptionName() {
        // when
        String name = MenuStrings.patchDescriptionName("(Hide) 24-hour ads!");

        // then
        Assertions.assertThat(name).isEqualTo("hx_patch_description_hide_24_hour_ads");
    }

    @Test
    public void returnsEnglishPatchDescriptionWhenTheAppHasNoTranslation() {
        // given
        Context context = RuntimeEnvironment.getApplication();

        // when
        String text = MenuStrings.patchDescription(context, "Hide ads", "Hides ads.");

        // then
        Assertions.assertThat(text).isEqualTo("Hides ads.");
    }

}
