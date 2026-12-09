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
package app.hxreborn.extension.localsend.hotspot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.junit.Test;

public class QrCodeTest {

    private static final String WIFI_TEXT = "WIFI:T:WPA;S:Test;P:secret123;;";

    private static final String WIFI_MATRIX_DIGEST = "3b5127cb27a87e09f526bdfabea7160d3ecd5855f637b241d485f4d48a51cdbf";

    private static final int VERSION_ONE_SIZE = 21;

    private static final int VERSION_THREE_SIZE = 29;

    private static final int FINDER_SIZE = 7;

    @Test
    public void shortTextUsesVersionOne() {
        assertEquals(VERSION_ONE_SIZE, QrCode.encode("A").length);
    }

    @Test
    public void wifiTextUsesVersionThree() {
        assertEquals(VERSION_THREE_SIZE, QrCode.encode(WIFI_TEXT).length);
    }

    @Test
    public void wifiTextMatrixIsStable() throws NoSuchAlgorithmException {
        assertEquals(WIFI_MATRIX_DIGEST, digest(QrCode.encode(WIFI_TEXT)));
    }

    @Test
    public void everyCornerHoldsAFinderPattern() {
        boolean[][] modules = QrCode.encode(WIFI_TEXT);
        int last = modules.length - FINDER_SIZE;
        assertFinder(modules, 0, 0);
        assertFinder(modules, 0, last);
        assertFinder(modules, last, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void textBeyondVersionTenIsRejected() {
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < 300; index++) {
            text.append('x');
        }
        QrCode.encode(text.toString());
    }

    private static void assertFinder(boolean[][] modules, int row, int column) {
        for (int offset = 0; offset < FINDER_SIZE; offset++) {
            assertTrue(modules[row][column + offset]);
            assertTrue(modules[row + FINDER_SIZE - 1][column + offset]);
            assertTrue(modules[row + offset][column]);
            assertTrue(modules[row + offset][column + FINDER_SIZE - 1]);
        }
        assertFalse(modules[row + 1][column + 1]);
        assertTrue(modules[row + 3][column + 3]);
    }

    private static String digest(boolean[][] modules) throws NoSuchAlgorithmException {
        StringBuilder bits = new StringBuilder();
        for (boolean[] row : modules) {
            for (boolean dark : row) {
                bits.append(dark ? '1' : '0');
            }
        }
        StringBuilder hex = new StringBuilder();
        for (byte value : MessageDigest.getInstance("SHA-256")
            .digest(bits.toString().getBytes(Charset.forName("UTF-8")))) {
            hex.append(String.format("%02x", value));
        }
        return hex.toString();
    }

}
