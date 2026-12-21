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
package hx.platform;

import android.content.Context;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class PatchSwitchesTest {

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void clearPreferences() {
        this.context.getSharedPreferences(PatchSwitches.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void midnightSwitchIsOnBeforeTheMenuSavesAnything() {
        // then
        Assertions.assertThat(PatchSwitches.isEnabled(this.context, PatchSwitches.HIDE_MIDNIGHT_TAB)).isTrue();
    }

    @Test
    public void saveDownloadsSwitchIsOnBeforeTheMenuSavesAnything() {
        // then
        Assertions.assertThat(PatchSwitches.isEnabled(this.context, PatchSwitches.SAVE_DOWNLOADS)).isTrue();
    }

    @Test
    public void aSwitchSavedOffReadsOff() {
        // given
        this.context.getSharedPreferences(PatchSwitches.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(PatchSwitches.HIDE_MIDNIGHT_TAB, false)
            .commit();

        // then
        Assertions.assertThat(PatchSwitches.isEnabled(this.context, PatchSwitches.HIDE_MIDNIGHT_TAB)).isFalse();
    }

}
