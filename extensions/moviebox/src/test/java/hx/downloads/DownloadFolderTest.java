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

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import hx.platform.PatchSwitches;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public final class DownloadFolderTest {

    private static final String AUTHORITY = "com.android.externalstorage.documents";

    private static final Uri FILMS = DocumentsContract.buildTreeDocumentUri(AUTHORITY, "primary:Download/Films");

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void clearSettings() {
        PatchSwitches.preferences(this.context).edit().clear().commit();
    }

    @Test
    public void savesToMoviesUntilAFolderIsPicked() {
        Assertions.assertThat(DownloadFolder.chosenTree(this.context)).isNull();
        Assertions.assertThat(DownloadFolder.label(this.context)).isEqualTo("Movies/MovieBox");
    }

    @Test
    public void savesToThePickedFolder() {
        // given
        provideFolder();

        // when
        boolean saved = DownloadFolder.choose(this.context, FILMS);

        // then
        Assertions.assertThat(saved).isTrue();
        Assertions.assertThat(DownloadFolder.chosenTree(this.context)).isEqualTo(FILMS);
        Assertions.assertThat(DownloadFolder.label(this.context)).isEqualTo("Download/Films");
    }

    @Test
    public void returnsToMoviesWhenThePickedFolderIsGone() {
        // when
        DownloadFolder.choose(this.context, FILMS);

        // then
        Assertions.assertThat(DownloadFolder.chosenTree(this.context)).isNull();
        Assertions.assertThat(DownloadFolder.label(this.context)).isEqualTo("Movies/MovieBox");
    }

    @Test
    public void givesTheFolderAccessBackWhenMoviesIsPicked() {
        // given
        provideFolder();
        DownloadFolder.choose(this.context, FILMS);

        // when
        DownloadFolder.useDefault(this.context);

        // then
        Assertions.assertThat(this.context.getContentResolver().getPersistedUriPermissions()).isEmpty();
        Assertions.assertThat(DownloadFolder.label(this.context)).isEqualTo("Movies/MovieBox");
    }

    private static void provideFolder() {
        ProviderInfo info = new ProviderInfo();
        info.authority = AUTHORITY;
        info.grantUriPermissions = true;
        Robolectric.buildContentProvider(OneFolderProvider.class).create(info);
    }

    public static class OneFolderProvider extends ContentProvider {

        @Override
        public boolean onCreate() {
            return true;
        }

        @Override
        public Cursor query(Uri uri, String[] projection, String selection, String[] arguments, String order) {
            MatrixCursor folder = new MatrixCursor(projection);
            folder.addRow(new Object[] { DocumentsContract.getDocumentId(uri) });
            return folder;
        }

        @Override
        public String getType(Uri uri) {
            return DocumentsContract.Document.MIME_TYPE_DIR;
        }

        @Override
        public Uri insert(Uri uri, ContentValues values) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int delete(Uri uri, String selection, String[] arguments) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int update(Uri uri, ContentValues values, String selection, String[] arguments) {
            throw new UnsupportedOperationException();
        }

    }

}
