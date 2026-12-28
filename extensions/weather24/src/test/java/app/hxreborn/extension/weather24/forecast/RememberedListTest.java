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
package app.hxreborn.extension.weather24.forecast;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.weather24.PatchSettings;

@RunWith(RobolectricTestRunner.class)
public class RememberedListTest {

    private static final long UNSET_TIMESTAMP_MILLIS = -1000L;

    private static final long TAPPED_DAY_MILLIS = 1_798_416_000_000L;

    private static final long LINK_TIMESTAMP_MILLIS = Integer.MIN_VALUE * 1000L;

    private SharedPreferences preferences;

    @Before
    public void attachPreferences() {
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences("remembered_list_test", Context.MODE_PRIVATE);
        RememberedList.attach(this.preferences);
    }

    @After
    public void clearPreferences() {
        this.preferences.edit().clear().commit();
        PatchSettings.resetToDefaults(RuntimeEnvironment.getApplication());
    }

    @Test
    public void opensTheHostListBeforeAnyChoice() {
        Assert.assertSame(HostList.HOURS, RememberedList.listToOpen(HostList.HOURS, UNSET_TIMESTAMP_MILLIS));
    }

    @Test
    public void opensTheSavedListWithoutATimestamp() {
        RememberedList.save(HostList.DAYS);

        Assert.assertSame(HostList.DAYS, RememberedList.listToOpen(HostList.HOURS, UNSET_TIMESTAMP_MILLIS));
    }

    @Test
    public void opensTheHostListWithTheSwitchOff() {
        RememberedList.save(HostList.DAYS);
        PatchSettings.setEnabled(RuntimeEnvironment.getApplication(), PatchSettings.REMEMBER_FORECAST_LIST, false);

        Assert.assertSame(HostList.HOURS, RememberedList.listToOpen(HostList.HOURS, UNSET_TIMESTAMP_MILLIS));
    }

    @Test
    public void keepsTheListOfATappedDay() {
        RememberedList.save(HostList.DAYS);

        Assert.assertSame(HostList.HOURS, RememberedList.listToOpen(HostList.HOURS, TAPPED_DAY_MILLIS));
    }

    @Test
    public void keepsTheListOfALink() {
        RememberedList.save(HostList.DAYS);

        Assert.assertSame(HostList.HOURS, RememberedList.listToOpen(HostList.HOURS, LINK_TIMESTAMP_MILLIS));
    }

    @Test
    public void opensTheHostListWhenTheSavedOneIsGone() {
        this.preferences.edit().putString("hx_forecast_list", "TYPE_30_DAYS").commit();

        Assert.assertSame(HostList.HOURS, RememberedList.listToOpen(HostList.HOURS, UNSET_TIMESTAMP_MILLIS));
    }

    private enum HostList {

        HOURS, DAYS

    }

}
