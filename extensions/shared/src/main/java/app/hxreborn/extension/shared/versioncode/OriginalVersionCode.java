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
package app.hxreborn.extension.shared.versioncode;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.pm.PackageInfo;
import android.os.Build;

@SuppressWarnings("unused")
public final class OriginalVersionCode {

    private static final long LOWER_BITS_MASK = 0x00000000FFFFFFFFL;

    private static final long UPPER_BITS_MASK = 0xFFFFFFFF00000000L;

    private OriginalVersionCode() {

    }

    @SuppressWarnings("SameReturnValue")
    private static int originalVersionCode() {
        return 0;
    }

    @SuppressWarnings("deprecation")
    public static int getVersionCode(PackageInfo info) {
        int versionCode = info.versionCode;
        if (versionCode == Integer.MAX_VALUE) {
            return originalVersionCode();
        }
        return versionCode;
    }

    @TargetApi(Build.VERSION_CODES.P)
    @SuppressLint("UseRequiresApi")
    public static long getVersionCodeLong(PackageInfo info) {
        long versionCode = info.getLongVersionCode();
        if ((versionCode & LOWER_BITS_MASK) == Integer.MAX_VALUE) {
            return (versionCode & UPPER_BITS_MASK) | (originalVersionCode() & LOWER_BITS_MASK);
        }
        return versionCode;
    }

}
