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
package hx.gateway;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;

@SuppressWarnings("unused")
public final class TvBuildTag {

    private static final BuildTagFormat FORMAT = BuildTagFormat.MICROS_WITH_NONCE;

    private TvBuildTag() {
    }

    public static String create() {
        return (Stock.TAG != null) ? Stock.TAG.next() : null;
    }

    public static String keepStockTag(String savedTag) {
        return isSignedWith(Stock.CERTIFICATE, savedTag) ? savedTag : "";
    }

    static boolean isSignedWith(byte[] certificate, String tag) {
        int separator = (tag != null) ? tag.indexOf('.') : -1;
        if (certificate == null || separator < 0) {
            return false;
        }
        try {
            String seed = Digests.sha256Hex(certificate) + FORMAT.salt() + tag.substring(0, separator);
            return Digests.md5Hex(seed.getBytes(StandardCharsets.UTF_8)).equals(tag.substring(separator + 1));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static final class Stock {

        static final byte[] CERTIFICATE = BuildTag.readCertificate(TvBuildTag.class.getClassLoader());

        static final BuildTag TAG = (CERTIFICATE != null) ? BuildTag.fromCertificate(CERTIFICATE, FORMAT) : null;

    }

}
