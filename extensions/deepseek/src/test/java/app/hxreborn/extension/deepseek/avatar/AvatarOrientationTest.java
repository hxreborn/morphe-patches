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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.ExifInterface;
import android.net.Uri;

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
import org.robolectric.annotation.GraphicsMode;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(manifest = Config.NONE, sdk = 28)
public final class AvatarOrientationTest {

    private static final int PICTURE_PX = 64;

    private static final int JPEG_QUALITY = 100;

    private static final int SAVED_PX = 256;

    private static final int NEAR_EDGE_PX = 48;

    private static final int FAR_EDGE_PX = SAVED_PX - NEAR_EDGE_PX;

    private static final int CENTER_PX = SAVED_PX / 2;

    private static final int CHANNEL_DOMINANCE = 100;

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private Context context;

    @Before
    public void initializePreferences() {
        this.context = RuntimeEnvironment.getApplication();
        PatchSettings.initialize(this.context);
        PatchSettings.resetToDefaults();
    }

    @After
    public void resetPreferences() {
        AvatarImage.deleteFiles(this.context);
        PatchSettings.resetToDefaults();
    }

    @Test
    public void keepTheStoredLayoutWhenTheOrientationIsNormal() throws IOException {
        Bitmap saved = importLeftRedRightBlue(ExifInterface.ORIENTATION_NORMAL);

        assertRed(saved.getPixel(NEAR_EDGE_PX, CENTER_PX));
        assertBlue(saved.getPixel(FAR_EDGE_PX, CENTER_PX));
    }

    @Test
    public void turnTheLeftSideToTheTopWhenTheOrientationIsRotate90() throws IOException {
        Bitmap saved = importLeftRedRightBlue(ExifInterface.ORIENTATION_ROTATE_90);

        assertRed(saved.getPixel(CENTER_PX, NEAR_EDGE_PX));
        assertBlue(saved.getPixel(CENTER_PX, FAR_EDGE_PX));
    }

    @Test
    public void turnTheLeftSideToTheBottomWhenTheOrientationIsRotate270() throws IOException {
        Bitmap saved = importLeftRedRightBlue(ExifInterface.ORIENTATION_ROTATE_270);

        assertBlue(saved.getPixel(CENTER_PX, NEAR_EDGE_PX));
        assertRed(saved.getPixel(CENTER_PX, FAR_EDGE_PX));
    }

    @Test
    public void swapTheSidesWhenTheOrientationIsFlipHorizontal() throws IOException {
        Bitmap saved = importLeftRedRightBlue(ExifInterface.ORIENTATION_FLIP_HORIZONTAL);

        assertBlue(saved.getPixel(NEAR_EDGE_PX, CENTER_PX));
        assertRed(saved.getPixel(FAR_EDGE_PX, CENTER_PX));
    }

    private Bitmap importLeftRedRightBlue(int orientation) throws IOException {
        File picture = leftRedRightBlueJpeg(orientation);
        Uri source = Uri.fromFile(picture);

        Assert.assertTrue(AvatarImage.importPicture(this.context, source, AvatarImage.importTicket()));

        Bitmap saved = BitmapFactory.decodeFile(AvatarImage.savedFile().getAbsolutePath());
        Assert.assertEquals(SAVED_PX, saved.getWidth());
        Assert.assertEquals(SAVED_PX, saved.getHeight());
        return saved;
    }

    private File leftRedRightBlueJpeg(int orientation) throws IOException {
        Bitmap bitmap = Bitmap.createBitmap(PICTURE_PX, PICTURE_PX, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint();
        paint.setColor(Color.RED);
        canvas.drawRect(0, 0, PICTURE_PX / 2f, PICTURE_PX, paint);
        paint.setColor(Color.BLUE);
        canvas.drawRect(PICTURE_PX / 2f, 0, PICTURE_PX, PICTURE_PX, paint);
        File file = this.folder.newFile("picture.jpg");
        try (FileOutputStream output = new FileOutputStream(file)) {
            Assert.assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output));
        }
        ExifInterface exif = new ExifInterface(file.getAbsolutePath());
        exif.setAttribute(ExifInterface.TAG_ORIENTATION, Integer.toString(orientation));
        exif.saveAttributes();
        return file;
    }

    private static void assertRed(int color) {
        Assert.assertTrue(Color.red(color) - Color.blue(color) > CHANNEL_DOMINANCE);
    }

    private static void assertBlue(int color) {
        Assert.assertTrue(Color.blue(color) - Color.red(color) > CHANNEL_DOMINANCE);
    }

}
