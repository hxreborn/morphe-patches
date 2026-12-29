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

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.util.Log;

@SuppressWarnings("unused")
public final class AppSaver {

    private static final String LOG_TAG = "hxApkExtractor";

    private static final String APK_TYPE = "application/vnd.android.package-archive";

    private static final String SPLIT_APKS_TYPE = "application/octet-stream";

    private static final String SPLIT_APKS_EXTENSION = ".apks";

    private static final String BASE_APK_NAME = "base.apk";

    private static final int BUFFER_BYTES = 64 * 1024;

    private static int savedCount;

    private AppSaver() {

    }

    public static Uri save(Context context, Uri folder, String name, FileInputStream source) throws IOException {
        final File baseApk = ((SourceApk) source).file();
        final String[] splitApks = splitApks(context.getPackageManager(), baseApk);
        final ContentResolver resolver = context.getContentResolver();
        final Uri document = (splitApks.length == 0) ? createDocument(resolver, folder, APK_TYPE, name)
                : createDocument(resolver, folder, SPLIT_APKS_TYPE, name + SPLIT_APKS_EXTENSION);

        try (OutputStream output = openDocument(resolver, document)) {
            if (splitApks.length == 0) {
                copy(baseApk, output);
            } else {
                writeArchive(baseApk, splitApks, output);
            }
        } catch (IOException | RuntimeException ex) {
            deleteDocument(resolver, document);
            throw ex;
        }

        return document;
    }

    public static void saveSelected(Context context, Uri folder, String name, FileInputStream source) {
        try {
            save(context, folder, name, source);
            savedCount++;
        } catch (IOException | RuntimeException ex) {
            Log.w(LOG_TAG, "Cannot save a selected app", ex);
        }
    }

    public static String finishSelected(int selectedCount) {
        final int finishedCount = savedCount;

        savedCount = 0;

        return (finishedCount == selectedCount) ? String.valueOf(selectedCount) : finishedCount + "/" + selectedCount;
    }

    public static boolean canShare(boolean shareRequested, Uri document) {
        return shareRequested && document != null;
    }

    public static String shareType(Context context, Uri document) {
        final String type = context.getContentResolver().getType(document);

        return (type != null) ? type : SPLIT_APKS_TYPE;
    }

    private static String[] splitApks(PackageManager packageManager, File baseApk) throws FileNotFoundException {
        for (ApplicationInfo app : packageManager.getInstalledApplications(0)) {
            if (baseApk.getPath().equals(app.publicSourceDir)) {
                return (app.splitPublicSourceDirs != null) ? app.splitPublicSourceDirs : new String[0];
            }
        }

        throw new FileNotFoundException("The app was updated or removed after it was listed");
    }

    private static Uri createDocument(ContentResolver resolver, Uri folder, String type, String name)
            throws IOException {
        final Uri parent = DocumentsContract.buildDocumentUriUsingTree(folder,
                DocumentsContract.getTreeDocumentId(folder));
        final Uri document = DocumentsContract.createDocument(resolver, parent, type, name);

        if (document == null) {
            throw new IOException("The chosen folder did not accept a new file");
        }

        return document;
    }

    private static OutputStream openDocument(ContentResolver resolver, Uri document) throws IOException {
        final OutputStream output = resolver.openOutputStream(document, "w");

        if (output == null) {
            throw new IOException("The new file cannot be opened");
        }

        return output;
    }

    private static void writeArchive(File baseApk, String[] splitApks, OutputStream output) throws IOException {
        try (ZipOutputStream archive = new ZipOutputStream(new BufferedOutputStream(output, BUFFER_BYTES))) {
            archive.setLevel(Deflater.NO_COMPRESSION);
            addEntry(archive, BASE_APK_NAME, baseApk);

            for (String splitApk : splitApks) {
                final File file = new File(splitApk);

                addEntry(archive, file.getName(), file);
            }
        }
    }

    private static void addEntry(ZipOutputStream archive, String name, File file) throws IOException {
        archive.putNextEntry(new ZipEntry(name));
        copy(file, archive);
        archive.closeEntry();
    }

    private static void copy(File file, OutputStream output) throws IOException {
        try (InputStream input = new FileInputStream(file)) {
            final byte[] buffer = new byte[BUFFER_BYTES];
            int count;

            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
        }
    }

    private static void deleteDocument(ContentResolver resolver, Uri document) {
        try {
            DocumentsContract.deleteDocument(resolver, document);
        } catch (FileNotFoundException | RuntimeException ex) {
            Log.w(LOG_TAG, "Cannot delete an incomplete file", ex);
        }
    }

}
