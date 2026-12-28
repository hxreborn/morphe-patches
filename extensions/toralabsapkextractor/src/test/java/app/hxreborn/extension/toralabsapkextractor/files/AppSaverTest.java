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
package app.hxreborn.extension.toralabsapkextractor.files;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.database.Cursor;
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
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class AppSaverTest {

    private static final String AUTHORITY = "app.hxreborn.test.documents";

    private static final Uri FOLDER = DocumentsContract.buildTreeDocumentUri(AUTHORITY, "root");

    private static final String PACKAGE = "app.hxreborn.test.saved";

    private static final String APK_TYPE = "application/vnd.android.package-archive";

    private static final String SPLIT_NAME = "split_config.en.apk";

    @Rule
    public final TemporaryFolder installFolder = new TemporaryFolder();

    @Rule
    public final TemporaryFolder savedFolder = new TemporaryFolder();

    private final Context context = RuntimeEnvironment.getApplication();

    private FolderProvider provider;

    private File baseApk;

    private File splitApk;

    @Before
    public void createSources() throws IOException {
        this.provider = Robolectric.setupContentProvider(FolderProvider.class, AUTHORITY);
        this.provider.folder = this.savedFolder.getRoot();
        this.baseApk = writeApk("base.apk", "base");
        this.splitApk = writeApk(SPLIT_NAME, "split");
    }

    @After
    public void clearSelection() {
        AppSaver.finishSelected(0);
    }

    @Test
    public void savesSingleApkUnchanged() throws IOException {
        install();

        AppSaver.save(this.context, FOLDER, "Notes", new SourceApk(this.baseApk));

        Assert.assertEquals(APK_TYPE, this.provider.createdType);
        Assert.assertEquals("Notes", this.provider.createdName);
        Assert.assertArrayEquals(Files.readAllBytes(this.baseApk.toPath()), savedBytes());
    }

    @Test
    public void savesEveryPartOfSplitApp() throws IOException {
        install(this.splitApk.getPath());

        AppSaver.save(this.context, FOLDER, "Notes_1.2", new SourceApk(this.baseApk));

        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("base.apk", "base");
        expected.put(SPLIT_NAME, "split");
        Assert.assertEquals("application/octet-stream", this.provider.createdType);
        Assert.assertEquals("Notes_1.2.apks", this.provider.createdName);
        Assert.assertEquals(expected, archiveEntries(savedBytes()));
    }

    @Test
    public void deletesIncompleteFileWhenPartIsMissing() throws IOException {
        install(this.splitApk.getPath());
        Files.delete(this.splitApk.toPath());

        Assert.assertThrows(FileNotFoundException.class,
                () -> AppSaver.save(this.context, FOLDER, "Notes", new SourceApk(this.baseApk)));

        Assert.assertArrayEquals(new File[0], this.savedFolder.getRoot().listFiles());
    }

    @Test
    public void reportsAppThatIsNoLongerInstalled() {
        Assert.assertThrows(FileNotFoundException.class,
                () -> AppSaver.save(this.context, FOLDER, "Notes", new SourceApk(this.baseApk)));
    }

    @Test
    public void reportsFolderThatRefusesNewFile() {
        install();
        this.provider.acceptsFiles = false;

        Assert.assertThrows(IOException.class,
                () -> AppSaver.save(this.context, FOLDER, "Notes", new SourceApk(this.baseApk)));
    }

    @Test
    public void countsEverySavedApp() {
        install();

        AppSaver.saveSelected(this.context, FOLDER, "Notes", new SourceApk(this.baseApk));

        Assert.assertEquals("1", AppSaver.finishSelected(1));
    }

    @Test
    public void countsFailedAppAsNotSaved() {
        install();
        AppSaver.saveSelected(this.context, FOLDER, "Notes", new SourceApk(this.baseApk));
        AppSaver.saveSelected(this.context, FOLDER, "Gone", new SourceApk(new File("/missing/base.apk")));

        Assert.assertEquals("1/2", AppSaver.finishSelected(2));
    }

    @Test
    public void startsNextSelectionAtZero() {
        install();
        AppSaver.saveSelected(this.context, FOLDER, "Notes", new SourceApk(this.baseApk));
        AppSaver.finishSelected(1);

        Assert.assertEquals("0/1", AppSaver.finishSelected(1));
    }

    @Test
    public void sharesOnlySavedFile() {
        Assert.assertTrue(AppSaver.canShare(true, FOLDER));
        Assert.assertFalse(AppSaver.canShare(true, null));
        Assert.assertFalse(AppSaver.canShare(false, FOLDER));
    }

    @Test
    public void sharesFileWithItsStoredType() throws IOException {
        install();
        Uri document = AppSaver.save(this.context, FOLDER, "Notes", new SourceApk(this.baseApk));

        Assert.assertEquals(APK_TYPE, AppSaver.shareType(this.context, document));
    }

    private File writeApk(String name, String content) throws IOException {
        File file = this.installFolder.newFile(name);
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
        return file;
    }

    private void install(String... splitApks) {
        ApplicationInfo application = new ApplicationInfo();
        application.packageName = PACKAGE;
        application.sourceDir = this.baseApk.getPath();
        application.publicSourceDir = this.baseApk.getPath();
        application.splitSourceDirs = splitApks;
        application.splitPublicSourceDirs = splitApks;
        PackageInfo installed = new PackageInfo();
        installed.packageName = PACKAGE;
        installed.applicationInfo = application;
        Shadows.shadowOf(this.context.getPackageManager()).installPackage(installed);
    }

    private byte[] savedBytes() throws IOException {
        File[] files = this.savedFolder.getRoot().listFiles();
        Assert.assertEquals(1, files.length);
        return Files.readAllBytes(files[0].toPath());
    }

    private static Map<String, String> archiveEntries(byte[] archive) throws IOException {
        Map<String, String> entries = new LinkedHashMap<>();
        try (ZipInputStream input = new ZipInputStream(new ByteArrayInputStream(archive))) {
            for (ZipEntry entry = input.getNextEntry(); entry != null; entry = input.getNextEntry()) {
                entries.put(entry.getName(), new String(input.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
        return entries;
    }

    public static final class FolderProvider extends ContentProvider {

        private File folder;

        private boolean acceptsFiles = true;

        private String createdType;

        private String createdName;

        @Override
        public boolean onCreate() {
            return true;
        }

        @Override
        public Bundle call(String method, String argument, Bundle extras) {
            Bundle result = new Bundle();
            if (method.endsWith("deleteDocument")) {
                Uri document = extras.getParcelable("uri");
                Assert.assertTrue(file(document).delete());
            } else if (this.acceptsFiles) {
                this.createdType = extras.getString(DocumentsContract.Document.COLUMN_MIME_TYPE);
                this.createdName = extras.getString(DocumentsContract.Document.COLUMN_DISPLAY_NAME);
                result.putParcelable("uri", DocumentsContract.buildDocumentUriUsingTree(FOLDER, this.createdName));
            }
            return result;
        }

        @Override
        public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
            return ParcelFileDescriptor.open(file(uri), ParcelFileDescriptor.parseMode("rwt"));
        }

        @Override
        public Cursor query(Uri uri, String[] projection, String selection, String[] arguments, String order) {
            return null;
        }

        @Override
        public String getType(Uri uri) {
            return this.createdType;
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

        private File file(Uri document) {
            return new File(this.folder, DocumentsContract.getDocumentId(document));
        }

    }

}
