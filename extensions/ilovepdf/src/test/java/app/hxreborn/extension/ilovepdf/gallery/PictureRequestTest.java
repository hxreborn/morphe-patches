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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowMimeTypeMap;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 36)
public final class PictureRequestTest {

    private static final Uri FIRST = Uri.parse("content://media/1");

    private static final Uri SECOND = Uri.parse("content://media/2");

    @Before
    public void registerTypes() {
        ShadowMimeTypeMap types = Shadows.shadowOf(MimeTypeMap.getSingleton());
        types.addExtensionMimeTypeMapping("jpg", "image/jpeg");
        types.addExtensionMimeTypeMapping("jpeg", "image/jpeg");
        types.addExtensionMimeTypeMapping("png", "image/png");
        types.addExtensionMimeTypeMapping("pdf", "application/pdf");
    }

    @Test
    public void hidesTheButtonForToolsWithoutPictures() {
        Assert.assertTrue(PictureRequest.several(Arrays.asList("PDF", "GOOGLE DOCS")).isEmpty());
        Assert.assertTrue(PictureRequest.several(Collections.emptyList()).isEmpty());
    }

    @Test
    public void asksOnlyForTheTypesTheToolTakes() {
        Intent intent = PictureRequest.several(Arrays.asList("PDF", "JPG", "JPEG", "PNG")).photoPicker();

        Assert.assertArrayEquals(new String[] { "image/jpeg", "image/png" },
                intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES));
    }

    @Test
    public void asksForSeveralPicturesInOrder() {
        Intent intent = PictureRequest.several(Collections.singletonList("JPG")).photoPicker();

        Assert.assertTrue(intent.getBooleanExtra(MediaStore.EXTRA_PICK_IMAGES_IN_ORDER, false));
        Assert.assertTrue(intent.hasExtra(MediaStore.EXTRA_PICK_IMAGES_MAX));
    }

    @Test
    public void asksForOnePictureWhenTheScreenTakesOne() {
        PictureRequest request = PictureRequest.single(Collections.singletonList("JPG"));

        Assert.assertFalse(request.photoPicker().hasExtra(MediaStore.EXTRA_PICK_IMAGES_MAX));
        Assert.assertFalse(request.documentPicker().getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE, true));
    }

    @Test
    public void keepsTheOrderOfThePickedPictures() {
        ClipData clip = ClipData.newRawUri(null, SECOND);
        clip.addItem(new ClipData.Item(FIRST));
        Intent result = new Intent();
        result.setClipData(clip);

        List<Uri> pictures = PictureRequest.picked(result);

        Assert.assertEquals(Arrays.asList(SECOND, FIRST), pictures);
    }

    @Test
    public void readsASinglePictureFromTheData() {
        Assert.assertEquals(Collections.singletonList(FIRST), PictureRequest.picked(new Intent().setData(FIRST)));
    }

}
