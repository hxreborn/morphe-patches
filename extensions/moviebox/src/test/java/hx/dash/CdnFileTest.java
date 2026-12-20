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
package hx.dash;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import hx.testing.LocalCdn;
import hx.testing.Mp4Fixtures;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class CdnFileTest {

    private static final String COOKIE = "fresh=1";

    private static final String SEGMENT = "/chunk-stream0-00001.m4s";

    private static final byte[] BODY = Mp4Fixtures.bytes(300_000, 7);

    private static final long STALLED_CHUNK_START = 2 * 48 * 1024;

    private static final String WEBSITE_FILE = "/web1080.mp4";

    private static final byte[] WEBSITE_BODY = Mp4Fixtures.bytes(3_500_000, 11);

    private static final long FIRST_READ_BYTES = 48 * 1024;

    private static final long WEBSITE_READ_BYTES = 1024 * 1024;

    private static final long STALLED_WEBSITE_CHUNK_START = FIRST_READ_BYTES + WEBSITE_READ_BYTES;

    private static final long STALLED_WRITE_LIMIT_MS = 15_000L;

    private static final CdnCookies FIXED_COOKIES = new CdnCookies() {
        @Override
        public String current() {
            return COOKIE;
        }

        @Override
        public String refresh(String rejected) {
            return COOKIE;
        }
    };

    private LocalCdn cdn;

    @Before
    public void startCdn() throws IOException {
        this.cdn = new LocalCdn(COOKIE);
        this.cdn.put(SEGMENT, BODY);
        this.cdn.put(WEBSITE_FILE, WEBSITE_BODY);
    }

    @After
    public void stopCdn() {
        this.cdn.close();
    }

    @Test
    public void writesTheWholeFileInOrder() throws IOException {
        // when
        CdnFile file = CdnFile.open(this.cdn.url(SEGMENT), 0, FIXED_COOKIES, null);
        byte[] written = write(file, file.length - 1);

        // then
        Assertions.assertThat(file.length).isEqualTo(BODY.length);
        Assertions.assertThat(written).isEqualTo(BODY);
        Assertions.assertThat(this.cdn.rangesOn(SEGMENT)).contains("49152-98303").hasSize(7);
    }

    @Test
    public void writesFromTheRequestedStart() throws IOException {
        // when
        CdnFile file = CdnFile.open(this.cdn.url(SEGMENT), 100_000, FIXED_COOKIES, null);
        byte[] written = write(file, 199_999);

        // then
        Assertions.assertThat(written).isEqualTo(Arrays.copyOfRange(BODY, 100_000, 200_000));
    }

    @Test
    public void readsChunksInParallel() throws IOException {
        // given
        this.cdn.delayRanges(50);

        // when
        CdnFile file = CdnFile.open(this.cdn.url(SEGMENT), 0, FIXED_COOKIES, null);
        write(file, file.length - 1);

        // then
        Assertions.assertThat(this.cdn.peakConcurrentRanges()).isGreaterThan(1);
    }

    @Test
    public void retriesAChunkReadThatStalls() throws IOException {
        // given
        this.cdn.stallRangeOnce(STALLED_CHUNK_START);
        long startedMs = System.currentTimeMillis();

        // when
        CdnFile file = CdnFile.open(this.cdn.url(SEGMENT), 0, FIXED_COOKIES, null);
        byte[] written = write(file, file.length - 1);

        // then
        Assertions.assertThat(written).isEqualTo(BODY);
        Assertions.assertThat(System.currentTimeMillis() - startedMs).isLessThan(STALLED_WRITE_LIMIT_MS);
        Assertions.assertThat(this.cdn.rangesOn(SEGMENT))
            .filteredOn((range) -> range.startsWith(STALLED_CHUNK_START + "-"))
            .hasSize(2);
    }

    @Test
    public void readsAWebsiteFileInMebibyteChunksAfterASmallFirstRead() throws IOException {
        // when
        CdnFile file = CdnFile.openWebsiteFile(this.cdn.url(WEBSITE_FILE), 0, FIXED_COOKIES, null);
        byte[] written = write(file, file.length - 1);

        // then
        Assertions.assertThat(written).isEqualTo(WEBSITE_BODY);
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE)).contains("0-" + (FIRST_READ_BYTES - 1),
                FIRST_READ_BYTES + "-" + (FIRST_READ_BYTES + WEBSITE_READ_BYTES - 1),
                STALLED_WEBSITE_CHUNK_START + "-" + (STALLED_WEBSITE_CHUNK_START + WEBSITE_READ_BYTES - 1));
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE)).hasSize(5);
    }

    @Test
    public void retriesAWebsiteFileChunkThatStalls() throws IOException {
        // given
        this.cdn.stallRangeOnce(STALLED_WEBSITE_CHUNK_START);
        long startedMs = System.currentTimeMillis();

        // when
        CdnFile file = CdnFile.openWebsiteFile(this.cdn.url(WEBSITE_FILE), 0, FIXED_COOKIES, null);
        byte[] written = write(file, file.length - 1);

        // then
        Assertions.assertThat(written).isEqualTo(WEBSITE_BODY);
        Assertions.assertThat(System.currentTimeMillis() - startedMs).isLessThan(STALLED_WRITE_LIMIT_MS);
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE))
            .filteredOn((range) -> range.startsWith(STALLED_WEBSITE_CHUNK_START + "-"))
            .hasSize(2);
    }

    private static byte[] write(CdnFile file, long end) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        file.write(out, end);
        return out.toByteArray();
    }

}
