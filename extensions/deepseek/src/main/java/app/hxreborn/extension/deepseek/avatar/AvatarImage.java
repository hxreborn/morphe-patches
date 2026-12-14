/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.deepseek.avatar;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.CRC32;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.ExifOrientation;

final class AvatarImage {

    private static final int SIZE_PX = 256;

    private static final int MAX_LONG_EDGE_PX = 8192;

    private static final String DIRECTORY = "hx_deepseek";

    private static final String FILE_PREFIX = "assistant_avatar_";

    private static final String FILE_SUFFIX = ".png";

    private static final String STAGING_SUFFIX = ".tmp";

    private static final int PNG_QUALITY = 100;

    private static final int HALF_TURN_DEGREES = 180;

    private static final int QUARTER_TURN_DEGREES = 90;

    private static final int THREE_QUARTER_TURN_DEGREES = 270;

    private static final float MIRROR_SCALE = -1f;

    private static final float KEEP_SCALE = 1f;

    private static final Object STATE_LOCK = new Object();

    private static int generation;

    private AvatarImage() {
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

    static boolean saveMode(AvatarMode mode) {
        synchronized (STATE_LOCK) {
            String previous = PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_MODE);
            if (!PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_MODE, mode.key())) {
                PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_MODE, previous);
                return false;
            }
            generation++;
            return true;
        }
    }

    static boolean importPicture(Context context, Uri source, int ticket) {
        if (source == null || !isCurrent(ticket)) {
            return false;
        }
        byte[] png = render(context, source);
        if (png == null) {
            return false;
        }
        synchronized (STATE_LOCK) {
            return generation == ticket && commit(context, png);
        }
    }

    private static byte[] render(Context context, Uri source) {
        Bitmap decoded = decode(context, source);
        if (decoded == null) {
            return null;
        }
        Bitmap circle = circle(decoded);
        decoded.recycle();
        byte[] png = encode(circle);
        circle.recycle();
        return png;
    }

    private static boolean commit(Context context, byte[] png) {
        File directory = directory(context);
        if (directory == null) {
            return false;
        }
        String name = fileName(checksum(png));
        String previous = PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE);
        String previousMode = PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_MODE);
        File target = new File(directory, name);
        if (!write(target, png)) {
            return false;
        }
        if (!PatchSettings.setTexts(PatchSettings.ASSISTANT_AVATAR_FILE, name, PatchSettings.ASSISTANT_AVATAR_MODE,
                AvatarMode.CUSTOM.key())) {
            PatchSettings.setTexts(PatchSettings.ASSISTANT_AVATAR_FILE, previous, PatchSettings.ASSISTANT_AVATAR_MODE,
                    previousMode);
            if (!name.equals(previous) && !target.delete()) {
                Log.w(PatchSettings.LOG_TAG, "Deleting the unsaved avatar picture failed");
            }
            return false;
        }
        deleteOthers(directory, name);
        return true;
    }

    static File savedFile() {
        Context context = PatchSettings.applicationContext();
        String name = PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE);
        if (context == null || !isAvatarFile(name)) {
            return null;
        }
        return new File(new File(context.getFilesDir(), DIRECTORY), name);
    }

    static boolean hasSavedPicture() {
        File file = savedFile();
        return file != null && file.isFile();
    }

    static Removal removePicture(Context context) {
        synchronized (STATE_LOCK) {
            String previous = PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE);
            String previousMode = PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_MODE);
            String mode = (AssistantAvatar.mode() == AvatarMode.CUSTOM) ? AvatarMode.WHALE.key() : previousMode;
            if (!PatchSettings.setTexts(PatchSettings.ASSISTANT_AVATAR_FILE, "", PatchSettings.ASSISTANT_AVATAR_MODE,
                    mode)) {
                PatchSettings.setTexts(PatchSettings.ASSISTANT_AVATAR_FILE, previous,
                        PatchSettings.ASSISTANT_AVATAR_MODE, previousMode);
                return Removal.SETTINGS_FAILED;
            }
            generation++;
            return filesRemoval(context);
        }
    }

    static Removal reset(Context context) {
        synchronized (STATE_LOCK) {
            generation++;
            if (!PatchSettings.setTexts(PatchSettings.ASSISTANT_AVATAR_FILE, "", PatchSettings.ASSISTANT_AVATAR_MODE,
                    "")) {
                Log.w(PatchSettings.LOG_TAG, "Clearing the avatar settings failed");
                return Removal.SETTINGS_FAILED;
            }
            return filesRemoval(context);
        }
    }

    private static Removal filesRemoval(Context context) {
        return deleteFiles(context) ? Removal.COMPLETE : Removal.FILES_REMAIN;
    }

    static boolean deleteFiles(Context context) {
        synchronized (STATE_LOCK) {
            return deleteOthers(new File(context.getFilesDir(), DIRECTORY), null);
        }
    }

    static boolean isStagingFile(String name) {
        return name != null && name.endsWith(STAGING_SUFFIX)
                && isAvatarFile(name.substring(0, name.length() - STAGING_SUFFIX.length()));
    }

    static int sampleSize(int width, int height, int target) {
        int shortEdge = Math.min(width, height);
        int longEdge = Math.max(width, height);
        int sample = 1;
        while (shortEdge / (sample * 2) >= target || longEdge / sample > MAX_LONG_EDGE_PX) {
            sample *= 2;
        }
        return sample;
    }

    static int centerOffset(int length, int side) {
        return (length - side) / 2;
    }

    static String fileName(long checksum) {
        return FILE_PREFIX + Long.toHexString(checksum) + FILE_SUFFIX;
    }

    static boolean isAvatarFile(String name) {
        return name != null && name.startsWith(FILE_PREFIX) && name.endsWith(FILE_SUFFIX)
                && name.indexOf('/') < 0;
    }

    static int rotationDegrees(int orientation) {
        switch (orientation) {
        case ExifInterface.ORIENTATION_ROTATE_90:
        case ExifInterface.ORIENTATION_TRANSPOSE:
            return QUARTER_TURN_DEGREES;
        case ExifInterface.ORIENTATION_ROTATE_180:
        case ExifInterface.ORIENTATION_FLIP_VERTICAL:
            return HALF_TURN_DEGREES;
        case ExifInterface.ORIENTATION_ROTATE_270:
        case ExifInterface.ORIENTATION_TRANSVERSE:
            return THREE_QUARTER_TURN_DEGREES;
        default:
            return 0;
        }
    }

    static boolean isMirrored(int orientation) {
        return orientation == ExifInterface.ORIENTATION_FLIP_HORIZONTAL
                || orientation == ExifInterface.ORIENTATION_FLIP_VERTICAL
                || orientation == ExifInterface.ORIENTATION_TRANSPOSE
                || orientation == ExifInterface.ORIENTATION_TRANSVERSE;
    }

    private static Bitmap decode(Context context, Uri source) {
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
            options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, SIZE_PX);
            Bitmap bitmap = BitmapFactory.decodeFile(copy.getPath(), options);
            return (bitmap != null) ? orient(bitmap, ExifOrientation.read(copy, bounds.outMimeType)) : null;
        } catch (IOException | SecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading the avatar picture failed", ex);
            return null;
        } catch (OutOfMemoryError ex) {
            Log.w(PatchSettings.LOG_TAG, "The chosen avatar picture is too large to decode", ex);
            return null;
        } finally {
            ExifOrientation.delete(copy);
        }
    }

    private static Bitmap orient(Bitmap bitmap, int orientation) {
        int degrees = rotationDegrees(orientation);
        boolean mirrored = isMirrored(orientation);
        if (degrees == 0 && !mirrored) {
            return bitmap;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        if (mirrored) {
            matrix.postScale(MIRROR_SCALE, KEEP_SCALE);
        }
        Bitmap oriented = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        bitmap.recycle();
        return oriented;
    }

    private static Bitmap circle(Bitmap source) {
        int side = Math.min(source.getWidth(), source.getHeight());
        int left = centerOffset(source.getWidth(), side);
        int top = centerOffset(source.getHeight(), side);
        Bitmap result = Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        float radius = SIZE_PX / 2f;
        canvas.drawCircle(radius, radius, radius, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(source, new Rect(left, top, left + side, top + side), new Rect(0, 0, SIZE_PX, SIZE_PX),
                paint);
        return result;
    }

    private static byte[] encode(Bitmap bitmap) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        return bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, output) ? output.toByteArray() : null;
    }

    private static long checksum(byte[] bytes) {
        CRC32 crc = new CRC32();
        crc.update(bytes, 0, bytes.length);
        return crc.getValue();
    }

    private static File directory(Context context) {
        File directory = new File(context.getFilesDir(), DIRECTORY);
        return (directory.isDirectory() || directory.mkdirs()) ? directory : null;
    }

    private static boolean write(File file, byte[] bytes) {
        File staged = new File(file.getParentFile(), file.getName() + STAGING_SUFFIX);
        try (FileOutputStream output = new FileOutputStream(staged)) {
            output.write(bytes);
        } catch (IOException ex) {
            Log.w(PatchSettings.LOG_TAG, "Saving the avatar picture failed", ex);
            discard(staged);
            return false;
        }
        if (!staged.renameTo(file)) {
            Log.w(PatchSettings.LOG_TAG, "Moving the avatar picture into place failed");
            discard(staged);
            return false;
        }
        return true;
    }

    private static void discard(File file) {
        if (file.exists() && !file.delete()) {
            Log.w(PatchSettings.LOG_TAG, "Deleting the staged avatar picture failed");
        }
    }

    private static boolean deleteOthers(File directory, String keep) {
        File[] files = directory.listFiles();
        if (files == null) {
            return true;
        }
        boolean deleted = true;
        for (File file : files) {
            String name = file.getName();
            boolean orphaned = (isAvatarFile(name) && !name.equals(keep)) || isStagingFile(name);
            if (orphaned && !file.delete()) {
                Log.w(PatchSettings.LOG_TAG, "Deleting the old avatar picture failed");
                deleted = false;
            }
        }
        return deleted;
    }

    enum Removal {

        SETTINGS_FAILED, FILES_REMAIN, COMPLETE

    }

}
