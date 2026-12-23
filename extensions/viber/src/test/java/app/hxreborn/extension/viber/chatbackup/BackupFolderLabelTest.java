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
package app.hxreborn.extension.viber.chatbackup;

import android.content.Context;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class BackupFolderLabelTest {

    private static final String TREE_PREFIX = "content://com.android.externalstorage.documents/tree/";

    private static final String NESTED_TREE = TREE_PREFIX + "primary%3ADocuments%2FNameHxBackupTest";

    private static final String ROOT_TREE = TREE_PREFIX + "primary%3A";

    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void nestedFolderShowsOnlyItsName() {
        Assert.assertEquals("NameHxBackupTest", BackupFolderLabel.of(this.context, NESTED_TREE));
    }

    @Test
    public void storageRootKeepsItsLabel() {
        Assert.assertEquals("Storage root", BackupFolderLabel.of(this.context, ROOT_TREE));
    }

    @Test
    public void missingFolderReadsNotSet() {
        Assert.assertEquals("Not set", BackupFolderLabel.of(this.context, ""));
    }

}
