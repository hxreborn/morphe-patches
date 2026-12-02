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

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class DownloadRowTest {

    private static final int FREE_CONTENT_ACCESS = 2;

    private static final int MEMBER_ENTITLEMENT_ACCESS = 1;

    private static final int UNKNOWN_VERSION = 2;

    private static final String MP4 = "video/mp4";

    private static final String MATROSKA = "video/x-matroska";

    private static final String HLS_PLAYLIST = "application/x-mpegurl";

    private static final byte[] IV = new byte[16];

    private static final byte[] STORED_KEY = new byte[32];

    @Test
    public void copiesAnUnencryptedDownloadAsItIs() {
        DownloadRow row = row(DownloadRow.UNENCRYPTED, FREE_CONTENT_ACCESS, null, null);

        Assertions.assertThat(row.isSupported()).isTrue();
        Assertions.assertThat(row.isEncrypted()).isFalse();
    }

    @Test
    public void decryptsFreeContentWithTheAppKey() {
        DownloadRow row = row(DownloadRow.AES_CTR, FREE_CONTENT_ACCESS, IV, null);

        Assertions.assertThat(row.isSupported()).isTrue();
        Assertions.assertThat(row.usesStoredKey()).isFalse();
    }

    @Test
    public void requiresTheStoredKeyForMemberContent() {
        Assertions.assertThat(row(DownloadRow.AES_CTR, MEMBER_ENTITLEMENT_ACCESS, IV, STORED_KEY).isSupported())
            .isTrue();
        Assertions.assertThat(row(DownloadRow.AES_CTR, MEMBER_ENTITLEMENT_ACCESS, IV, null).isSupported()).isFalse();
    }

    @Test
    public void refusesAnUnknownEncryptionVersion() {
        Assertions.assertThat(row(UNKNOWN_VERSION, FREE_CONTENT_ACCESS, IV, null).isSupported()).isFalse();
    }

    @Test
    public void savesAMatroskaDownload() {
        Assertions.assertThat(row(MATROSKA, DownloadRow.UNENCRYPTED, FREE_CONTENT_ACCESS, null, null).isSupported())
            .isTrue();
    }

    @Test
    public void refusesAFileThatIsNotAVideo() {
        Assertions.assertThat(row(HLS_PLAYLIST, DownloadRow.UNENCRYPTED, FREE_CONTENT_ACCESS, null, null).isSupported())
            .isFalse();
        Assertions.assertThat(row(null, DownloadRow.UNENCRYPTED, FREE_CONTENT_ACCESS, null, null).isSupported())
            .isFalse();
    }

    @Test
    public void refusesAMissingIv() {
        Assertions.assertThat(row(DownloadRow.AES_CTR, FREE_CONTENT_ACCESS, null, null).isSupported()).isFalse();
    }

    private static DownloadRow row(int encryptionVersion, int accessType, byte[] iv, byte[] storedKey) {
        return row(MP4, encryptionVersion, accessType, iv, storedKey);
    }

    private static DownloadRow row(String mimeType, int encryptionVersion, int accessType, byte[] iv,
            byte[] storedKey) {
        return new DownloadRow("/d/movie.mp4", "movie.mp4", mimeType, "Movie", "480P", 1, encryptionVersion, accessType,
                iv, storedKey);
    }

}
