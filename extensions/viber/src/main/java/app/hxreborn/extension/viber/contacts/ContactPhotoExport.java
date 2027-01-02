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

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;
import app.hxreborn.extension.shared.streams.Streams;
import app.hxreborn.extension.viber.PatchSettings;
import app.hxreborn.extension.viber.chatbackup.BackupFolder;

@SuppressWarnings("unused")
public final class ContactPhotoExport {

    private static final String VIBER_NUMBERS = "content://com.viber.voip.provider.vibercontacts/vibernumbers";

    private static final String LARGE_PHOTOS = "content://com.viber.voip.provider.internal_files/hd/image_id";

    private static final String THUMBNAILS = "content://com.viber.voip.provider.internal_files/image_id";

    private static final String[] NUMBER_AND_PHOTO = { "canonized_number", "photo" };

    private static final String OWN_CONTACTS_WITH_PHOTO = "photo <> '' AND canonized_number IN "
            + "(SELECT data2 FROM phonebookdata WHERE mime_type = 0)";

    private static final String JPEG_TYPE = "image/jpeg";

    private static final String JPEG_EXTENSION = ".jpg";

    private static final String WORKER_NAME = "hxContactPhotos";

    private ContactPhotoExport() {
    }

    public static void chooseFolder(Activity activity) {
        Context context = activity.getApplicationContext();
        DocumentRequest.openTree(activity, (current, folder) -> {
            if (folder == null) {
                showFailure(context);
                return;
            }
            showToast(context, MenuStrings.text(context, "hx_viber_contact_photos_started", "Saving contact photos"));
            new Thread(() -> export(context, folder), WORKER_NAME).start();
        });
    }

    static synchronized void export(Context context, Uri folder) {
        ContentResolver resolver = context.getContentResolver();
        boolean hadAccess = BackupFolder.hasAccess(resolver, folder);
        try {
            BackupFolder.keepAccess(resolver, folder);
            Map<String, String> photos = photoIdsByNumber(resolver);
            int saved = savePhotos(resolver, folder, photos);
            showToast(context,
                    photos.isEmpty()
                            ? MenuStrings.text(context, "hx_viber_contact_photos_none", "No contact has a Viber photo")
                            : MenuStrings.text(context, "hx_viber_contact_photos_saved",
                                    "Contact photos saved: %1$d of %2$d", saved, photos.size()));
        } catch (RuntimeException ex) {
            logFailure("Contact photo export failed", ex);
            showFailure(context);
        } finally {
            if (!hadAccess) {
                BackupFolder.release(resolver, folder);
            }
        }
    }

    private static Map<String, String> photoIdsByNumber(ContentResolver resolver) {
        Map<String, String> photos = new HashMap<>();
        try (Cursor rows = resolver.query(Uri.parse(VIBER_NUMBERS), NUMBER_AND_PHOTO, OWN_CONTACTS_WITH_PHOTO, null,
                null)) {
            if (rows == null) {
                throw new IllegalStateException("Viber returned no contacts");
            }
            while (rows.moveToNext()) {
                photos.put(rows.getString(0), rows.getString(1));
            }
        }
        return photos;
    }

    private static int savePhotos(ContentResolver resolver, Uri folder, Map<String, String> photos) {
        Map<String, Uri> files = BackupFolder.children(resolver, folder);
        int saved = 0;
        for (Map.Entry<String, String> contact : photos.entrySet()) {
            byte[] photo = readPhoto(resolver, contact.getValue());
            String fileName = contact.getKey() + JPEG_EXTENSION;
            if (photo.length > 0 && write(resolver, folder, files.get(fileName), fileName, photo)) {
                saved++;
            }
        }
        return saved;
    }

    private static byte[] readPhoto(ContentResolver resolver, String photoId) {
        byte[] large = read(resolver, LARGE_PHOTOS, photoId);
        return (large.length > 0) ? large : read(resolver, THUMBNAILS, photoId);
    }

    private static byte[] read(ContentResolver resolver, String directory, String photoId) {
        try (InputStream input = resolver.openInputStream(Uri.withAppendedPath(Uri.parse(directory), photoId))) {
            return (input != null) ? Streams.readAll(input) : new byte[0];
        } catch (IOException | RuntimeException ex) {
            logFailure("Cannot read a contact photo", ex);
            return new byte[0];
        }
    }

    private static boolean write(ContentResolver resolver, Uri folder, Uri existing, String fileName, byte[] photo) {
        try {
            Uri file = (existing != null) ? existing : BackupFolder.create(resolver, folder, JPEG_TYPE, fileName);
            try (OutputStream output = resolver.openOutputStream(file, "wt")) {
                if (output == null) {
                    return false;
                }
                output.write(photo);
                return true;
            }
        } catch (IOException | RuntimeException ex) {
            logFailure("Cannot write a contact photo", ex);
            return false;
        }
    }

    private static void logFailure(String message, Exception failure) {
        Log.w(PatchSettings.LOG_TAG, message + ": " + failure.getClass().getSimpleName());
    }

    private static void showFailure(Context context) {
        showToast(context,
                MenuStrings.text(context, "hx_viber_contact_photos_failed", "Could not save the contact photos"));
    }

    private static void showToast(Context context, String message) {
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, message, Toast.LENGTH_LONG).show());
    }

}
