/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2470
 *
 * File-Specific License Notice (GPLv3 Section 7 Terms)
 *
 * This file is part of the Morphe project and is licensed under
 * the GNU General Public License version 3 (GPLv3), with the Additional
 * Terms under Section 7 described in the LICENSE file.
 *
 * https://www.gnu.org/licenses/gpl-3.0.html
 *
 * Section 7b: Notice Preservation
 * -------------------------------
 * This entire comment block must be preserved in all copies,
 * distributions, and derivative works of this file, in both
 * original and modified source forms.
 *
 * Portions of this software are provided "AS IS" by the Morphe software project.
 * Any express or implied warranties, including the implied warranties of
 * merchantability and fitness for a particular purpose, are disclaimed.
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
