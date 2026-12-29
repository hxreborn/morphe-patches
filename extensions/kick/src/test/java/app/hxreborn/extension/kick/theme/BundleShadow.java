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
package app.hxreborn.extension.kick.theme;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import android.content.Context;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@Implements(StockBackground.class)
public final class BundleShadow {

    static final String PATCHED_BUNDLE = "black #000000 base #000000 overlay #000000A6";

    @Implementation
    protected static InputStream openBundle(Context context) {
        return new ByteArrayInputStream(PATCHED_BUNDLE.getBytes(StandardCharsets.US_ASCII));
    }

    @Implementation
    protected static int[] colorOffsets() {
        return new int[] { PATCHED_BUNDLE.indexOf("#", PATCHED_BUNDLE.indexOf("base")),
                PATCHED_BUNDLE.lastIndexOf("#") };
    }

}
