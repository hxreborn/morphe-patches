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
package app.hxreborn.extension.viber.contacts;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hxreborn.extension.viber.chatbackup.BackupFolder;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class ContactPhotoExportTest {

    private static final String DOCUMENTS = "app.hxreborn.test.documents";

    private static final Uri FOLDER = DocumentsContract.buildTreeDocumentUri(DOCUMENTS, "root");

    private static final String NUMBER = "+15550100001";

    @Rule
    public final TemporaryFolder storage = new TemporaryFolder();

    private final Context context = RuntimeEnvironment.getApplication();

    private SQLiteDatabase contacts;

    private File exported;

    private File photos;

    @Before
    public void createProviders() throws IOException {
        this.contacts = Robolectric.setupContentProvider(Contacts.class,
                "com.viber.voip.provider.vibercontacts").database;
        this.photos = this.storage.newFolder("photos");
        Robolectric.setupContentProvider(Photos.class, "com.viber.voip.provider.internal_files").root = this.photos;
        this.exported = this.storage.newFolder("exported");
        Robolectric.setupContentProvider(Documents.class, DOCUMENTS).root = this.exported;
    }

    @After
    public void closeContacts() {
        this.contacts.close();
    }

    @Test
    public void savesLargePhotoUnderPhoneNumber() throws IOException {
        addContact(NUMBER, "first");
        addPhoto("image_id/first", "small");
        addPhoto("hd/image_id/first", "large");

        export();

        Assert.assertEquals("large", exportedText(NUMBER + ".jpg"));
        Assert.assertEquals("Contact photos saved: 1 of 1", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void savesThumbnailWithoutLargePhoto() throws IOException {
        addContact(NUMBER, "first");
        addPhoto("image_id/first", "small");

        export();

        Assert.assertEquals("small", exportedText(NUMBER + ".jpg"));
    }

    @Test
    public void replacesPhotoOnSecondExport() throws IOException {
        addContact(NUMBER, "first");
        addPhoto("hd/image_id/first", "a long first photo");
        export();
        addPhoto("hd/image_id/first", "new photo");

        export();

        Assert.assertArrayEquals(new String[] { NUMBER + ".jpg" }, this.exported.list());
        Assert.assertEquals("new photo", exportedText(NUMBER + ".jpg"));
    }

    @Test
    public void continuesAfterMissingPhoto() throws IOException {
        addContact(NUMBER, "missing");
        addContact("+15550100002", "second");
        addPhoto("hd/image_id/second", "second photo");

        export();

        Assert.assertArrayEquals(new String[] { "+15550100002.jpg" }, this.exported.list());
        Assert.assertEquals("Contact photos saved: 1 of 2", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void skipsContactWithoutPhotoAndNumberOutsideContacts() throws IOException {
        addContact(NUMBER, "");
        addViberNumber("+15550100003", "stranger");
        addPhoto("hd/image_id/stranger", "stranger photo");

        export();

        Assert.assertEquals(0, this.exported.list().length);
        Assert.assertEquals("No contact has a Viber photo", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void releasesFolderAfterExport() {
        export();

        Assert.assertTrue(this.context.getContentResolver().getPersistedUriPermissions().isEmpty());
    }

    @Test
    public void keepsAccessHeldBeforeExport() {
        BackupFolder.keepAccess(this.context.getContentResolver(), FOLDER);

        export();

        Assert.assertTrue(BackupFolder.hasAccess(this.context.getContentResolver(), FOLDER));
    }

    @Test
    public void reportsUnreadableContacts() {
        this.contacts.execSQL("DROP TABLE vibernumbers");

        export();

        Assert.assertEquals("Could not save the contact photos", ShadowToast.getTextOfLatestToast());
    }

    private void export() {
        ContactPhotoExport.export(this.context, FOLDER);
        ShadowLooper.idleMainLooper();
    }

    private void addContact(String number, String photoId) {
        this.contacts.execSQL("INSERT INTO phonebookdata VALUES (?, 0)", new Object[] { number });
        addViberNumber(number, photoId);
    }

    private void addViberNumber(String number, String photoId) {
        this.contacts.execSQL("INSERT INTO vibernumbers VALUES (?, ?)", new Object[] { number, photoId });
    }

    private void addPhoto(String path, String content) throws IOException {
        File photo = new File(this.photos, path);
        Files.createDirectories(photo.getParentFile().toPath());
        Files.write(photo.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    private String exportedText(String name) throws IOException {
        return new String(Files.readAllBytes(new File(this.exported, name).toPath()), StandardCharsets.UTF_8);
    }

    public static final class Contacts extends TestProvider {

        private final SQLiteDatabase database = SQLiteDatabase.create(null);

        @Override
        public boolean onCreate() {
            this.database.execSQL("CREATE TABLE phonebookdata (data2 TEXT, mime_type INTEGER)");
            this.database.execSQL("CREATE TABLE vibernumbers (canonized_number TEXT, photo TEXT)");
            return true;
        }

        @Override
        public Cursor query(Uri uri, String[] projection, String selection, String[] arguments, String order) {
            return this.database.query(uri.getLastPathSegment(), projection, selection, arguments, null, null, order);
        }

    }

    public static final class Photos extends TestProvider {

        private File root;

        @Override
        public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
            return ParcelFileDescriptor.open(new File(this.root, uri.getPath()), ParcelFileDescriptor.parseMode(mode));
        }

    }

    public static final class Documents extends TestProvider {

        private File root;

        @Override
        public Bundle call(String method, String argument, Bundle extras) {
            Bundle created = new Bundle();
            created.putParcelable("uri", DocumentsContract.buildDocumentUriUsingTree(FOLDER,
                    extras.getString(DocumentsContract.Document.COLUMN_DISPLAY_NAME)));
            return created;
        }

        @Override
        public Cursor query(Uri uri, String[] projection, String selection, String[] arguments, String order) {
            MatrixCursor files = new MatrixCursor(projection);
            for (String name : this.root.list()) {
                files.addRow(new Object[] { name, name });
            }
            return files;
        }

        @Override
        public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
            return ParcelFileDescriptor.open(new File(this.root, DocumentsContract.getDocumentId(uri)),
                    ParcelFileDescriptor.parseMode(mode));
        }

    }

    public abstract static class TestProvider extends ContentProvider {

        @Override
        public boolean onCreate() {
            return true;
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
