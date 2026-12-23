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
package app.hxreborn.extension.deepseek.wallpaper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.ExifOrientation;

final class WallpaperStore {

    static final int MAX_EDGE_PX = 2560;

    private static final String TEMPORARY_SUFFIX = ".tmp";

    private static final int JPEG_QUALITY = 90;

    private static final int QUARTER_TURN = 90;

    private static final int HALF_TURN = 180;

    private static final int THREE_QUARTER_TURN = 270;

    private static final Object STATE_LOCK = new Object();

    private static int generation;

    private WallpaperStore() {
    }

    static File file(Context context) {
        return new File(PatchSettings.personalFiles(context), PatchSettings.WALLPAPER_FILE);
    }

    static boolean exists(Context context) {
        return file(context).isFile();
    }

    static boolean remove(Context context) {
        synchronized (STATE_LOCK) {
            generation++;
            String previous = PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE);
            if (!PatchSettings.setText(PatchSettings.CHAT_WALLPAPER_PICTURE, "")) {
                PatchSettings.setText(PatchSettings.CHAT_WALLPAPER_PICTURE, previous);
                return false;
            }
            File saved = file(context);
            if (saved.exists() && !saved.delete()) {
                Log.w(PatchSettings.LOG_TAG, "Could not delete the saved wallpaper");
                PatchSettings.setText(PatchSettings.CHAT_WALLPAPER_PICTURE, previous);
                return false;
            }
            return true;
        }
    }

    static int importTicket() {
        synchronized (STATE_LOCK) {
            return ++generation;
        }
    }

    static boolean isCurrent(int ticket) {
        synchronized (STATE_LOCK) {
            return generation == ticket;
        }
    }

    static int sampleSize(int width, int height, int targetLongEdge) {
        int longEdge = Math.max(width, height);
        int sample = 1;
        while (targetLongEdge > 0 && longEdge / (sample * 2) >= targetLongEdge) {
            sample *= 2;
        }
        return sample;
    }

    static int rotationDegrees(int exifOrientation) {
        switch (exifOrientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
            case ExifInterface.ORIENTATION_TRANSPOSE:
                return QUARTER_TURN;
            case ExifInterface.ORIENTATION_ROTATE_180:
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                return HALF_TURN;
            case ExifInterface.ORIENTATION_ROTATE_270:
            case ExifInterface.ORIENTATION_TRANSVERSE:
                return THREE_QUARTER_TURN;
            default:
                return 0;
        }
    }

    static boolean isMirrored(int exifOrientation) {
        switch (exifOrientation) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
            case ExifInterface.ORIENTATION_TRANSPOSE:
            case ExifInterface.ORIENTATION_TRANSVERSE:
                return true;
            default:
                return false;
        }
    }

    static float scaleToMaxEdge(int width, int height) {
        int longEdge = Math.max(width, height);
        return (longEdge > MAX_EDGE_PX) ? (float) MAX_EDGE_PX / longEdge : 1f;
    }

    static File staging(Context context, int ticket) {
        return new File(file(context).getPath() + "." + ticket + TEMPORARY_SUFFIX);
    }

    static File stage(Context context, Uri source, int ticket) {
        return isCurrent(ticket) ? decodeAndStage(context, source, ticket) : null;
    }

    private static File decodeAndStage(Context context, Uri source, int ticket) {
        File copy = null;
        try {
            copy = ExifOrientation.copyToCache(context, source);
            if (copy == null) {
                return null;
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(copy.getPath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, MAX_EDGE_PX);
            Bitmap decoded = BitmapFactory.decodeFile(copy.getPath(), options);
            if (decoded == null) {
                return null;
            }
            int orientation = ExifOrientation.read(copy, bounds.outMimeType);
            return write(staging(context, ticket), normalize(decoded, orientation));
        } catch (IOException | SecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "Could not read the chosen wallpaper", ex);
            return null;
        } catch (OutOfMemoryError ex) {
            Log.w(PatchSettings.LOG_TAG, "The chosen wallpaper is too large to decode", ex);
            return null;
        } finally {
            ExifOrientation.delete(copy);
        }
    }

    static Bitmap load(Context context, int targetLongEdge) {
        File saved = file(context);
        if (!saved.isFile()) {
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(saved.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            Log.w(PatchSettings.LOG_TAG, "The saved wallpaper is unreadable");
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, targetLongEdge);
        try {
            return BitmapFactory.decodeFile(saved.getPath(), options);
        } catch (OutOfMemoryError ex) {
            Log.w(PatchSettings.LOG_TAG, "The saved wallpaper is too large to decode", ex);
            return null;
        }
    }

    private static Bitmap normalize(Bitmap decoded, int exifOrientation) {
        int degrees = rotationDegrees(exifOrientation);
        boolean mirrored = isMirrored(exifOrientation);
        float scale = scaleToMaxEdge(decoded.getWidth(), decoded.getHeight());
        if (degrees == 0 && !mirrored && scale == 1f) {
            return decoded;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        if (mirrored) {
            matrix.postScale(-1f, 1f);
        }
        matrix.postScale(scale, scale);
        return Bitmap.createBitmap(decoded, 0, 0, decoded.getWidth(), decoded.getHeight(), matrix, true);
    }

    private static File write(File staged, Bitmap picture) throws IOException {
        File folder = staged.getParentFile();
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("Wallpaper folder could not be created");
        }
        boolean written = false;
        try {
            try (FileOutputStream output = new FileOutputStream(staged)) {
                written = picture.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output);
            }
        } finally {
            if (!written) {
                discard(staged);
            }
        }
        return written ? staged : null;
    }

    static boolean publish(Context context, File staged, int ticket, String stamp) {
        if (staged == null) {
            return false;
        }
        synchronized (STATE_LOCK) {
            File saved = file(context);
            boolean published = generation == ticket && saved.getParentFile().equals(staged.getParentFile())
                    && replaceSaved(staged, saved, stamp);
            if (!published) {
                discard(staged);
            }
            return published;
        }
    }

    private static boolean replaceSaved(File staged, File saved, String stamp) {
        String previous = PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE);
        if (!PatchSettings.setText(PatchSettings.CHAT_WALLPAPER_PICTURE, stamp)) {
            PatchSettings.setText(PatchSettings.CHAT_WALLPAPER_PICTURE, previous);
            return false;
        }
        if (staged.renameTo(saved)) {
            return true;
        }
        PatchSettings.setText(PatchSettings.CHAT_WALLPAPER_PICTURE, previous);
        return false;
    }

    private static void discard(File staged) {
        if (staged.exists() && !staged.delete()) {
            Log.w(PatchSettings.LOG_TAG, "Could not delete the temporary wallpaper");
        }
    }

}
