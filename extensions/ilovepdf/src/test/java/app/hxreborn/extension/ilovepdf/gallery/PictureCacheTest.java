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
package app.hxreborn.extension.ilovepdf.gallery;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Collections;

import android.content.Context;
import android.net.Uri;
import android.provider.OpenableColumns;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.fakes.RoboCursor;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 36)
public final class PictureCacheTest {

    private static final Uri PICTURE = Uri.parse("content://pictures/1");

    private static final byte[] CONTENT = { 1, 2, 3 };

    private final Context context = RuntimeEnvironment.getApplication();

    private final PictureCache cache = new PictureCache(this.context);

    @Test
    public void copiesThePictureUnderItsOwnName() throws IOException {
        givenPicture("holiday.jpg", new ByteArrayInputStream(CONTENT));

        File copy = this.cache.copy(PICTURE);

        Assert.assertEquals("holiday.jpg", copy.getName());
        Assert.assertArrayEquals(CONTENT, Files.readAllBytes(copy.toPath()));
    }

    @Test
    public void keepsTwoPicturesWithTheSameNameApart() throws IOException {
        givenPicture("holiday.jpg", new ByteArrayInputStream(CONTENT));

        Assert.assertNotEquals(this.cache.copy(PICTURE), this.cache.copy(PICTURE));
    }

    @Test
    public void staysInsideTheCacheWhenTheNameHoldsAPath() throws IOException {
        givenPicture("../../shared_prefs/settings.jpg", new ByteArrayInputStream(CONTENT));

        File copy = this.cache.copy(PICTURE);

        Assert.assertEquals("settings.jpg", copy.getName());
        Assert.assertTrue(copy.getCanonicalPath().startsWith(this.context.getCacheDir().getCanonicalPath()));
    }

    @Test
    public void leavesNothingBehindWhenThePictureCannotBeRead() {
        givenPicture("holiday.jpg", new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("unreadable");
            }
        });

        Assert.assertThrows(IOException.class, () -> this.cache.copy(PICTURE));

        Assert.assertEquals(0, root().list().length);
    }

    @Test
    public void clearsEveryCopy() throws IOException {
        givenPicture("holiday.jpg", new ByteArrayInputStream(CONTENT));
        this.cache.copy(PICTURE);

        this.cache.clear();

        Assert.assertFalse(root().exists());
    }

    private File root() {
        return new File(this.context.getCacheDir(), "hx_gallery_pictures");
    }

    private void givenPicture(String name, InputStream content) {
        RoboCursor cursor = new RoboCursor();
        cursor.setColumnNames(Collections.singletonList(OpenableColumns.DISPLAY_NAME));
        cursor.setResults(new Object[][] { { name } });
        Shadows.shadowOf(this.context.getContentResolver()).setCursor(PICTURE, cursor);
        Shadows.shadowOf(this.context.getContentResolver()).registerInputStream(PICTURE, content);
    }

}
