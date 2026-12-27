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
package app.hxreborn.extension.bereal.settings;

import static org.junit.Assert.assertEquals;

import android.content.ContentResolver;
import android.net.Uri;

import app.hxreborn.extension.bereal.download.DownloadFolder;
import app.morphe.extension.shared.Utils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class SettingsSnapshotTest {

    private static final Uri PICKED_FOLDER = Uri
        .parse("content://com.android.externalstorage.documents/tree/primary%3APictures%2FBeReal");

    @Before
    public void setContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @After
    public void restoreDefaults() {
        SettingsSnapshot.resetToDefaults();
    }

    @Test
    public void releasesAFolderPickedAfterTheResetOnUndo() {
        // given
        final SettingsSnapshot snapshot = SettingsSnapshot.capture();
        DownloadFolder.choose(resolver(), PICKED_FOLDER);

        // when
        snapshot.restore(RuntimeEnvironment.getApplication());

        // then
        assertEquals(0, resolver().getPersistedUriPermissions().size());
    }

    private static ContentResolver resolver() {
        return RuntimeEnvironment.getApplication().getContentResolver();
    }

}
