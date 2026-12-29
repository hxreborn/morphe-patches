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
package app.hxreborn.extension.readera.files;

import android.app.Application;
import android.content.ComponentName;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;

@RunWith(RobolectricTestRunner.class)
public final class OpenWithEntriesTest {

    private Application application;

    @Before
    public void addEntries() {
        this.application = RuntimeEnvironment.getApplication();
        for (String entry : new String[] { OpenWithEntries.BOOKS, OpenWithEntries.ALL_FILES }) {
            ActivityInfo activity = new ActivityInfo();
            activity.packageName = this.application.getPackageName();
            activity.name = entry;
            Shadows.shadowOf(this.application.getPackageManager()).addOrUpdateActivity(activity);
        }
    }

    @Test
    public void onlyBooksOpenByDefault() {
        Assert.assertTrue(OpenWithEntries.onlyBooks(this.application));
    }

    @Test
    public void exactlyOneEntryIsEnabledAfterEachChange() {
        for (boolean onlyBooks : new boolean[] { false, true }) {
            Assert.assertTrue(OpenWithEntries.setOnlyBooks(this.application, onlyBooks));
            Assert.assertEquals(onlyBooks, OpenWithEntries.onlyBooks(this.application));
            Assert.assertEquals(state(onlyBooks), entryState(OpenWithEntries.BOOKS));
            Assert.assertEquals(state(!onlyBooks), entryState(OpenWithEntries.ALL_FILES));
        }
    }

    private int entryState(String entry) {
        return this.application.getPackageManager()
            .getComponentEnabledSetting(new ComponentName(this.application, entry));
    }

    private static int state(boolean enabled) {
        return enabled ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
    }

}
