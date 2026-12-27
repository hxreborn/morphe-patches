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
package app.hxreborn.extension.deepseek.localapi.host;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

public final class EventStreamReaderTest {

    @Test
    public void nameAppliesToNextDataLineOnly() throws IOException {
        assertEvents("event: ready\ndata: {\"a\":1}\n\ndata: one\ndata: two\n", "ready|{\"a\":1}", "null|one",
                "null|two");
    }

    @Test
    public void carriageReturnsBlankLinesAndCommentsAreSkipped() throws IOException {
        assertEvents(": keep-alive\r\n\r\nevent: close\r\n\r\n: again\r\ndata: x\r\nid: 5\r\n", "close|x");
    }

    @Test
    public void onlyOneLeadingSpaceIsStripped() throws IOException {
        assertEvents("data:x\ndata:  y \ndata:\n", "null|x", "null| y ", "null|");
    }

    @Test
    public void emptyNameCountsAsUnnamed() throws IOException {
        assertEvents("event:\ndata: x\n", "null|x");
    }

    @Test
    public void lastLineNeedsNoLineBreak() throws IOException {
        assertEvents("data: x\ndata: end", "null|x", "null|end");
    }

    @Test
    public void emptyStreamHasNoEvents() throws IOException {
        assertEvents("");
    }

    @Test
    public void charactersSplitAcrossReadsStayWhole() throws IOException {
        Assert.assertEquals(Arrays.asList("null|我\ud83d\ude00é"), read(new OneByteStream("data: 我\ud83d\ude00é\r\n")));
    }

    @Test
    public void lineAtLimitIsRead() throws IOException {
        List<String> events = read(new ByteArrayInputStream(line(EventStreamReader.MAX_LINE_BYTES)));

        Assert.assertEquals(1, events.size());
        Assert.assertEquals(EventStreamReader.MAX_LINE_BYTES - "data:".length(),
                events.get(0).length() - "null|".length());
    }

    @Test
    public void lineAboveLimitFails() {
        InputStream input = new ByteArrayInputStream(line(EventStreamReader.MAX_LINE_BYTES + 1));

        Assert.assertThrows(IOException.class, () -> read(input));
    }

    private static byte[] line(int length) {
        byte[] line = new byte[length + 1];
        Arrays.fill(line, (byte) 'x');
        byte[] field = "data:".getBytes(StandardCharsets.UTF_8);
        System.arraycopy(field, 0, line, 0, field.length);
        line[length] = '\n';
        return line;
    }

    private static void assertEvents(String stream, String... expected) throws IOException {
        Assert.assertEquals(Arrays.asList(expected),
                read(new ByteArrayInputStream(stream.getBytes(StandardCharsets.UTF_8))));
    }

    private static List<String> read(InputStream input) throws IOException {
        List<String> events = new ArrayList<>();
        new EventStreamReader(input, (name, data) -> events.add(name + "|" + data)).readToEnd();
        return events;
    }

}
