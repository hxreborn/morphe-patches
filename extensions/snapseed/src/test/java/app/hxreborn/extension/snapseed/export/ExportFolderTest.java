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
package app.hxreborn.extension.snapseed.export;

import android.content.Context;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.snapseed.PatchSettings;

@RunWith(RobolectricTestRunner.class)
public class ExportFolderTest {

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void clearSettings() {
        PatchSettings.resetToDefaults(this.context);
    }

    @Test
    public void startsWithTheHostFolder() {
        Assert.assertEquals("Snapseed", ExportFolder.path(this.context));
        Assert.assertTrue(ExportFolder.isDefault(this.context));
    }

    @Test
    public void savedFolderReplacesTheHostFolder() {
        ExportFolder.save(this.context, "Edited/Snapseed");

        Assert.assertEquals("Edited/Snapseed", ExportFolder.path(this.context));
    }

    @Test
    public void acceptsFolderNamesWithSpaces() {
        Assert.assertTrue(ExportFolder.isValid("Edited 2027"));
    }

    @Test
    public void rejectsTraversalAndEmptySegments() {
        Assert.assertFalse(ExportFolder.isValid("../DCIM"));
        Assert.assertFalse(ExportFolder.isValid("/Edited"));
        Assert.assertFalse(ExportFolder.isValid("Edited/"));
        Assert.assertFalse(ExportFolder.isValid("Edited/ /Snapseed"));
    }

}
