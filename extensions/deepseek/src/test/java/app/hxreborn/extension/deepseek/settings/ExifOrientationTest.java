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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

import android.content.Context;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 23, shadows = ExifOrientationTest.FakeExifInterface.class)
public final class ExifOrientationTest {

    private static final String JPEG = "image/jpeg";

    private static final String PNG = "image/png";

    private static final String WEBP = "image/webp";

    private static final String HEIC = "image/heic";

    private static final String GIF = "image/gif";

    private static final byte[] EXIF_PREFIX = { 'E', 'x', 'i', 'f', 0, 0 };

    private static final byte[] PICTURE_BYTES = "picture".getBytes(StandardCharsets.UTF_8);

    private static final Uri PICTURE = Uri.parse("content://hx.test/picture");

    private static final Uri UNREADABLE = Uri.parse("content://hx.test/unreadable");

    private static final Uri UNCLOSABLE = Uri.parse("content://hx.test/unclosable");

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final Context context = RuntimeEnvironment.getApplication();

    private final AtomicInteger openCount = new AtomicInteger();

    @Before
    public void registerPictures() {
        FakeExifInterface.reset();
        Shadows.shadowOf(this.context.getContentResolver()).registerInputStreamSupplier(PICTURE, () -> {
            this.openCount.incrementAndGet();
            return new ByteArrayInputStream(PICTURE_BYTES);
        });
        Shadows.shadowOf(this.context.getContentResolver())
            .registerInputStreamSupplier(UNREADABLE, () -> new InputStream() {

                @Override
                public int read() throws IOException {
                    throw new IOException("unreadable");
                }

            });
        Shadows.shadowOf(this.context.getContentResolver())
            .registerInputStreamSupplier(UNCLOSABLE, () -> new ByteArrayInputStream(PICTURE_BYTES) {

                @Override
                public void close() throws IOException {
                    throw new IOException("unclosable");
                }

            });
    }

    @After
    public void clearFake() {
        FakeExifInterface.reset();
    }

    @Test
    public void copyThePictureToTheCacheOnce() throws IOException {
        File copy = ExifOrientation.copyToCache(this.context, PICTURE);

        Assert.assertArrayEquals(PICTURE_BYTES, Files.readAllBytes(copy.toPath()));
        Assert.assertEquals(copy.getParentFile(), this.context.getCacheDir());
        Assert.assertEquals(1, this.openCount.get());
    }

    @Test
    public void readTheOrientationFromTheCopyOnApi23() throws IOException {
        File copy = ExifOrientation.copyToCache(this.context, PICTURE);

        Assert.assertEquals(FakeExifInterface.ORIENTATION, ExifOrientation.read(copy, JPEG));
        Assert.assertEquals(copy.getPath(), FakeExifInterface.openedPath);
        Assert.assertArrayEquals(PICTURE_BYTES, FakeExifInterface.openedContent);
        Assert.assertEquals(1, this.openCount.get());
    }

    @Test
    public void removeTheTemporaryCopyAfterDeleting() throws IOException {
        File copy = ExifOrientation.copyToCache(this.context, PICTURE);
        ExifOrientation.read(copy, JPEG);

        ExifOrientation.delete(copy);

        Assert.assertFalse(copy.exists());
        Assert.assertEquals(0, this.context.getCacheDir().list().length);
    }

    @Test
    public void readTheOrientationOfAPngWithBigEndianExif() throws IOException {
        File picture = write(png(chunk("tEXt", new byte[3]), chunk("eXIf", tiff(true, 6)), chunk("IEND", new byte[0])));

        Assert.assertEquals(6, ExifOrientation.read(picture, PNG));
        Assert.assertNull(FakeExifInterface.openedPath);
    }

    @Test
    public void readTheOrientationOfAPngWithLittleEndianExif() throws IOException {
        File picture = write(png(chunk("eXIf", tiff(false, 6)), chunk("IEND", new byte[0])));

        Assert.assertEquals(6, ExifOrientation.read(picture, PNG));
    }

    @Test
    public void reportNormalForAPngWithoutExif() throws IOException {
        File picture = write(png(chunk("IDAT", new byte[5]), chunk("IEND", new byte[0])));

        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(picture, PNG));
    }

    @Test
    public void reportNormalForAPngWithExifAfterImageData() throws IOException {
        File picture = write(png(chunk("IDAT", new byte[5]), chunk("eXIf", tiff(true, 6))));

        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(picture, PNG));
    }

    @Test
    public void reportNormalForATruncatedPng() throws IOException {
        byte[] whole = png(chunk("eXIf", tiff(true, 6)), chunk("IEND", new byte[0]));

        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL,
                ExifOrientation.read(write(Arrays.copyOf(whole, 8 + 8 + 10)), PNG));
        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL,
                ExifOrientation.read(write(Arrays.copyOf(whole, 5)), PNG));
    }

    @Test
    public void reportNormalForAMalformedPng() throws IOException {
        byte[] hugeChunk = png(chunk("eXIf", tiff(true, 6)));
        ByteBuffer.wrap(hugeChunk).putInt(8, -1);
        byte[] badTiff = tiff(true, 6);
        badTiff[3] = 41;

        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(write(hugeChunk), PNG));
        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL,
                ExifOrientation.read(write(png(chunk("eXIf", badTiff))), PNG));
        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(write(PICTURE_BYTES), PNG));
    }

    @Test
    public void readTheOrientationOfAWebpWithAnExifPrefix() throws IOException {
        File picture = write(
                webp(chunk("VP8 ", new byte[3], false), chunk("EXIF", concat(EXIF_PREFIX, tiff(true, 8)), false)));

        Assert.assertEquals(8, ExifOrientation.read(picture, WEBP));
        Assert.assertNull(FakeExifInterface.openedPath);
    }

    @Test
    public void readTheOrientationOfAWebpWithoutAnExifPrefix() throws IOException {
        File picture = write(webp(chunk("EXIF", tiff(false, 8), false)));

        Assert.assertEquals(8, ExifOrientation.read(picture, WEBP));
    }

    @Test
    public void reportNormalForAWebpWithoutExifOrTruncated() throws IOException {
        byte[] withoutExif = webp(chunk("VP8 ", new byte[4], false));
        byte[] whole = webp(chunk("EXIF", tiff(true, 8), false));

        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(write(withoutExif), WEBP));
        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL,
                ExifOrientation.read(write(Arrays.copyOf(whole, whole.length - 6)), WEBP));
        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(write(PICTURE_BYTES), WEBP));
    }

    @Test
    public void skipTheFrameworkForHeifBelowApi28() throws IOException {
        File copy = ExifOrientation.copyToCache(this.context, PICTURE);

        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(copy, HEIC));
        Assert.assertNull(FakeExifInterface.openedPath);
        ExifOrientation.delete(copy);
    }

    @Test
    public void readHeifThroughTheFrameworkFromApi28() throws IOException {
        File copy = ExifOrientation.copyToCache(this.context, PICTURE);
        ReflectionHelpers.setStaticField(Build.VERSION.class, "SDK_INT", 28);
        try {
            Assert.assertEquals(FakeExifInterface.ORIENTATION, ExifOrientation.read(copy, HEIC));
            Assert.assertEquals(FakeExifInterface.ORIENTATION, ExifOrientation.read(copy, "image/heif"));
        } finally {
            ReflectionHelpers.setStaticField(Build.VERSION.class, "SDK_INT", 23);
        }
        ExifOrientation.delete(copy);
    }

    @Test
    public void reportNormalWithoutReadingAFormatWithoutOrientation() throws IOException {
        File copy = ExifOrientation.copyToCache(this.context, PICTURE);

        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(copy, GIF));
        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(copy, null));

        Assert.assertNull(FakeExifInterface.openedPath);
        ExifOrientation.delete(copy);
    }

    @Test
    public void reportNormalWhenTheCopyCannotBeRead() {
        Assert.assertEquals(ExifInterface.ORIENTATION_NORMAL, ExifOrientation.read(new File("missing.jpg"), JPEG));
    }

    @Test
    public void leaveNoCopyWhenTheDocumentCannotBeRead() {
        Assert.assertThrows(IOException.class, () -> ExifOrientation.copyToCache(this.context, UNREADABLE));

        Assert.assertEquals(0, this.context.getCacheDir().list().length);
    }

    @Test
    public void leaveNoCopyWhenTheDocumentFailsToClose() {
        Assert.assertThrows(IOException.class, () -> ExifOrientation.copyToCache(this.context, UNCLOSABLE));

        Assert.assertEquals(0, this.context.getCacheDir().list().length);
    }

    private File write(byte[] content) throws IOException {
        File file = this.folder.newFile();
        Files.write(file.toPath(), content);
        return file;
    }

    private static byte[] tiff(boolean bigEndian, int orientation) {
        ByteBuffer buffer = ByteBuffer.allocate(26).order(bigEndian ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN);
        byte order = (byte) (bigEndian ? 'M' : 'I');
        buffer.put(order).put(order).putShort((short) 42).putInt(8);
        buffer.putShort((short) 1);
        buffer.putShort((short) 0x0112).putShort((short) 3).putInt(1).putShort((short) orientation).putShort((short) 0);
        buffer.putInt(0);
        return buffer.array();
    }

    private static byte[] chunk(String type, byte[] data) {
        return chunk(type, data, true);
    }

    private static byte[] chunk(String type, byte[] data, boolean png) {
        ByteBuffer size = ByteBuffer.allocate(4).order(png ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN);
        size.putInt(data.length);
        byte[] name = type.getBytes(StandardCharsets.ISO_8859_1);
        if (png) {
            return concat(size.array(), name, data, new byte[4]);
        }
        return concat(name, size.array(), data, new byte[data.length & 1]);
    }

    private static byte[] png(byte[]... chunks) {
        return concat(new byte[] { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A }, concat(chunks));
    }

    private static byte[] webp(byte[]... chunks) {
        byte[] body = concat(chunks);
        ByteBuffer size = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN);
        size.putInt(body.length + 4);
        return concat("RIFF".getBytes(StandardCharsets.ISO_8859_1), size.array(),
                "WEBP".getBytes(StandardCharsets.ISO_8859_1), body);
    }

    private static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            output.write(part, 0, part.length);
        }
        return output.toByteArray();
    }

    @Implements(ExifInterface.class)
    public static final class FakeExifInterface {

        static final int ORIENTATION = ExifInterface.ORIENTATION_ROTATE_90;

        static String openedPath;

        static byte[] openedContent;

        static void reset() {
            openedPath = null;
            openedContent = null;
        }

        @Implementation
        protected void __constructor__(String filename) throws IOException {
            openedPath = filename;
            openedContent = Files.readAllBytes(new File(filename).toPath());
        }

        @Implementation
        protected int getAttributeInt(String tag, int defaultValue) {
            return ExifInterface.TAG_ORIENTATION.equals(tag) ? ORIENTATION : defaultValue;
        }

    }

}
