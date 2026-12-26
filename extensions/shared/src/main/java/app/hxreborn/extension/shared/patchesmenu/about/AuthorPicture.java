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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

final class AuthorPicture {

    private static final String WEBP = """
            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
            HU0A4GZh26W605UhrqSIC8aY9yM3WAAA
            """;

    private AuthorPicture() {
    }

    static Bitmap decode() {
        byte[] webp = Base64.decode(WEBP, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(webp, 0, webp.length);
    }

}
