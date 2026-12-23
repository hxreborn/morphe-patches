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
package hx.downloads;

import android.content.Context;
import android.content.SharedPreferences;
import hx.platform.PatchSwitches;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class DownloadConnectionsTest {

    private final Context context = RuntimeEnvironment.getApplication();

    private final SharedPreferences preferences = this.context.getSharedPreferences(PatchSwitches.PREFERENCES_NAME,
            Context.MODE_PRIVATE);

    @After
    public void clearPreferences() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void readsEightBeforeTheMenuSavesAnything() {
        // then
        Assertions.assertThat(DownloadConnections.read(this.context)).isEqualTo(8);
    }

    @Test
    public void readsEverySavedNumberInRange() {
        for (int choice : new int[] { 1, 5, 8, 16, 50, 100 }) {
            // when
            this.preferences.edit().putInt(DownloadConnections.KEY, choice).commit();

            // then
            Assertions.assertThat(DownloadConnections.read()).isEqualTo(choice);
        }
    }

    @Test
    public void readsEightForANumberOutOfRange() {
        for (int saved : new int[] { -1, 0, 101, 1000 }) {
            // when
            this.preferences.edit().putInt(DownloadConnections.KEY, saved).commit();

            // then
            Assertions.assertThat(DownloadConnections.read(this.context)).isEqualTo(8);
        }
    }

    @Test
    public void readsEightForAValueOfAnotherType() {
        // when
        this.preferences.edit().putString(DownloadConnections.KEY, "16").commit();

        // then
        Assertions.assertThat(DownloadConnections.read(this.context)).isEqualTo(8);
    }

}
