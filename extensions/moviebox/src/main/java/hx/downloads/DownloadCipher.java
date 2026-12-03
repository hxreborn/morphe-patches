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
package hx.downloads;

import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

final class DownloadCipher {

    static final int WINDOW_BYTES = 8192;

    static final long WINDOW_SPACING_BYTES = 1L << 20;

    static final int SPACED_WINDOWS_PER_END = 3;

    private static final String TRANSFORMATION = "AES/CTR/NoPadding";

    private static final String KEY_ALGORITHM = "AES";

    private static final int BLOCK_BYTES = 16;

    private static final int BYTE_MASK = 0xff;

    private static final int BITS_PER_BYTE = 8;

    private final SecretKeySpec key;

    private final byte[] iv;

    private final List<CipherWindow> windows;

    DownloadCipher(byte[] key, byte[] iv, long fileSize) {
        this.key = new SecretKeySpec(key, KEY_ALGORITHM);
        this.iv = iv.clone();
        this.windows = windowsOf(fileSize);
    }

    static List<CipherWindow> windowsOf(long fileSize) {
        List<CipherWindow> candidates = new ArrayList<>();
        addClipped(candidates, 0, WINDOW_BYTES, fileSize);
        addClipped(candidates, fileSize - WINDOW_BYTES, fileSize, fileSize);
        for (int index = 1; index <= SPACED_WINDOWS_PER_END; index++) {
            long spacing = index * WINDOW_SPACING_BYTES;
            addClipped(candidates, spacing - WINDOW_BYTES, spacing, fileSize);
            addClipped(candidates, fileSize - spacing, fileSize - spacing + WINDOW_BYTES, fileSize);
        }
        Collections.sort(candidates, (left, right) -> Long.compare(left.start(), right.start()));
        List<CipherWindow> merged = new ArrayList<>();
        for (CipherWindow window : candidates) {
            int last = merged.size() - 1;
            if (last >= 0 && window.start() <= merged.get(last).end()) {
                long end = Math.max(merged.get(last).end(), window.end());
                merged.set(last, new CipherWindow(merged.get(last).start(), end));
            } else {
                merged.add(window);
            }
        }
        return merged;
    }

    private static void addClipped(List<CipherWindow> windows, long start, long end, long fileSize) {
        long clippedStart = Math.max(0, start);
        long clippedEnd = Math.min(fileSize, end);
        if (clippedStart < clippedEnd) {
            windows.add(new CipherWindow(clippedStart, clippedEnd));
        }
    }

    void decrypt(byte[] buffer, int length, long fileOffset) throws GeneralSecurityException {
        long chunkEnd = fileOffset + length;
        for (CipherWindow window : this.windows) {
            long from = Math.max(fileOffset, window.start());
            long to = Math.min(chunkEnd, window.end());
            if (from < to) {
                decryptRange(buffer, (int) (from - fileOffset), (int) (to - from), from);
            }
        }
    }

    private void decryptRange(byte[] buffer, int bufferOffset, int length, long fileOffset)
            throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, this.key, new IvParameterSpec(counterAt(this.iv, fileOffset / BLOCK_BYTES)));
        int skipped = (int) (fileOffset % BLOCK_BYTES);
        if (skipped > 0) {
            cipher.update(new byte[skipped]);
        }
        int written = cipher.update(buffer, bufferOffset, length, buffer, bufferOffset);
        if (written != length) {
            throw new GeneralSecurityException("Cipher returned " + written + " of " + length + " bytes");
        }
    }

    static byte[] counterAt(byte[] iv, long block) {
        byte[] counter = iv.clone();
        long carry = block;
        for (int index = counter.length - 1; index >= 0 && carry > 0; index--) {
            int sum = (counter[index] & BYTE_MASK) + (int) (carry & BYTE_MASK);
            counter[index] = (byte) sum;
            carry = (carry >>> BITS_PER_BYTE) + (sum >>> BITS_PER_BYTE);
        }
        return counter;
    }

}
