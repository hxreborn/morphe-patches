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
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class DownloadCipherTest {

    private static final long MEBIBYTE = 1L << 20;

    private static final int SEED = 1287;

    private static final int KEY_BYTES = 32;

    private static final int IV_BYTES = 16;

    private static final int SMALL_FILE_BYTES = 20_000;

    private static final long LARGE_FILE_BYTES = 68_198_619L;

    private static final int ODD_CHUNK_BYTES = 777;

    @Test
    public void coversTheHeadAndTailOfASmallFileOnce() {
        // when
        List<CipherWindow> windows = DownloadCipher.windowsOf(SMALL_FILE_BYTES);

        // then
        Assertions.assertThat(windows).hasSize(2);
        Assertions.assertThat(windows.get(0).start()).isZero();
        Assertions.assertThat(windows.get(0).end()).isEqualTo(DownloadCipher.WINDOW_BYTES);
        Assertions.assertThat(windows.get(1).start()).isEqualTo(SMALL_FILE_BYTES - DownloadCipher.WINDOW_BYTES);
        Assertions.assertThat(windows.get(1).end()).isEqualTo(SMALL_FILE_BYTES);
    }

    @Test
    public void mergesWindowsThatOverlap() {
        // when
        List<CipherWindow> windows = DownloadCipher.windowsOf(DownloadCipher.WINDOW_BYTES + 1);

        // then
        Assertions.assertThat(windows).hasSize(1);
        Assertions.assertThat(windows.get(0).end()).isEqualTo(DownloadCipher.WINDOW_BYTES + 1);
    }

    @Test
    public void placesEightWindowsInALargeFile() {
        // when
        List<CipherWindow> windows = DownloadCipher.windowsOf(LARGE_FILE_BYTES);

        // then
        Assertions.assertThat(windows)
            .extracting(CipherWindow::start)
            .containsExactly(0L, MEBIBYTE - DownloadCipher.WINDOW_BYTES, 2 * MEBIBYTE - DownloadCipher.WINDOW_BYTES,
                    3 * MEBIBYTE - DownloadCipher.WINDOW_BYTES, LARGE_FILE_BYTES - 3 * MEBIBYTE,
                    LARGE_FILE_BYTES - 2 * MEBIBYTE, LARGE_FILE_BYTES - MEBIBYTE,
                    LARGE_FILE_BYTES - DownloadCipher.WINDOW_BYTES);
    }

    @Test
    public void carriesTheCounterAcrossBytes() {
        // given
        byte[] iv = new byte[IV_BYTES];
        Arrays.fill(iv, (byte) 0xff);
        iv[0] = 0;

        // when
        byte[] counter = DownloadCipher.counterAt(iv, 1);

        // then
        byte[] expected = new byte[IV_BYTES];
        expected[0] = 1;
        Assertions.assertThat(counter).isEqualTo(expected);
    }

    @Test
    public void decryptsOnlyTheWindowsWhateverTheChunkSize() throws GeneralSecurityException {
        // given
        long size = 3 * MEBIBYTE + 12_345;
        byte[] key = randomBytes(KEY_BYTES);
        byte[] iv = randomBytes(IV_BYTES);
        byte[] plain = randomBytes((int) size);
        byte[] encrypted = encryptWindows(plain, key, iv);
        DownloadCipher cipher = new DownloadCipher(key, iv, size);

        // when
        byte[] decrypted = encrypted.clone();
        for (int offset = 0; offset < decrypted.length; offset += ODD_CHUNK_BYTES) {
            int length = Math.min(ODD_CHUNK_BYTES, decrypted.length - offset);
            byte[] chunk = Arrays.copyOfRange(decrypted, offset, offset + length);
            cipher.decrypt(chunk, length, offset);
            System.arraycopy(chunk, 0, decrypted, offset, length);
        }

        // then
        Assertions.assertThat(encrypted).isNotEqualTo(plain);
        Assertions.assertThat(decrypted).isEqualTo(plain);
    }

    private static byte[] encryptWindows(byte[] plain, byte[] key, byte[] iv) throws GeneralSecurityException {
        Cipher whole = Cipher.getInstance("AES/CTR/NoPadding");
        whole.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(iv));
        byte[] stream = whole.doFinal(new byte[plain.length]);
        byte[] encrypted = plain.clone();
        for (CipherWindow window : DownloadCipher.windowsOf(plain.length)) {
            for (long index = window.start(); index < window.end(); index++) {
                encrypted[(int) index] ^= stream[(int) index];
            }
        }
        return encrypted;
    }

    private static byte[] randomBytes(int count) {
        byte[] bytes = new byte[count];
        new Random(SEED + count).nextBytes(bytes);
        return bytes;
    }

}
