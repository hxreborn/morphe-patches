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

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import android.content.Context;
import hx.downloads.DownloadConnections;
import hx.platform.PatchSwitches;
import hx.testing.LocalCdn;
import hx.testing.Mp4Fixtures;
import hx.testing.PrivateLogs;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class CdnFileTest {

    private static final String COOKIE = "fresh=1";

    private static final String SEGMENT = "/chunk-stream0-00001.m4s";

    private static final byte[] BODY = Mp4Fixtures.bytes(300_000, 7);

    private static final long STALLED_CHUNK_START = 2 * 48 * 1024;

    private static final String WEBSITE_FILE = "/web1080.mp4";

    private static final byte[] WEBSITE_BODY = Mp4Fixtures.bytes(5 * 1024 * 1024, 11);

    private static final long FIRST_READ_BYTES = 48 * 1024;

    private static final long WEBSITE_READ_BYTES = 1024 * 1024;

    private static final long STALLED_WEBSITE_CHUNK_START = WEBSITE_READ_BYTES;

    private static final long STALLED_WRITE_LIMIT_MS = 15_000L;

    private static final int READS_ACROSS_PARTS = 128;

    private static final long EXTRA_READ_WAIT_MS = 2000L;

    private static final String SIGNATURE = "private-signature-marker";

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

    private final PlayedBlocks playedBlocks = new PlayedBlocks(new ConcurrentHashMap<>());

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
    public void sendsEachPartBeforeTheNextOneArrives() throws IOException {
        // given
        List<Integer> sentBytes = new ArrayList<>();
        ByteArrayOutputStream client = new ByteArrayOutputStream() {
            @Override
            public void flush() {
                sentBytes.add(size());
            }
        };

        // when
        CdnFile file = CdnFile.open(this.cdn.url(SEGMENT), 0, FIXED_COOKIES, null);
        file.write(new BufferedOutputStream(client, 1 << 16), 99_999);

        // then
        Assertions.assertThat(sentBytes).containsExactly(49_152, 98_304, 100_000);
    }

    @Test
    public void logsARefusedReadWithoutTheUrlSignature() {
        assertReadFailureOmitsTheSignature("/expired.mp4", "HTTP 404 for 127.0.0.1/expired.mp4");
    }

    @Test
    public void logsAMissingContentRangeWithoutTheUrlSignature() {
        // given
        this.cdn.ignoreRanges();

        // when
        assertReadFailureOmitsTheSignature(SEGMENT, "no Content-Range length for 127.0.0.1" + SEGMENT);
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
        this.cdn.holdRangesUntilOverlap(2, 0);

        // when
        CdnFile file = CdnFile.open(this.cdn.url(SEGMENT), 0, FIXED_COOKIES, null);
        write(file, file.length - 1);

        // then
        Assertions.assertThat(this.cdn.peakConcurrentRanges()).as("reads open at once").isGreaterThan(1);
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
        byte[] written = play();

        // then
        Assertions.assertThat(written).isEqualTo(WEBSITE_BODY);
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE))
            .contains("0-" + (FIRST_READ_BYTES - 1), "0-" + (WEBSITE_READ_BYTES - 1),
                    STALLED_WEBSITE_CHUNK_START + "-" + (STALLED_WEBSITE_CHUNK_START + WEBSITE_READ_BYTES - 1));
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE)).hasSize(6);
    }

    @Test
    public void retriesAWebsiteFileChunkThatStalls() throws IOException {
        // given
        this.cdn.stallRangeOnce(STALLED_WEBSITE_CHUNK_START);
        long startedMs = System.currentTimeMillis();

        // when
        byte[] written = play();

        // then
        Assertions.assertThat(written).isEqualTo(WEBSITE_BODY);
        Assertions.assertThat(System.currentTimeMillis() - startedMs).isLessThan(STALLED_WRITE_LIMIT_MS);
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE))
            .filteredOn((range) -> range.startsWith(STALLED_WEBSITE_CHUNK_START + "-"))
            .hasSize(2);
    }

    @Test
    public void aFailedBlockIsReadAgainByTheNextConnection() {
        // given
        Future<byte[]> failed = this.playedBlocks.read("block", () -> {
            throw new IOException("refused");
        });
        Assertions.assertThatThrownBy(failed::get).hasRootCauseMessage("refused");

        // when
        Future<byte[]> retried = this.playedBlocks.read("block", () -> WEBSITE_BODY);

        // then
        Assertions.assertThat(retried).succeedsWithin(Duration.ofSeconds(5)).isEqualTo(WEBSITE_BODY);
    }

    @Test
    public void aHigherChoiceReadsMorePartsAtOnceInTheSameWindow() throws IOException {
        // given
        this.cdn.holdRangesUntilOverlap(9, 0);
        saveConnections(16);

        // when
        byte[] written = download(new ConnectionLimit(DownloadConnections::read));

        // then
        Assertions.assertThat(written).isEqualTo(WEBSITE_BODY);
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE))
            .contains(FIRST_READ_BYTES + "-" + (FIRST_READ_BYTES + WEBSITE_READ_BYTES / 2 - 1));
        Assertions.assertThat(this.cdn.peakConcurrentRanges()).as("reads open at once").isGreaterThan(8);
    }

    @Test
    public void writesTheWholeFileAtEveryKindOfNumber() throws IOException {
        for (int connections : new int[] { 1, 3, 5, 7, 9, 50, 100 }) {
            // given
            saveConnections(connections);

            // when
            byte[] written = download(new ConnectionLimit(DownloadConnections::read));

            // then
            Assertions.assertThat(written).as("%d connections", connections).isEqualTo(WEBSITE_BODY);
        }
    }

    @Test
    public void aLowerChoiceReadsNoMoreThanThatAtOnce() throws IOException {
        // given
        this.cdn.delayRanges(50);
        saveConnections(1);

        // when
        byte[] written = download(new ConnectionLimit(DownloadConnections::read));

        // then
        Assertions.assertThat(written).isEqualTo(WEBSITE_BODY);
        Assertions.assertThat(this.cdn.peakConcurrentRanges()).isEqualTo(1);
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE)).hasSize(6);
    }

    @Test
    public void partsAtTheHighestNumberShareOneLimit() throws Exception {
        // given
        this.cdn.holdRangesUntilOverlap(READS_ACROSS_PARTS, EXTRA_READ_WAIT_MS);
        saveConnections(100);
        ConnectionLimit limit = new ConnectionLimit(DownloadConnections::read);
        ExecutorService parts = Executors.newFixedThreadPool(4);

        // when
        List<Future<byte[]>> written = parts.invokeAll(Collections.nCopies(4, () -> download(limit)));
        parts.shutdown();

        // then
        for (Future<byte[]> part : written) {
            Assertions.assertThat(part.get()).isEqualTo(WEBSITE_BODY);
        }
        Assertions.assertThat(this.cdn.peakConcurrentRanges())
            .as("reads open at once across 4 parts")
            .isEqualTo(READS_ACROSS_PARTS);
    }

    @Test
    public void aRefusalKeepsALowerChoice() {
        // given
        ConnectionLimit limit = new ConnectionLimit(DownloadConnections::read);
        limit.lower(16, new IOException("refused"));

        // when
        saveConnections(3);

        // then
        Assertions.assertThat(limit.current()).isEqualTo(3);
    }

    @Test
    public void streamingIgnoresAHigherChoice() throws IOException {
        // given
        saveConnections(16);

        // when
        byte[] written = play();

        // then
        Assertions.assertThat(written).isEqualTo(WEBSITE_BODY);
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE)).hasSize(6);
    }

    @Test
    public void finishesADownloadRefusedWithTooManyRequests() throws IOException {
        assertFinishesWhenRefused("429 Too Many Requests");
    }

    @Test
    public void finishesADownloadRefusedAsUnavailable() throws IOException {
        assertFinishesWhenRefused("503 Service Unavailable");
    }

    @Test
    public void keepsTheDefaultForTheNextPartAfterARefusal() throws IOException {
        // given
        ConnectionLimit limit = new ConnectionLimit(DownloadConnections::read);
        this.cdn.holdRangesUntilOverlap(9, 0);
        this.cdn.refuseRangesAbove(8, "429 Too Many Requests");
        saveConnections(16);
        download(limit);
        int refused = this.cdn.refusedRanges();
        this.cdn.forgetRanges();

        // when
        byte[] written = download(limit);

        // then
        Assertions.assertThat(written).isEqualTo(WEBSITE_BODY);
        Assertions.assertThat(refused).isPositive();
        Assertions.assertThat(this.cdn.refusedRanges()).isEqualTo(refused);
        Assertions.assertThat(this.cdn.rangesOn(WEBSITE_FILE)).hasSize(6);
    }

    @Test
    public void triesTheChoiceAgainAfterAWhile() throws IOException {
        // given
        ConnectionLimit limit = new ConnectionLimit(DownloadConnections::read);
        saveConnections(16);
        limit.lower(16, new IOException("refused"));
        Assertions.assertThat(limit.current()).isEqualTo(8);

        // when
        ShadowSystemClock.advanceBy(Duration.ofMinutes(6));

        // then
        Assertions.assertThat(limit.current()).isEqualTo(16);
    }

    private void assertFinishesWhenRefused(String status) throws IOException {
        // given
        this.cdn.holdRangesUntilOverlap(9, 0);
        this.cdn.refuseRangesAbove(8, status);
        saveConnections(16);

        // when
        byte[] written = download(new ConnectionLimit(DownloadConnections::read));

        // then
        Assertions.assertThat(written).isEqualTo(WEBSITE_BODY);
        Assertions.assertThat(this.cdn.refusedRanges()).isPositive();
    }

    private byte[] play() throws IOException {
        CdnFile file = CdnFile.openPlayedMp4File(this.cdn.url(WEBSITE_FILE), 0, FIXED_COOKIES, null, this.playedBlocks);
        return write(file, file.length - 1);
    }

    private byte[] download(ConnectionLimit limit) throws IOException {
        CdnFile file = CdnFile.openMp4File(this.cdn.url(WEBSITE_FILE), 0, FIXED_COOKIES, null, limit);
        return write(file, file.length - 1);
    }

    private static void saveConnections(int connections) {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSwitches.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(DownloadConnections.KEY, connections)
            .commit();
    }

    private void assertReadFailureOmitsTheSignature(String path, String message) {
        String signedUrl = this.cdn.url(path + "?sign=" + SIGNATURE);
        Thread.currentThread().interrupt();
        Throwable failure;
        try {
            failure = Assertions.catchThrowable(() -> CdnFile.open(signedUrl, 0, FIXED_COOKIES, null));
        } finally {
            Thread.interrupted();
        }
        Assertions.assertThat(failure).isInstanceOf(IOException.class);
        Assertions.assertThat(ShadowLog.getLogs())
            .anyMatch((entry) -> entry.throwable != null && message.equals(entry.throwable.getMessage()));
        PrivateLogs.assertLogOmits(SIGNATURE);
    }

    private static byte[] write(CdnFile file, long end) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        file.write(out, end);
        return out.toByteArray();
    }

}
