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
package app.hxreborn.extension.deepseek.localapi.server;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;

final class PathDecoder {

    private static final int HEX_RADIX = 16;

    private static final int ESCAPE_DIGITS = 2;

    private PathDecoder() {
    }

    static String decode(String encoded) throws RequestRejectedException {
        ByteArrayOutputStream decoded = new ByteArrayOutputStream(encoded.length());
        int index = 0;
        while (index < encoded.length()) {
            char next = encoded.charAt(index);
            index++;
            if (next == '%') {
                decoded.write(escapedByte(encoded, index));
                index += ESCAPE_DIGITS;
            } else {
                decoded.write(next);
            }
        }
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(decoded.toByteArray())).toString();
        } catch (CharacterCodingException ex) {
            throw RequestRejectedException.malformed("The path is not valid UTF-8");
        }
    }

    private static int escapedByte(String encoded, int start) throws RequestRejectedException {
        if (start + ESCAPE_DIGITS > encoded.length()) {
            throw invalidEscape();
        }
        int high = hexDigit(encoded.charAt(start));
        int low = hexDigit(encoded.charAt(start + 1));
        if (high < 0 || low < 0 || high + low == 0) {
            throw invalidEscape();
        }
        return high * HEX_RADIX + low;
    }

    private static int hexDigit(char value) {
        return Character.digit(value, HEX_RADIX);
    }

    private static RequestRejectedException invalidEscape() {
        return RequestRejectedException.malformed("The path has an invalid percent escape");
    }

}
