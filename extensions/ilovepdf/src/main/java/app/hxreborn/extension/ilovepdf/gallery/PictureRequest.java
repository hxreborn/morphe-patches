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

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import android.annotation.TargetApi;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.ext.SdkExtensions;
import android.provider.MediaStore;
import android.webkit.MimeTypeMap;

final class PictureRequest {

    private static final String ANY_PICTURE = "image/*";

    private static final String PICTURE_PREFIX = "image/";

    private static final int PHOTO_PICKER_EXTENSION = 2;

    private final String[] types;

    private final boolean multiple;

    private PictureRequest(List<String> extensions, boolean multiple) {
        this.types = pictureTypes(extensions);
        this.multiple = multiple;
    }

    static PictureRequest several(List<String> extensions) {
        return new PictureRequest(extensions, true);
    }

    static PictureRequest single(List<String> extensions) {
        return new PictureRequest(extensions, false);
    }

    boolean isEmpty() {
        return this.types.length == 0;
    }

    static boolean hasPhotoPicker() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                && SdkExtensions.getExtensionVersion(Build.VERSION_CODES.R) >= PHOTO_PICKER_EXTENSION);
    }

    @TargetApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    Intent photoPicker() {
        Intent intent = withTypes(new Intent(MediaStore.ACTION_PICK_IMAGES));
        if (this.multiple) {
            intent.putExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, MediaStore.getPickImagesMaxLimit());
            intent.putExtra(MediaStore.EXTRA_PICK_IMAGES_IN_ORDER, true);
        }
        return intent;
    }

    Intent documentPicker() {
        return withTypes(new Intent(Intent.ACTION_OPEN_DOCUMENT)).addCategory(Intent.CATEGORY_OPENABLE)
            .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, this.multiple);
    }

    private Intent withTypes(Intent intent) {
        return intent.setType(ANY_PICTURE).putExtra(Intent.EXTRA_MIME_TYPES, this.types);
    }

    static List<Uri> picked(Intent result) {
        List<Uri> pictures = new ArrayList<>();
        ClipData clip = result.getClipData();
        if (clip != null) {
            for (int index = 0; index < clip.getItemCount(); index++) {
                pictures.add(clip.getItemAt(index).getUri());
            }
        } else if (result.getData() != null) {
            pictures.add(result.getData());
        }
        return pictures;
    }

    private static String[] pictureTypes(List<String> extensions) {
        Set<String> types = new LinkedHashSet<>();
        for (String extension : extensions) {
            String type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase(Locale.ROOT));
            if (type != null && type.startsWith(PICTURE_PREFIX)) {
                types.add(type);
            }
        }
        return types.toArray(new String[0]);
    }

}
