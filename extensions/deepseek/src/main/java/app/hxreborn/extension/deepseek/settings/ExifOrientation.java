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
package app.hxreborn.extension.deepseek.settings;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import android.content.Context;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

public final class ExifOrientation {

    private static final String JPEG_MIME_TYPE = "image/jpeg";

    private static final String PNG_MIME_TYPE = "image/png";

    private static final String WEBP_MIME_TYPE = "image/webp";

    private static final List<String> HEIF_MIME_TYPES = Arrays.asList("image/heif", "image/heic");

    private static final int HEIF_MIN_SDK = 28;

    private static final byte[] PNG_SIGNATURE = { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A };

    private static final int PNG_CHUNK_HEADER_BYTES = 8;

    private static final int PNG_CRC_BYTES = 4;

    private static final String PNG_EXIF_CHUNK = "eXIf";

    private static final String PNG_IMAGE_DATA_CHUNK = "IDAT";

    private static final String PNG_END_CHUNK = "IEND";

    private static final int WEBP_HEADER_BYTES = 12;

    private static final int WEBP_CHUNK_HEADER_BYTES = 8;

    private static final String WEBP_EXIF_CHUNK = "EXIF";

    private static final byte[] EXIF_PREFIX = { 'E', 'x', 'i', 'f', 0, 0 };

    private static final int FOUR_CC_BYTES = 4;

    private static final int MAX_EXIF_BYTES = 1 << 20;

    private static final int TIFF_HEADER_BYTES = 8;

    private static final int TIFF_MAGIC = 42;

    private static final int TIFF_ENTRY_BYTES = 12;

    private static final int TIFF_ORIENTATION_TAG = 0x0112;

    private static final int TIFF_SHORT_TYPE = 3;

    private static final int ORIENTATION_MAX = 8;

    private static final String COPY_PREFIX = "hx_exif_";

    private static final String COPY_SUFFIX = ".tmp";

    private static final int COPY_BUFFER_BYTES = 8192;

    private ExifOrientation() {
    }

    public static File copyToCache(Context context, Uri source) throws IOException {
        File copy = null;
        try (InputStream input = context.getContentResolver().openInputStream(source)) {
            if (input == null) {
                return null;
            }
            copy = File.createTempFile(COPY_PREFIX, COPY_SUFFIX, context.getCacheDir());
            try (FileOutputStream output = new FileOutputStream(copy)) {
                byte[] buffer = new byte[COPY_BUFFER_BYTES];
                int length;
                while ((length = input.read(buffer)) != -1) {
                    output.write(buffer, 0, length);
                }
            }
        } catch (IOException | RuntimeException ex) {
            delete(copy);
            throw ex;
        }
        return copy;
    }

    public static int read(File picture, String mimeType) {
        try {
            if (JPEG_MIME_TYPE.equals(mimeType)
                    || (HEIF_MIME_TYPES.contains(mimeType) && Build.VERSION.SDK_INT >= HEIF_MIN_SDK)) {
                return new ExifInterface(picture.getPath()).getAttributeInt(ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL);
            }
            if (PNG_MIME_TYPE.equals(mimeType) || WEBP_MIME_TYPE.equals(mimeType)) {
                try (RandomAccessFile file = new RandomAccessFile(picture, "r")) {
                    byte[] tiff = PNG_MIME_TYPE.equals(mimeType) ? findPngExif(file) : findWebpExif(file);
                    return tiffOrientation(tiff);
                }
            }
            return ExifInterface.ORIENTATION_NORMAL;
        } catch (IOException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading the picture orientation failed", ex);
            return ExifInterface.ORIENTATION_NORMAL;
        }
    }

    private static byte[] findPngExif(RandomAccessFile file) throws IOException {
        byte[] signature = new byte[PNG_SIGNATURE.length];
        if (file.length() < signature.length) {
            return null;
        }
        file.readFully(signature);
        if (!Arrays.equals(PNG_SIGNATURE, signature)) {
            return null;
        }
        byte[] header = new byte[PNG_CHUNK_HEADER_BYTES];
        long position = signature.length;
        while (position + header.length <= file.length()) {
            file.seek(position);
            file.readFully(header);
            long length = unsigned(header, 0, FOUR_CC_BYTES, true);
            String type = new String(header, FOUR_CC_BYTES, FOUR_CC_BYTES, StandardCharsets.ISO_8859_1);
            if (PNG_EXIF_CHUNK.equals(type)) {
                return readBlock(file, length);
            }
            if (PNG_IMAGE_DATA_CHUNK.equals(type) || PNG_END_CHUNK.equals(type)) {
                return null;
            }
            position += header.length + length + PNG_CRC_BYTES;
        }
        return null;
    }

    private static byte[] findWebpExif(RandomAccessFile file) throws IOException {
        byte[] header = new byte[WEBP_HEADER_BYTES];
        if (file.length() < header.length) {
            return null;
        }
        file.readFully(header);
        if (!"RIFF".equals(new String(header, 0, FOUR_CC_BYTES, StandardCharsets.ISO_8859_1))
                || !"WEBP".equals(new String(header, 8, FOUR_CC_BYTES, StandardCharsets.ISO_8859_1))) {
            return null;
        }
        byte[] chunkHeader = new byte[WEBP_CHUNK_HEADER_BYTES];
        long position = header.length;
        while (position + chunkHeader.length <= file.length()) {
            file.seek(position);
            file.readFully(chunkHeader);
            long size = unsigned(chunkHeader, FOUR_CC_BYTES, FOUR_CC_BYTES, false);
            if (WEBP_EXIF_CHUNK.equals(new String(chunkHeader, 0, FOUR_CC_BYTES, StandardCharsets.ISO_8859_1))) {
                byte[] block = readBlock(file, size);
                if (block != null && startsWith(block, EXIF_PREFIX)) {
                    return Arrays.copyOfRange(block, EXIF_PREFIX.length, block.length);
                }
                return block;
            }
            position += chunkHeader.length + size + (size & 1);
        }
        return null;
    }

    private static byte[] readBlock(RandomAccessFile file, long length) throws IOException {
        if (length > MAX_EXIF_BYTES || file.getFilePointer() + length > file.length()) {
            return null;
        }
        byte[] block = new byte[(int) length];
        file.readFully(block);
        return block;
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        return data.length >= prefix.length && Arrays.equals(prefix, Arrays.copyOf(data, prefix.length));
    }

    private static int tiffOrientation(byte[] tiff) {
        if (tiff == null || tiff.length < TIFF_HEADER_BYTES) {
            return ExifInterface.ORIENTATION_NORMAL;
        }
        boolean bigEndian = tiff[0] == 'M' && tiff[1] == 'M';
        if (!bigEndian && !(tiff[0] == 'I' && tiff[1] == 'I')) {
            return ExifInterface.ORIENTATION_NORMAL;
        }
        if (unsigned(tiff, 2, 2, bigEndian) != TIFF_MAGIC) {
            return ExifInterface.ORIENTATION_NORMAL;
        }
        long directoryOffset = unsigned(tiff, 4, 4, bigEndian);
        if (directoryOffset > tiff.length - 2) {
            return ExifInterface.ORIENTATION_NORMAL;
        }
        int directory = (int) directoryOffset;
        long entryCount = unsigned(tiff, directory, 2, bigEndian);
        for (int index = 0; index < entryCount; index++) {
            int entry = directory + 2 + index * TIFF_ENTRY_BYTES;
            if (entry + TIFF_ENTRY_BYTES > tiff.length) {
                return ExifInterface.ORIENTATION_NORMAL;
            }
            if (unsigned(tiff, entry, 2, bigEndian) == TIFF_ORIENTATION_TAG) {
                long orientation = unsigned(tiff, entry + 8, 2, bigEndian);
                if (unsigned(tiff, entry + 2, 2, bigEndian) == TIFF_SHORT_TYPE && orientation >= 1
                        && orientation <= ORIENTATION_MAX) {
                    return (int) orientation;
                }
                return ExifInterface.ORIENTATION_NORMAL;
            }
        }
        return ExifInterface.ORIENTATION_NORMAL;
    }

    private static long unsigned(byte[] data, int offset, int length, boolean bigEndian) {
        long value = 0;
        for (int index = 0; index < length; index++) {
            value = (value << 8) | (data[bigEndian ? offset + index : offset + length - 1 - index] & 0xFF);
        }
        return value;
    }

    public static void delete(File copy) {
        if (copy != null && !copy.delete()) {
            Log.w(PatchSettings.LOG_TAG, "Deleting the temporary picture copy failed");
        }
    }

}
