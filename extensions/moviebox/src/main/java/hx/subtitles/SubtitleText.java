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
package hx.subtitles;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

final class SubtitleText {

    private static final Charset ARABIC_WINDOWS = Charset.forName("windows-1256");

    private static final Charset WESTERN_WINDOWS = Charset.forName("windows-1252");

    private SubtitleText() {
    }

    static String decode(byte[] file) {
        return new String(file, charsetOf(file));
    }

    private static Charset charsetOf(byte[] file) {
        if (startsWith(file, 0xFF, 0xFE) || startsWith(file, 0xFE, 0xFF)) {
            return StandardCharsets.UTF_16;
        }
        if (isUtf8(file)) {
            return StandardCharsets.UTF_8;
        }
        return isMostlyNonLatin(file) ? ARABIC_WINDOWS : WESTERN_WINDOWS;
    }

    private static boolean startsWith(byte[] file, int first, int second) {
        return file.length > 1 && (file[0] & 0xFF) == first && (file[1] & 0xFF) == second;
    }

    private static boolean isUtf8(byte[] file) {
        try {
            StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(file));
            return true;
        } catch (CharacterCodingException ex) {
            return false;
        }
    }

    private static boolean isMostlyNonLatin(byte[] file) {
        int latin = 0;
        int other = 0;
        for (byte value : file) {
            if (value < 0) {
                other++;
            } else if (Character.isLetter(value)) {
                latin++;
            }
        }
        return other > latin;
    }

}
