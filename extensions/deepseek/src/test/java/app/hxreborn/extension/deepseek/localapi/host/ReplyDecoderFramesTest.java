/*
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from lllucccian/Deekseep:
 * https://github.com/lllucccian/Deekseep/commit/f6bf301f90942f982ebcd320fe562eb3fb7e8ff9
 * Commit f6bf301f90942f982ebcd320fe562eb3fb7e8ff9 (2026-08-11),
 * module/tests/com/dsmod/probe/NativeApiPatchDecoderRegressionTest.java
 * Changed for this project in 2026.
 */
package app.hxreborn.extension.deepseek.localapi.host;

import org.junit.Test;

public final class ReplyDecoderFramesTest {

    private final RecordingSink sink = new RecordingSink();

    private final ReplyDecoder decoder = new ReplyDecoder(this.sink, "default");

    @Test
    public void separatesThinkingAndAnswerAcrossBareDeltas() {
        this.decoder.event(null,
                "{\"v\":{\"response\":{\"fragments\":[{\"id\":2,\"type\":\"THINK\",\"content\":\"我们\"}]}}}");
        this.decoder.event(null, "{\"p\":\"response/fragments/-1/content\",\"o\":\"APPEND\",\"v\":\"先分析\"}");
        this.decoder.event(null, "{\"v\":\"过程\"}");
        this.decoder.event(null, "{\"p\":\"response/fragments\",\"o\":\"APPEND\","
                + "\"v\":[{\"id\":3,\"type\":\"RESPONSE\",\"content\":\"F\"}]}");
        this.decoder.event(null, "{\"p\":\"response/fragments/-1/content\",\"v\":\"INAL\"}");
        this.decoder.event(null, "{\"v\":\"_ONLY\"}");

        this.sink.assertDeltas("reasoning:我们", "reasoning:先分析", "reasoning:过程", "text:F", "text:INAL", "text:_ONLY");
    }

    @Test
    public void sendsNothingForEmptyAnswerSnapshot() {
        this.decoder.event(null, "{\"v\":{\"response\":{\"fragments\":[{\"type\":\"RESPONSE\",\"content\":\"\"}]}}}");
        this.sink.assertDeltas();

        this.decoder.event(null, "{\"p\":\"response/fragments/-1/content\",\"o\":\"APPEND\",\"v\":\"HELLO\"}");
        this.decoder.event(null, "{\"v\":\"_WORLD\"}");

        this.sink.assertDeltas("text:HELLO", "text:_WORLD");
    }

}
