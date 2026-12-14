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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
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

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class AvatarImageTest {

    private static final String SAVED_NAME = "assistant_avatar_1a2b3c.png";

    private static final String OTHER_NAME = "assistant_avatar_ffff.png";

    private static final String FOREIGN_NAME = "notes.png";

    private static final int PICTURE_PX = 64;

    private Context context;

    private File directory;

    @Before
    public void initializePreferences() {
        this.context = RuntimeEnvironment.getApplication();
        PatchSettings.initialize(this.context);
        PatchSettings.resetToDefaults();
        this.directory = new File(this.context.getFilesDir(), "hx_deepseek");
        Assert.assertTrue(this.directory.isDirectory() || this.directory.mkdirs());
    }

    @After
    public void resetPreferences() {
        AvatarImage.deleteFiles(this.context);
        PatchSettings.resetToDefaults();
    }

    @Test
    public void keepFullSizeWhenTheImageIsSmallerThanTwiceTheTarget() {
        Assert.assertEquals(1, AvatarImage.sampleSize(400, 500, 256));
    }

    @Test
    public void halveUntilTheShortEdgeStaysAtTheTarget() {
        Assert.assertEquals(4, AvatarImage.sampleSize(4000, 1100, 256));
    }

    @Test
    public void followTheShortEdgeOfALandscapeImage() {
        Assert.assertEquals(2, AvatarImage.sampleSize(9000, 512, 256));
    }

    @Test
    public void halveAPanoramaUntilItsLongEdgeIsBounded() {
        Assert.assertEquals(16, AvatarImage.sampleSize(100000, 300, 256));
    }

    @Test
    public void keepFullSizeWhenTheImageIsBelowTheTarget() {
        Assert.assertEquals(1, AvatarImage.sampleSize(100, 80, 256));
    }

    @Test
    public void centerTheSquareInTheLongEdge() {
        Assert.assertEquals(150, AvatarImage.centerOffset(800, 500));
    }

    @Test
    public void startAtZeroWhenTheEdgeIsTheSide() {
        Assert.assertEquals(0, AvatarImage.centerOffset(500, 500));
    }

    @Test
    public void nameTheFileAfterTheChecksum() {
        Assert.assertEquals(SAVED_NAME, AvatarImage.fileName(0x1a2b3cL));
    }

    @Test
    public void acceptOnlyOwnFileNames() {
        Assert.assertTrue(AvatarImage.isAvatarFile(SAVED_NAME));
        Assert.assertFalse(AvatarImage.isAvatarFile(FOREIGN_NAME));
        Assert.assertFalse(AvatarImage.isAvatarFile("assistant_avatar_../x.png"));
        Assert.assertFalse(AvatarImage.isAvatarFile(""));
        Assert.assertFalse(AvatarImage.isAvatarFile(null));
    }

    @Test
    public void mapExifOrientationToDegrees() {
        Assert.assertEquals(0, AvatarImage.rotationDegrees(ExifInterface.ORIENTATION_NORMAL));
        Assert.assertEquals(90, AvatarImage.rotationDegrees(ExifInterface.ORIENTATION_ROTATE_90));
        Assert.assertEquals(180, AvatarImage.rotationDegrees(ExifInterface.ORIENTATION_ROTATE_180));
        Assert.assertEquals(270, AvatarImage.rotationDegrees(ExifInterface.ORIENTATION_ROTATE_270));
        Assert.assertEquals(0, AvatarImage.rotationDegrees(ExifInterface.ORIENTATION_UNDEFINED));
        Assert.assertEquals(0, AvatarImage.rotationDegrees(ExifInterface.ORIENTATION_FLIP_HORIZONTAL));
        Assert.assertEquals(180, AvatarImage.rotationDegrees(ExifInterface.ORIENTATION_FLIP_VERTICAL));
        Assert.assertEquals(90, AvatarImage.rotationDegrees(ExifInterface.ORIENTATION_TRANSPOSE));
        Assert.assertEquals(270, AvatarImage.rotationDegrees(ExifInterface.ORIENTATION_TRANSVERSE));
    }

    @Test
    public void flagOnlyTheMirroredOrientations() {
        Assert.assertTrue(AvatarImage.isMirrored(ExifInterface.ORIENTATION_FLIP_HORIZONTAL));
        Assert.assertTrue(AvatarImage.isMirrored(ExifInterface.ORIENTATION_FLIP_VERTICAL));
        Assert.assertTrue(AvatarImage.isMirrored(ExifInterface.ORIENTATION_TRANSPOSE));
        Assert.assertTrue(AvatarImage.isMirrored(ExifInterface.ORIENTATION_TRANSVERSE));
        Assert.assertFalse(AvatarImage.isMirrored(ExifInterface.ORIENTATION_NORMAL));
        Assert.assertFalse(AvatarImage.isMirrored(ExifInterface.ORIENTATION_ROTATE_90));
        Assert.assertFalse(AvatarImage.isMirrored(ExifInterface.ORIENTATION_ROTATE_180));
        Assert.assertFalse(AvatarImage.isMirrored(ExifInterface.ORIENTATION_ROTATE_270));
    }

    @Test
    @Config(sdk = 23)
    public void importAPictureBelowTheExifApiLevel() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));

        Assert.assertTrue(AvatarImage.hasSavedPicture());
    }

    @Test
    @Config(sdk = 24)
    public void importAPictureAtTheExifApiLevel() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));

        Assert.assertTrue(AvatarImage.hasSavedPicture());
    }

    @Test
    public void importAPictureAboveTheExifApiLevel() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));

        Assert.assertTrue(AvatarImage.hasSavedPicture());
    }

    @Test
    public void replaceTheSavedPictureWithTheNewOne() throws IOException {
        Assert.assertTrue(new File(this.directory, OTHER_NAME).createNewFile());
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, OTHER_NAME);

        Assert.assertTrue(importPicture(registerPicture()));

        Assert.assertFalse(new File(this.directory, OTHER_NAME).exists());
        Assert.assertTrue(AvatarImage.hasSavedPicture());
    }

    @Test
    public void saveThePictureAndTheCustomModeTogether() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));

        Assert.assertEquals(AvatarMode.CUSTOM, AssistantAvatar.mode());
        Assert.assertTrue(AvatarImage.isAvatarFile(PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE)));
    }

    @Test
    public void rejectAMissingDocument() {
        Assert.assertFalse(importPicture(null));

        Assert.assertFalse(AvatarImage.hasSavedPicture());
    }

    @Test
    public void keepTheSavedPictureWhenSavingTheChoiceFails() throws IOException, ReflectiveOperationException {
        File previous = new File(this.directory, OTHER_NAME);
        Assert.assertTrue(previous.createNewFile());
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, OTHER_NAME);
        Uri source = registerPicture();
        Field preferences = PatchSettings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        Object saved = preferences.get(null);
        preferences.set(null, null);
        try {
            Assert.assertFalse(importPicture(source));
        } finally {
            preferences.set(null, saved);
        }

        Assert.assertTrue(previous.exists());
        Assert.assertEquals(OTHER_NAME, PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE));
        Assert.assertEquals(1, avatarFiles().length);
    }

    @Test
    public void keepTheSamePictureWhenImportingItAgain() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));
        File saved = AvatarImage.savedFile();
        byte[] before = Files.readAllBytes(saved.toPath());

        Assert.assertTrue(importPicture(registerPicture()));

        Assert.assertEquals(saved, AvatarImage.savedFile());
        Assert.assertArrayEquals(before, Files.readAllBytes(saved.toPath()));
        Assert.assertEquals(1, this.directory.listFiles().length);
    }

    @Test
    public void leaveTheSavedPictureUntouchedWhenStagingFails() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));
        File saved = AvatarImage.savedFile();
        byte[] before = Files.readAllBytes(saved.toPath());
        Assert.assertTrue(new File(this.directory, saved.getName() + ".tmp").mkdir());

        Assert.assertFalse(importPicture(registerPicture()));

        Assert.assertArrayEquals(before, Files.readAllBytes(saved.toPath()));
    }

    @Test
    public void rejectAnImportSupersededByANewerSelection() throws IOException {
        int older = AvatarImage.importTicket();
        int newer = AvatarImage.importTicket();

        Assert.assertFalse(AvatarImage.importPicture(this.context, registerPicture(), older));
        Assert.assertTrue(AvatarImage.importPicture(this.context, registerPicture(), newer));
    }

    @Test
    public void rejectAnImportPendingWhenThePictureIsRemoved() throws IOException {
        int ticket = AvatarImage.importTicket();

        Assert.assertEquals(AvatarImage.Removal.COMPLETE, AvatarImage.removePicture(this.context));

        Assert.assertFalse(AvatarImage.importPicture(this.context, registerPicture(), ticket));
        Assert.assertEquals(0, avatarFiles().length);
        Assert.assertEquals("", PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE));
    }

    @Test
    public void rejectAnImportPendingWhenTheSettingsAreReset() throws IOException {
        int ticket = AvatarImage.importTicket();

        AvatarImage.reset(this.context);

        Assert.assertFalse(AvatarImage.importPicture(this.context, registerPicture(), ticket));
        Assert.assertEquals(0, avatarFiles().length);
        Assert.assertEquals("", PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE));
        Assert.assertEquals("", PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_MODE));
    }

    @Test
    public void clearTheChoiceAnImportCommittedBeforeTheResetCleanup() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));

        AvatarImage.reset(this.context);

        Assert.assertEquals(0, avatarFiles().length);
        Assert.assertEquals("", PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE));
        Assert.assertEquals("", PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_MODE));
    }

    @Test
    public void switchTheCustomModeToTheWhaleWhenThePictureIsRemoved() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));

        Assert.assertEquals(AvatarImage.Removal.COMPLETE, AvatarImage.removePicture(this.context));

        Assert.assertEquals(AvatarMode.WHALE, AssistantAvatar.mode());
        Assert.assertEquals("", PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE));
        Assert.assertEquals(0, avatarFiles().length);
    }

    @Test
    public void keepTheOtherModeWhenThePictureIsRemoved() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_MODE, AvatarMode.OFF.key());

        Assert.assertEquals(AvatarImage.Removal.COMPLETE, AvatarImage.removePicture(this.context));

        Assert.assertEquals(AvatarMode.OFF, AssistantAvatar.mode());
    }

    @Test
    public void keepThePictureAndTheModeWhenRemovingFails() throws IOException, ReflectiveOperationException {
        Assert.assertTrue(importPicture(registerPicture()));
        File saved = AvatarImage.savedFile();
        Field preferences = PatchSettings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        Object original = preferences.get(null);
        preferences.set(null, null);
        try {
            Assert.assertEquals(AvatarImage.Removal.SETTINGS_FAILED, AvatarImage.removePicture(this.context));
        } finally {
            preferences.set(null, original);
        }

        Assert.assertTrue(saved.exists());
        Assert.assertEquals(AvatarMode.CUSTOM, AssistantAvatar.mode());
        Assert.assertEquals(saved.getName(), PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE));
    }

    @Test
    public void removeWhileAnImportIsReadingTheProvider() throws Exception {
        CountDownLatch reading = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        Uri source = registerBlockedPicture(reading, release);
        int ticket = AvatarImage.importTicket();
        boolean[] imported = { true };
        AvatarImage.Removal[] removed = new AvatarImage.Removal[1];
        Thread importer = new Thread(
                () -> imported[0] = AvatarImage.importPicture(this.context, source, ticket));
        Thread remover = new Thread(() -> removed[0] = AvatarImage.removePicture(this.context));
        boolean removerFinishedWhileBlocked;
        try {
            importer.start();
            Assert.assertTrue(reading.await(5, TimeUnit.SECONDS));
            remover.start();
            remover.join(5000);
            removerFinishedWhileBlocked = !remover.isAlive();
        } finally {
            release.countDown();
            importer.join(5000);
            remover.join(5000);
        }

        Assert.assertTrue(removerFinishedWhileBlocked);
        Assert.assertFalse(importer.isAlive());
        Assert.assertFalse(remover.isAlive());
        Assert.assertEquals(AvatarImage.Removal.COMPLETE, removed[0]);
        Assert.assertFalse(imported[0]);
        Assert.assertEquals(0, avatarFiles().length);
    }

    @Test
    public void rejectAnImportPendingWhenAnotherModeIsSaved() throws IOException {
        int ticket = AvatarImage.importTicket();

        Assert.assertTrue(AssistantAvatar.saveMode(AvatarMode.OFF));

        Assert.assertFalse(AvatarImage.importPicture(this.context, registerPicture(), ticket));
        Assert.assertEquals(AvatarMode.OFF, AssistantAvatar.mode());
        Assert.assertEquals(0, avatarFiles().length);
    }

    @Test
    public void keepTheAcceptedImportWhenALaterModeSaveIsRejected() throws IOException, ReflectiveOperationException {
        int ticket = AvatarImage.importTicket();
        Field preferences = PatchSettings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        Object saved = preferences.get(null);
        preferences.set(null, null);
        try {
            Assert.assertFalse(AssistantAvatar.saveMode(AvatarMode.OFF));
        } finally {
            preferences.set(null, saved);
        }

        Assert.assertTrue(AvatarImage.importPicture(this.context, registerPicture(), ticket));
        Assert.assertEquals(AvatarMode.CUSTOM, AssistantAvatar.mode());
    }

    @Test
    public void keepTheSavedAvatarWhenTheCommitFailsAfterUpdatingTheStore() throws Exception {
        File previous = new File(this.directory, OTHER_NAME);
        Assert.assertTrue(previous.createNewFile());
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, OTHER_NAME);
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_MODE, AvatarMode.WHALE.key());
        Uri source = registerPicture();

        boolean imported = withFailingCommits(() -> importPicture(source));

        Assert.assertFalse(imported);
        Assert.assertTrue(previous.exists());
        Assert.assertEquals(OTHER_NAME, PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE));
        Assert.assertEquals(AvatarMode.WHALE, AssistantAvatar.mode());
        Assert.assertEquals(1, avatarFiles().length);
    }

    @Test
    public void keepThePictureAndTheModeWhenRemovingFailsAfterUpdatingTheStore() throws Exception {
        Assert.assertTrue(importPicture(registerPicture()));
        File saved = AvatarImage.savedFile();

        AvatarImage.Removal removed = withFailingCommits(() -> AvatarImage.removePicture(this.context));

        Assert.assertEquals(AvatarImage.Removal.SETTINGS_FAILED, removed);
        Assert.assertTrue(saved.exists());
        Assert.assertEquals(AvatarMode.CUSTOM, AssistantAvatar.mode());
        Assert.assertEquals(saved.getName(), PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE));
    }

    @Test
    public void keepThePictureWhenTheResetCannotClearTheSettings() throws Exception {
        Assert.assertTrue(importPicture(registerPicture()));
        File saved = AvatarImage.savedFile();

        AvatarImage.Removal cleared = withFailingCommits(() -> AvatarImage.reset(this.context));

        Assert.assertEquals(AvatarImage.Removal.SETTINGS_FAILED, cleared);
        Assert.assertTrue(saved.exists());
    }

    @Test
    public void deleteThePictureOnceTheResetClearsTheSettings() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));

        Assert.assertEquals(AvatarImage.Removal.COMPLETE, AvatarImage.reset(this.context));

        Assert.assertEquals(0, avatarFiles().length);
    }

    @Test
    public void restoreThePreviousModeWhenSavingTheChoiceFailsAfterUpdatingTheStore() throws Exception {
        Assert.assertTrue(AssistantAvatar.saveMode(AvatarMode.WHALE));

        boolean saved = withFailingCommits(() -> AssistantAvatar.saveMode(AvatarMode.OFF));

        Assert.assertFalse(saved);
        Assert.assertEquals(AvatarMode.WHALE, AssistantAvatar.mode());
    }

    @Test
    public void reportAFailedRemovalWhenTheSavedPictureCannotBeDeleted() throws IOException {
        Assert.assertTrue(importPicture(registerPicture()));
        File stuck = undeletableAvatarFile();

        try {
            Assert.assertEquals(AvatarImage.Removal.FILES_REMAIN, AvatarImage.removePicture(this.context));
        } finally {
            clearUndeletable(stuck);
        }

        Assert.assertEquals("", PatchSettings.text(PatchSettings.ASSISTANT_AVATAR_FILE));
        Assert.assertEquals(0, avatarFiles().length);
    }

    @Test
    public void reportAFailedResetWhenTheSavedPictureCannotBeDeleted() throws IOException {
        File stuck = undeletableAvatarFile();

        try {
            Assert.assertEquals(AvatarImage.Removal.FILES_REMAIN, AvatarImage.reset(this.context));
        } finally {
            clearUndeletable(stuck);
        }
    }

    @Test
    public void reportSuccessWhenThereIsNoPictureToDelete() {
        Assert.assertEquals(AvatarImage.Removal.COMPLETE, AvatarImage.removePicture(this.context));
        Assert.assertEquals(AvatarImage.Removal.COMPLETE, AvatarImage.reset(this.context));
        Assert.assertTrue(AvatarImage.deleteFiles(this.context));
    }

    private File undeletableAvatarFile() throws IOException {
        File stuck = new File(this.directory, OTHER_NAME);
        Assert.assertTrue(stuck.mkdir());
        Assert.assertTrue(new File(stuck, FOREIGN_NAME).createNewFile());
        return stuck;
    }

    private static void clearUndeletable(File stuck) {
        for (File child : stuck.listFiles()) {
            Assert.assertTrue(child.delete());
        }
        Assert.assertTrue(stuck.delete());
    }

    @Test
    public void removeOrphanedStagingFilesWhenCleaningUp() throws IOException {
        File orphan = new File(this.directory, OTHER_NAME + ".tmp");
        File foreign = new File(this.directory, FOREIGN_NAME + ".tmp");
        Assert.assertTrue(orphan.createNewFile());
        Assert.assertTrue(foreign.createNewFile());

        AvatarImage.deleteFiles(this.context);

        Assert.assertFalse(orphan.exists());
        Assert.assertTrue(foreign.exists());
    }

    @Test
    public void removeOrphanedStagingFilesWhenImportingAPicture() throws IOException {
        File orphan = new File(this.directory, OTHER_NAME + ".tmp");
        Assert.assertTrue(orphan.createNewFile());

        Assert.assertTrue(importPicture(registerPicture()));

        Assert.assertFalse(orphan.exists());
    }

    @Test
    public void neverTreatAStagingFileAsTheSavedPicture() {
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, SAVED_NAME + ".tmp");

        Assert.assertNull(AvatarImage.savedFile());
    }

    private <T> T withFailingCommits(Callable<T> action) throws Exception {
        Field preferences = PatchSettings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        Object original = preferences.get(null);
        preferences.set(null, failingCommits((SharedPreferences) original));
        try {
            return action.call();
        } finally {
            preferences.set(null, original);
        }
    }

    private static SharedPreferences failingCommits(SharedPreferences delegate) {
        return (SharedPreferences) Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),
                new Class<?>[] { SharedPreferences.class }, (proxy, method, arguments) -> {
                    Object result = invoke(delegate, method, arguments);
                    if (!"edit".equals(method.getName())) {
                        return result;
                    }
                    SharedPreferences.Editor editor = (SharedPreferences.Editor) result;
                    return Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),
                            new Class<?>[] { SharedPreferences.Editor.class }, (editorProxy, call, values) -> {
                                Object returned = invoke(editor, call, values);
                                if ("commit".equals(call.getName())) {
                                    return false;
                                }
                                return (returned == editor) ? editorProxy : returned;
                            });
                });
    }

    private static Object invoke(Object target, Method method, Object[] arguments)
            throws Throwable {
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException ex) {
            throw ex.getCause();
        }
    }

    private Uri registerBlockedPicture(CountDownLatch reading, CountDownLatch release) {
        byte[] encoded = pictureBytes();
        Uri source = Uri.parse("content://hx.test/blocked");
        Shadows.shadowOf(this.context.getContentResolver()).registerInputStreamSupplier(source,
                () -> new ByteArrayInputStream(encoded) {

                    @Override
                    public synchronized int read(byte[] buffer, int offset, int length) {
                        awaitRelease();
                        return super.read(buffer, offset, length);
                    }

                    @Override
                    public synchronized int read() {
                        awaitRelease();
                        return super.read();
                    }

                    private void awaitRelease() {
                        reading.countDown();
                        try {
                            release.await();
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }

                });
        return source;
    }

    private boolean importPicture(Uri source) {
        return AvatarImage.importPicture(this.context, source, AvatarImage.importTicket());
    }

    private File[] avatarFiles() {
        return this.directory.listFiles((dir, name) -> AvatarImage.isAvatarFile(name));
    }

    private Uri registerPicture() {
        byte[] encoded = pictureBytes();
        Uri source = Uri.parse("content://hx.test/picture");
        Shadows.shadowOf(this.context.getContentResolver()).registerInputStreamSupplier(source,
                () -> new ByteArrayInputStream(encoded));
        return source;
    }

    private static byte[] pictureBytes() {
        Bitmap bitmap = Bitmap.createBitmap(PICTURE_PX, PICTURE_PX, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.RED);
        ByteArrayOutputStream encoded = new ByteArrayOutputStream();
        Assert.assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, encoded));
        return encoded.toByteArray();
    }

    @Test
    public void findNoPictureWhenNothingIsSaved() {
        Assert.assertNull(AvatarImage.savedFile());
        Assert.assertFalse(AvatarImage.hasSavedPicture());
    }

    @Test
    public void findTheSavedPicture() throws IOException {
        Assert.assertTrue(new File(this.directory, SAVED_NAME).createNewFile());
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, SAVED_NAME);

        Assert.assertEquals(new File(this.directory, SAVED_NAME), AvatarImage.savedFile());
        Assert.assertTrue(AvatarImage.hasSavedPicture());
    }

    @Test
    public void reportNoPictureWhenTheSavedFileIsMissing() {
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, SAVED_NAME);

        Assert.assertFalse(AvatarImage.hasSavedPicture());
    }

    @Test
    public void ignoreASavedNameOutsideTheAvatarFolder() {
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, "../../databases/chat.db");

        Assert.assertNull(AvatarImage.savedFile());
    }

    @Test
    public void removeThePictureAndForgetItsName() throws IOException {
        File saved = new File(this.directory, SAVED_NAME);
        Assert.assertTrue(saved.createNewFile());
        PatchSettings.setText(PatchSettings.ASSISTANT_AVATAR_FILE, SAVED_NAME);

        Assert.assertEquals(AvatarImage.Removal.COMPLETE, AvatarImage.removePicture(this.context));

        Assert.assertFalse(saved.exists());
        Assert.assertFalse(AvatarImage.hasSavedPicture());
    }

    @Test
    public void deleteEveryAvatarFileButNothingElse() throws IOException {
        File other = new File(this.directory, OTHER_NAME);
        File foreign = new File(this.directory, FOREIGN_NAME);
        Assert.assertTrue(other.createNewFile());
        Assert.assertTrue(foreign.createNewFile());

        AvatarImage.deleteFiles(this.context);

        Assert.assertFalse(other.exists());
        Assert.assertTrue(foreign.exists());
    }

}
