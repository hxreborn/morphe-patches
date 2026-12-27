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

import java.io.File;
import java.io.IOException;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.viber.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class FailingFolderTest {

    private static final String AUTHORITY = "app.hxreborn.test.documents";

    private static final Uri FOLDER = DocumentsContract.buildTreeDocumentUri(AUTHORITY, "root");

    private static final Uri DOCUMENT = DocumentsContract.buildDocumentUri(AUTHORITY, "backup");

    private static final int COMPLETE_ID = 1;

    private static final int ERROR_ID = 2;

    private static final int OTHER_ID = 3;

    private final Context context = RuntimeEnvironment.getApplication();

    private FailingProvider provider;

    private Uri backup;

    @Before
    public void createBackup() throws IOException {
        PatchSettings.initialize(this.context);
        PatchSettings.recordAutoBackup(1L, AutoBackupResult.SAVED.key());
        this.provider = Robolectric.setupContentProvider(FailingProvider.class, AUTHORITY);
        this.backup = Uri.fromFile(File.createTempFile("backup", ".zip", this.context.getCacheDir()));
    }

    @After
    public void clearState() {
        PatchSettings.resetToDefaults();
        ChatBackup.clearCopyFailure();
    }

    @Test
    public void recordsFailureWhenProviderCannotCreateFile() {
        this.provider.createsFiles = false;

        AutoBackup.saveToFolder(this.context, this.backup, FOLDER);

        Assert.assertEquals(AutoBackupResult.FAILED.key(), PatchSettings.autoBackupLastResult());
        Assert.assertTrue(PatchSettings.autoBackupLastTime() > 1L);
    }

    @Test
    public void recordsFailureAndDeletesFileWhenProviderCannotOpenIt() {
        AutoBackup.saveToFolder(this.context, this.backup, FOLDER);

        Assert.assertEquals(AutoBackupResult.FAILED.key(), PatchSettings.autoBackupLastResult());
        Assert.assertTrue(this.provider.deletedFile);
    }

    @Test
    public void reportsUnwritableTarget() {
        Assert.assertFalse(ChatBackup.copy(this.context.getContentResolver(), this.backup, DOCUMENT));
    }

    @Test
    public void reportsUnreadableSource() {
        Assert.assertFalse(ChatBackup.copy(this.context.getContentResolver(), DOCUMENT, this.backup));
    }

    @Test
    public void failedFolderBackupReplacesCompletionMessage() {
        ChatBackup.saveToTarget(this.context, this.backup, BackupTarget.toFolder(FOLDER));

        Assert.assertEquals(ERROR_ID, ChatBackup.shownMessageId(COMPLETE_ID, COMPLETE_ID, ERROR_ID));
        Assert.assertEquals(OTHER_ID, ChatBackup.shownMessageId(OTHER_ID, COMPLETE_ID, ERROR_ID));
    }

    @Test
    public void failedFileBackupReplacesCompletionMessage() {
        ChatBackup.saveToTarget(this.context, this.backup, BackupTarget.toFile(DOCUMENT));

        Assert.assertEquals(ERROR_ID, ChatBackup.shownMessageId(COMPLETE_ID, COMPLETE_ID, ERROR_ID));
    }

    @Test
    public void clearedFailureKeepsCompletionMessage() {
        ChatBackup.saveToTarget(this.context, this.backup, BackupTarget.toFile(DOCUMENT));
        ChatBackup.clearCopyFailure();

        Assert.assertEquals(COMPLETE_ID, ChatBackup.shownMessageId(COMPLETE_ID, COMPLETE_ID, ERROR_ID));
    }

    public static final class FailingProvider extends ContentProvider {

        private boolean createsFiles = true;

        private boolean deletedFile;

        @Override
        public boolean onCreate() {
            return true;
        }

        @Override
        public Bundle call(String method, String argument, Bundle extras) {
            if (method.endsWith("deleteDocument")) {
                this.deletedFile = true;
                return new Bundle();
            }
            if (!this.createsFiles) {
                throw new IllegalStateException("Cannot create the file");
            }
            Bundle created = new Bundle();
            created.putParcelable("uri", DOCUMENT);
            return created;
        }

        @Override
        public ParcelFileDescriptor openFile(Uri uri, String mode) {
            throw new IllegalStateException("Cannot open the file");
        }

        @Override
        public Cursor query(Uri uri, String[] projection, String selection, String[] arguments, String order) {
            return null;
        }

        @Override
        public String getType(Uri uri) {
            return null;
        }

        @Override
        public Uri insert(Uri uri, ContentValues values) {
            return null;
        }

        @Override
        public int delete(Uri uri, String selection, String[] arguments) {
            return 0;
        }

        @Override
        public int update(Uri uri, ContentValues values, String selection, String[] arguments) {
            return 0;
        }

    }

}
