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
import java.nio.charset.StandardCharsets;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

public final class CapturedReplyTest {

    private final RecordingSink sink = new RecordingSink();

    private final ReplyDecoder decoder = new ReplyDecoder(this.sink, "default");

    @Test
    public void plainReplyFinishesWithTextAndUsage() throws IOException {
        read(CapturedStreams.PLAIN);

        this.sink.assertDeltas("text:p", "text:ong");
        this.sink.assertFinished(FinishReason.STOP);
        Assert.assertEquals(2, this.decoder.responseMessageId());
        assertUsage(67, 2, 69);
    }

    @Test
    public void thinkingReplySendsReasoningOnce() throws IOException {
        read(CapturedStreams.THINKING);

        Assert.assertEquals("We need answer only number. 17*23 = 391. Need only number. \n", joined("reasoning:"));
        Assert.assertEquals("391", joined("text:"));
        this.sink.assertFinished(FinishReason.STOP);
        assertUsage(73, 21, 94);
    }

    @Test
    public void dseekThinkingReplySendsReasoningOnce() throws IOException {
        read(CapturedStreams.DSEEK_THINKING);

        Assert.assertEquals("We need answer number only. 17*23=391. Final just 391.", joined("reasoning:"));
        Assert.assertEquals("391", joined("text:"));
        this.sink.assertFinished(FinishReason.STOP);
        assertUsage(73, 20, 93);
    }

    @Test
    public void incompleteReplyFinishesWithLength() throws IOException {
        read(CapturedStreams.STOPPED);

        Assert.assertEquals("Tides are the regular rise and fall of sea levels caused primarily by the gravitational "
                + "pull of the Moon and, to a lesser extent, the Sun. As the Earth rotates, the Moon's grav"
                + "ity pulls on the ocean water", joined("text:"));
        this.sink.assertFinished(FinishReason.LENGTH);
        assertUsage(67, 44, 111);
    }

    @Test
    public void interruptedStreamFailsAfterItsText() throws IOException {
        read(CapturedStreams.INTERRUPTED);

        Assert.assertEquals("Tides are the periodic rise and fall of sea levels caused primarily by the gravitational"
                + " pull of the Moon and, to a lesser extent, the Sun, combined with Earth's rotation. The "
                + "Moon's gravity creates", joined("text:"));
        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    private void read(String stream) throws IOException {
        new EventStreamReader(new ByteArrayInputStream(stream.getBytes(StandardCharsets.UTF_8)), this.decoder)
            .readToEnd();
        this.decoder.end();
    }

    private String joined(String channel) {
        StringBuilder text = new StringBuilder();
        for (String delta : this.sink.deltas) {
            if (delta.startsWith(channel)) {
                text.append(delta, channel.length(), delta.length());
            }
        }
        return text.toString();
    }

    private void assertUsage(int prompt, int completion, int total) {
        ChatUsage usage = this.sink.finish.usage;
        Assert.assertEquals(prompt, usage.promptTokens);
        Assert.assertEquals(completion, usage.completionTokens);
        Assert.assertEquals(total, usage.totalTokens);
    }

}
