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
package app.hxreborn.extension.deepseek.wallpaper;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.ExifInterface;
import android.net.Uri;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(manifest = Config.NONE, sdk = 28)
public final class WallpaperStoreTest {

    private static final int WIDE_WIDTH = 3200;

    private static final int WIDE_HEIGHT = 1800;

    private static final int SOURCE_WIDTH = 80;

    private static final int SOURCE_HEIGHT = 40;

    private static final int RED = Color.RED;

    private static final int GREEN = Color.GREEN;

    private static final int BLUE = Color.BLUE;

    private static final int YELLOW = Color.YELLOW;

    private static final int[] PALETTE = { RED, GREEN, BLUE, YELLOW };

    private static final String STAMP = "1000";

    private static final String NEWER_STAMP = "2000";

    private static final long STALL_TIMEOUT_SECONDS = 10;

    private final Context context = RuntimeEnvironment.getApplication();

    @Before
    public void prepare() {
        PatchSettings.initialize(this.context);
        PatchSettings.resetToDefaults();
    }

    @After
    public void removeSavedWallpaper() {
        WallpaperStore.remove(this.context);
        PatchSettings.resetToDefaults();
    }

    @Test
    public void keepFullSizeWhenThePictureIsNotTwiceTheTarget() {
        Assert.assertEquals(1, WallpaperStore.sampleSize(3000, 4000, 2400));
    }

    @Test
    public void halveWhileTheLongEdgeStaysAtTheTarget() {
        Assert.assertEquals(2, WallpaperStore.sampleSize(4000, 3000, 2000));
        Assert.assertEquals(4, WallpaperStore.sampleSize(8000, 6000, 2000));
        Assert.assertEquals(1, WallpaperStore.sampleSize(8000, 6000, 0));
    }

    @Test
    public void mapExifOrientationToQuarterTurns() {
        Assert.assertEquals(90, WallpaperStore.rotationDegrees(ExifInterface.ORIENTATION_ROTATE_90));
        Assert.assertEquals(180, WallpaperStore.rotationDegrees(ExifInterface.ORIENTATION_ROTATE_180));
        Assert.assertEquals(270, WallpaperStore.rotationDegrees(ExifInterface.ORIENTATION_ROTATE_270));
        Assert.assertEquals(90, WallpaperStore.rotationDegrees(ExifInterface.ORIENTATION_TRANSPOSE));
        Assert.assertEquals(180, WallpaperStore.rotationDegrees(ExifInterface.ORIENTATION_FLIP_VERTICAL));
        Assert.assertEquals(270, WallpaperStore.rotationDegrees(ExifInterface.ORIENTATION_TRANSVERSE));
        Assert.assertEquals(0, WallpaperStore.rotationDegrees(ExifInterface.ORIENTATION_FLIP_HORIZONTAL));
        Assert.assertEquals(0, WallpaperStore.rotationDegrees(ExifInterface.ORIENTATION_NORMAL));
        Assert.assertEquals(0, WallpaperStore.rotationDegrees(ExifInterface.ORIENTATION_UNDEFINED));
    }

    @Test
    public void mirrorOnlyTheFlippedExifOrientations() {
        Assert.assertTrue(WallpaperStore.isMirrored(ExifInterface.ORIENTATION_FLIP_HORIZONTAL));
        Assert.assertTrue(WallpaperStore.isMirrored(ExifInterface.ORIENTATION_FLIP_VERTICAL));
        Assert.assertTrue(WallpaperStore.isMirrored(ExifInterface.ORIENTATION_TRANSPOSE));
        Assert.assertTrue(WallpaperStore.isMirrored(ExifInterface.ORIENTATION_TRANSVERSE));
        Assert.assertFalse(WallpaperStore.isMirrored(ExifInterface.ORIENTATION_NORMAL));
        Assert.assertFalse(WallpaperStore.isMirrored(ExifInterface.ORIENTATION_ROTATE_90));
        Assert.assertFalse(WallpaperStore.isMirrored(ExifInterface.ORIENTATION_ROTATE_180));
        Assert.assertFalse(WallpaperStore.isMirrored(ExifInterface.ORIENTATION_ROTATE_270));
        Assert.assertFalse(WallpaperStore.isMirrored(ExifInterface.ORIENTATION_UNDEFINED));
    }

    @Test
    public void scaleOnlyPicturesAboveTheEdgeLimit() {
        Assert.assertEquals(1f, WallpaperStore.scaleToMaxEdge(2560, 1000), 0f);
        Assert.assertEquals(0.5f, WallpaperStore.scaleToMaxEdge(1000, 5120), 0f);
    }

    @Test
    public void saveAnImportedPictureWithinTheEdgeLimit() throws IOException {
        File source = jpeg("wide.jpg", WIDE_WIDTH, WIDE_HEIGHT);

        Assert.assertTrue(importPicture(source));

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(WallpaperStore.file(this.context).getPath(), bounds);
        Assert.assertEquals(WallpaperStore.MAX_EDGE_PX, bounds.outWidth);
        Assert.assertTrue(WallpaperStore.exists(this.context));
    }

    @Test
    public void importNormalOrientationUnchanged() throws IOException {
        assertImportedQuadrants(ExifInterface.ORIENTATION_NORMAL, SOURCE_WIDTH, SOURCE_HEIGHT, RED, GREEN, BLUE,
                YELLOW);
    }

    @Test
    public void importRotatedOrientationWithoutMirroring() throws IOException {
        assertImportedQuadrants(ExifInterface.ORIENTATION_ROTATE_90, SOURCE_HEIGHT, SOURCE_WIDTH, BLUE, RED, YELLOW,
                GREEN);
    }

    @Test
    public void importHorizontalFlipMirrored() throws IOException {
        assertImportedQuadrants(ExifInterface.ORIENTATION_FLIP_HORIZONTAL, SOURCE_WIDTH, SOURCE_HEIGHT, GREEN, RED,
                YELLOW, BLUE);
    }

    @Test
    public void importVerticalFlipMirrored() throws IOException {
        assertImportedQuadrants(ExifInterface.ORIENTATION_FLIP_VERTICAL, SOURCE_WIDTH, SOURCE_HEIGHT, BLUE, YELLOW,
                RED, GREEN);
    }

    @Test
    public void importTransposeMirroredAndRotated() throws IOException {
        assertImportedQuadrants(ExifInterface.ORIENTATION_TRANSPOSE, SOURCE_HEIGHT, SOURCE_WIDTH, RED, BLUE, GREEN,
                YELLOW);
    }

    @Test
    public void importTransverseMirroredAndRotated() throws IOException {
        assertImportedQuadrants(ExifInterface.ORIENTATION_TRANSVERSE, SOURCE_HEIGHT, SOURCE_WIDTH, YELLOW, GREEN, BLUE,
                RED);
    }

    @Test
    public void importOlderSelectionNeverReplacesNewerOne() throws IOException {
        File older = jpeg("older.jpg", 400, 300);
        File newer = jpeg("newer.jpg", 200, 100);
        int olderTicket = WallpaperStore.importTicket();
        int newerTicket = WallpaperStore.importTicket();

        Assert.assertTrue(importPicture(Uri.fromFile(newer), newerTicket));
        Assert.assertFalse(importPicture(Uri.fromFile(older), olderTicket));

        Assert.assertFalse(WallpaperStore.isCurrent(olderTicket));
        Assert.assertTrue(WallpaperStore.isCurrent(newerTicket));
        Assert.assertEquals(200, WallpaperStore.load(this.context, 1000).getWidth());
    }

    @Test
    public void rejectAFileThatIsNotAPicture() throws IOException {
        File source = new File(this.context.getCacheDir(), "notes.jpg");
        try (FileOutputStream output = new FileOutputStream(source)) {
            output.write("not a picture".getBytes("UTF-8"));
        }

        Assert.assertFalse(importPicture(source));
        Assert.assertFalse(WallpaperStore.exists(this.context));
    }

    @Test
    public void keepThePreviousPictureWhenANewImportFails() throws IOException {
        Assert.assertTrue(importPicture(jpeg("first.jpg", 400, 300)));
        long savedLength = WallpaperStore.file(this.context).length();

        Assert.assertFalse(importPicture(new File(this.context.getCacheDir(), "missing.jpg")));

        Assert.assertEquals(savedLength, WallpaperStore.file(this.context).length());
    }

    @Test
    public void removeTheTemporaryPictureWhenWritingThrows() throws IOException {
        Assert.assertTrue(importPicture(jpeg("first.jpg", 400, 300)));
        long savedLength = WallpaperStore.file(this.context).length();
        int ticket = WallpaperStore.importTicket();
        File temporary = WallpaperStore.staging(this.context, ticket);
        Assert.assertTrue(temporary.mkdir());

        Assert.assertFalse(importPicture(Uri.fromFile(jpeg("second.jpg", 200, 100)), ticket));

        Assert.assertFalse(temporary.exists());
        Assert.assertEquals(savedLength, WallpaperStore.file(this.context).length());
    }

    @Test
    public void loadNothingWhenNoPictureIsSaved() {
        Assert.assertNull(WallpaperStore.load(this.context, 1000));
    }

    @Test
    public void loadNothingWhenTheSavedFileIsUnreadable() throws IOException {
        try (FileOutputStream output = new FileOutputStream(WallpaperStore.file(this.context))) {
            output.write(new byte[] { 1, 2, 3 });
        }

        Assert.assertNull(WallpaperStore.load(this.context, 1000));
    }

    @Test
    public void loadTheSavedPictureDownsampledToTheTarget() throws IOException {
        Assert.assertTrue(importPicture(jpeg("big.jpg", 2400, 1600)));

        Bitmap loaded = WallpaperStore.load(this.context, 1000);

        Assert.assertNotNull(loaded);
        Assert.assertEquals(1200, loaded.getWidth());
    }

    @Test
    public void refuseAnImportStartedBeforeARemoval() throws IOException {
        File source = jpeg("late.jpg", 400, 300);
        int ticket = WallpaperStore.importTicket();

        WallpaperStore.remove(this.context);

        Assert.assertFalse(WallpaperStore.isCurrent(ticket));
        Assert.assertFalse(importPicture(Uri.fromFile(source), ticket));
        Assert.assertFalse(WallpaperStore.exists(this.context));
        Assert.assertFalse(WallpaperStore.staging(this.context, ticket).exists());
    }

    @Test
    public void keepTheTicketCurrentWithoutARemoval() {
        Assert.assertTrue(WallpaperStore.isCurrent(WallpaperStore.importTicket()));
    }

    @Test
    public void keepARemovedPictureRemovedWhenAnOlderImportFinishesLater() throws IOException {
        File source = jpeg("slow.jpg", 400, 300);
        int ticket = WallpaperStore.importTicket();
        Assert.assertTrue(importPicture(jpeg("current.jpg", 400, 300)));
        WallpaperStore.remove(this.context);

        Assert.assertFalse(importPicture(Uri.fromFile(source), ticket));

        Assert.assertFalse(WallpaperStore.exists(this.context));
    }

    @Test
    public void publishThePictureTogetherWithItsStamp() throws IOException {
        Assert.assertTrue(importPicture(jpeg("first.jpg", 400, 300)));

        Assert.assertEquals(STAMP, PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE));
        Assert.assertTrue(WallpaperStore.exists(this.context));
    }

    @Test
    public void keepTheSavedPictureAndStampWhenANewerSelectionStartsBeforePublication() throws IOException {
        Assert.assertTrue(importPicture(jpeg("first.jpg", 400, 300)));
        long savedLength = WallpaperStore.file(this.context).length();
        int ticket = WallpaperStore.importTicket();
        File staged = WallpaperStore.stage(this.context, Uri.fromFile(jpeg("second.jpg", 200, 100)), ticket);
        Assert.assertNotNull(staged);
        WallpaperStore.importTicket();

        Assert.assertFalse(WallpaperStore.publish(this.context, staged, ticket, NEWER_STAMP));

        Assert.assertFalse(staged.exists());
        Assert.assertEquals(savedLength, WallpaperStore.file(this.context).length());
        Assert.assertEquals(STAMP, PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE));
    }

    @Test
    public void discardAStagedPictureWhenARemovalFollowsStaging() throws IOException {
        int ticket = WallpaperStore.importTicket();
        File staged = WallpaperStore.stage(this.context, Uri.fromFile(jpeg("late.jpg", 400, 300)), ticket);
        Assert.assertNotNull(staged);

        WallpaperStore.remove(this.context);

        Assert.assertFalse(WallpaperStore.publish(this.context, staged, ticket, STAMP));
        Assert.assertFalse(staged.exists());
        Assert.assertFalse(WallpaperStore.exists(this.context));
        Assert.assertEquals("", PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE));
    }

    @Test
    public void keepStagedPicturesOfDifferentTicketsApart() throws IOException {
        int first = WallpaperStore.importTicket();
        File staged = WallpaperStore.stage(this.context, Uri.fromFile(jpeg("first.jpg", 400, 300)), first);
        int second = WallpaperStore.importTicket();
        File newer = WallpaperStore.stage(this.context, Uri.fromFile(jpeg("second.jpg", 200, 100)), second);

        Assert.assertFalse(WallpaperStore.publish(this.context, staged, first, STAMP));
        Assert.assertTrue(WallpaperStore.publish(this.context, newer, second, NEWER_STAMP));

        Assert.assertEquals(200, WallpaperStore.load(this.context, 1000).getWidth());
        Assert.assertEquals(NEWER_STAMP, PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE));
    }

    @Test
    public void keepThePictureAndStampWhenClearingTheStampFails() throws Exception {
        Assert.assertTrue(importPicture(jpeg("first.jpg", 400, 300)));
        long savedLength = WallpaperStore.file(this.context).length();
        FailingPreferences.install(this.context);

        boolean removed = WallpaperStore.remove(this.context);

        PatchSettings.initialize(this.context);
        Assert.assertFalse(removed);
        Assert.assertEquals(STAMP, PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE));
        Assert.assertEquals(savedLength, WallpaperStore.file(this.context).length());
    }

    @Test
    public void reportFailureAndKeepTheStampWhenTheSavedFileCannotBeDeleted() throws IOException {
        File saved = WallpaperStore.file(this.context);
        Assert.assertTrue(saved.mkdir());
        Assert.assertTrue(new File(saved, "child").createNewFile());
        Assert.assertTrue(PatchSettings.setText(PatchSettings.CHAT_WALLPAPER_PICTURE, STAMP));

        Assert.assertFalse(WallpaperStore.remove(this.context));

        Assert.assertEquals(STAMP, PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE));
        Assert.assertTrue(new File(saved, "child").delete());
        Assert.assertTrue(saved.delete());
    }

    @Test
    public void reportRemovalOfAnAbsentPictureAsDone() {
        Assert.assertTrue(WallpaperStore.remove(this.context));
    }

    @Test
    public void restoreThePreviousStampWhenPublishingItFails() throws Exception {
        Assert.assertTrue(importPicture(jpeg("first.jpg", 400, 300)));
        long savedLength = WallpaperStore.file(this.context).length();
        int ticket = WallpaperStore.importTicket();
        File staged = WallpaperStore.stage(this.context, Uri.fromFile(jpeg("second.jpg", 200, 100)), ticket);
        Assert.assertNotNull(staged);
        FailingPreferences.install(this.context);

        boolean published = WallpaperStore.publish(this.context, staged, ticket, NEWER_STAMP);

        PatchSettings.initialize(this.context);
        Assert.assertFalse(published);
        Assert.assertFalse(staged.exists());
        Assert.assertEquals(STAMP, PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE));
        Assert.assertEquals(savedLength, WallpaperStore.file(this.context).length());
    }

    @Test
    public void stageANewerImportWhileAnOlderProviderReadIsStalled() throws Exception {
        Uri stalled = Uri.parse("content://hx.wallpaper.test/stalled");
        CountDownLatch reading = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        Shadows.shadowOf(this.context.getContentResolver()).registerInputStreamSupplier(stalled, () -> {
            reading.countDown();
            await(release);
            return new ByteArrayInputStream(new byte[0]);
        });
        int olderTicket = WallpaperStore.importTicket();
        Thread older = new Thread(() -> WallpaperStore.stage(this.context, stalled, olderTicket));
        older.start();
        Assert.assertTrue(reading.await(STALL_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        int newerTicket = WallpaperStore.importTicket();
        File[] staged = new File[1];
        Uri source = Uri.fromFile(jpeg("newer.jpg", 200, 100));
        Thread newer = new Thread(() -> staged[0] = WallpaperStore.stage(this.context, source, newerTicket));

        newer.start();
        newer.join(TimeUnit.SECONDS.toMillis(STALL_TIMEOUT_SECONDS));
        boolean finished = !newer.isAlive();
        release.countDown();
        older.join(TimeUnit.SECONDS.toMillis(STALL_TIMEOUT_SECONDS));

        Assert.assertTrue(finished);
        Assert.assertNotNull(staged[0]);
        Assert.assertTrue(WallpaperStore.publish(this.context, staged[0], newerTicket, STAMP));
    }

    @Test
    public void restoreThePreviousFitWhenSavingItFails() throws Exception {
        Assert.assertTrue(PatchSettings.setInteger(PatchSettings.CHAT_WALLPAPER_FIT, 1));
        FailingPreferences.install(this.context);

        boolean saved = WallpaperRows.saveFit(2);

        PatchSettings.initialize(this.context);
        Assert.assertFalse(saved);
        Assert.assertEquals(1, PatchSettings.integer(PatchSettings.CHAT_WALLPAPER_FIT, 0));
    }

    @Test
    public void saveTheChosenFit() {
        Assert.assertTrue(WallpaperRows.saveFit(2));

        Assert.assertEquals(2, PatchSettings.integer(PatchSettings.CHAT_WALLPAPER_FIT, 0));
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(STALL_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean importPicture(File source) {
        return importPicture(Uri.fromFile(source), WallpaperStore.importTicket());
    }

    private boolean importPicture(Uri source, int ticket) {
        File staged = WallpaperStore.stage(this.context, source, ticket);
        return WallpaperStore.publish(this.context, staged, ticket, STAMP);
    }

    private void assertImportedQuadrants(int orientation, int width, int height, int topLeft, int topRight,
            int bottomLeft, int bottomRight) throws IOException {
        File source = quadrantJpeg(orientation);

        Assert.assertTrue(importPicture(source));

        Bitmap saved = BitmapFactory.decodeFile(WallpaperStore.file(this.context).getPath());
        Assert.assertEquals(width, saved.getWidth());
        Assert.assertEquals(height, saved.getHeight());
        Assert.assertEquals(topLeft, nearestPaletteColor(saved.getPixel(width / 4, height / 4)));
        Assert.assertEquals(topRight, nearestPaletteColor(saved.getPixel(width * 3 / 4, height / 4)));
        Assert.assertEquals(bottomLeft, nearestPaletteColor(saved.getPixel(width / 4, height * 3 / 4)));
        Assert.assertEquals(bottomRight, nearestPaletteColor(saved.getPixel(width * 3 / 4, height * 3 / 4)));
    }

    private File quadrantJpeg(int orientation) throws IOException {
        File file = new File(this.context.getCacheDir(), "quadrants-" + orientation + ".jpg");
        Bitmap bitmap = Bitmap.createBitmap(SOURCE_WIDTH, SOURCE_HEIGHT, Bitmap.Config.ARGB_8888);
        for (int y = 0; y < SOURCE_HEIGHT; y++) {
            for (int x = 0; x < SOURCE_WIDTH; x++) {
                boolean right = x >= SOURCE_WIDTH / 2;
                boolean bottom = y >= SOURCE_HEIGHT / 2;
                bitmap.setPixel(x, y, bottom ? (right ? YELLOW : BLUE) : (right ? GREEN : RED));
            }
        }
        try (FileOutputStream output = new FileOutputStream(file)) {
            Assert.assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 100, output));
        }
        ExifInterface exif = new ExifInterface(file.getPath());
        exif.setAttribute(ExifInterface.TAG_ORIENTATION, String.valueOf(orientation));
        exif.saveAttributes();
        return file;
    }

    private static int nearestPaletteColor(int pixel) {
        int nearest = PALETTE[0];
        long nearestDistance = Long.MAX_VALUE;
        for (int candidate : PALETTE) {
            long distance = square(Color.red(pixel) - Color.red(candidate))
                    + square(Color.green(pixel) - Color.green(candidate))
                    + square(Color.blue(pixel) - Color.blue(candidate));
            if (distance < nearestDistance) {
                nearest = candidate;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private static long square(int value) {
        return (long) value * value;
    }

    private File jpeg(String name, int width, int height) throws IOException {
        File file = new File(this.context.getCacheDir(), name);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        try (FileOutputStream output = new FileOutputStream(file)) {
            Assert.assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output));
        }
        return file;
    }

    static final class FailingPreferences {

        private FailingPreferences() {
        }

        static void install(Context context) throws ReflectiveOperationException {
            SharedPreferences real = context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
            ClassLoader loader = FailingPreferences.class.getClassLoader();
            SharedPreferences failing = (SharedPreferences) Proxy.newProxyInstance(loader,
                    new Class<?>[] { SharedPreferences.class }, (proxy, method, args) -> {
                        if (!method.getName().equals("edit")) {
                            return invoke(real, method, args);
                        }
                        SharedPreferences.Editor editor = real.edit();
                        return Proxy.newProxyInstance(loader, new Class<?>[] { SharedPreferences.Editor.class },
                                editorHandler(editor));
                    });
            Field preferences = PatchSettings.class.getDeclaredField("preferences");
            preferences.setAccessible(true);
            preferences.set(null, failing);
        }

        private static InvocationHandler editorHandler(SharedPreferences.Editor editor) {
            return (proxy, method, args) -> {
                Object result = invoke(editor, method, args);
                if (method.getName().equals("commit")) {
                    return false;
                }
                return (result == editor) ? proxy : result;
            };
        }

        private static Object invoke(Object target, java.lang.reflect.Method method, Object[] args) throws Throwable {
            try {
                return method.invoke(target, args);
            } catch (InvocationTargetException ex) {
                throw ex.getCause();
            }
        }

    }

}
