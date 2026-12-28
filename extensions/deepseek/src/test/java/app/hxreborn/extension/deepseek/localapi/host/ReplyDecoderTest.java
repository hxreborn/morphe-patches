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

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

public final class ReplyDecoderTest {

    private static final String SNAPSHOT = "{\"v\":{\"response\":{\"status\":\"WIP\",\"quasi_status\":\"WIP\","
            + "\"accumulated_token_usage\":0,\"fragments\":[{\"id\":1,\"type\":\"RESPONSE\",\"content\":\"A\"}]}}}";

    private static final String EMPTY_SNAPSHOT = "{\"v\":{\"response\":{\"status\":\"WIP\",\"fragments\":[]}}}";

    private static final String THINK_THEN_ANSWER = "{\"v\":{\"response\":{\"status\":\"WIP\",\"fragments\":["
            + "{\"type\":\"THINK\",\"content\":\"t\"},{\"type\":\"RESPONSE\",\"content\":\"a\"}]}}}";

    private static final String FINISHED = "{\"p\":\"response/status\",\"o\":\"SET\",\"v\":\"FINISHED\"}";

    private static final String MUTED = "{\"mute\":{\"mute_until\":1,\"msg\":\"Muted for a while\"}}";

    private final RecordingSink sink = new RecordingSink();

    private final ReplyDecoder decoder = new ReplyDecoder(this.sink, "default");

    @Test
    public void finishesWithStopAtFinalStatus() {
        deltas(SNAPSHOT);
        this.sink.assertRunning();

        deltas(FINISHED);

        this.sink.assertFinished(FinishReason.STOP);
        Assert.assertTrue(this.decoder.isDone());
    }

    @Test
    public void closeBeforeFinalStatusFails() {
        deltas(SNAPSHOT);

        this.decoder.event("close", "{\"click_behavior\":\"none\"}");

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void finishedQuasiStatusAloneDoesNotFinish() {
        deltas(SNAPSHOT, "{\"p\":\"response/quasi_status\",\"o\":\"SET\",\"v\":\"FINISHED\"}");
        this.sink.assertRunning();

        this.decoder.end();

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void filteredQuasiStatusFinishesAtClose() {
        deltas(SNAPSHOT, "{\"p\":\"response/quasi_status\",\"o\":\"SET\",\"v\":\"CONTENT_FILTER\"}");
        this.sink.assertRunning();

        this.decoder.event("close", "{}");

        this.sink.assertFinished(FinishReason.CONTENT_FILTER);
    }

    @Test
    public void keepsReadingAfterFinishEventWhileReplyIsRunning() {
        deltas(SNAPSHOT);

        this.decoder.event("finish", "{}");

        this.sink.assertRunning();
        deltas("{\"p\":\"response/fragments/-1/content\",\"o\":\"APPEND\",\"v\":\"B\"}");
        this.sink.assertDeltas("text:A", "text:B");
    }

    @Test
    public void makesOneTerminalCallWhenEventsFollowTheEnd() {
        deltas(SNAPSHOT, FINISHED);
        this.decoder.event("close", "{}");

        deltas("{\"p\":\"response/fragments/-1/content\",\"o\":\"APPEND\",\"v\":\"late\"}", "{broken");
        this.decoder.event("hint", "{\"type\":\"error\",\"content\":\"late\"}");
        this.decoder.end();
        this.decoder.end();

        this.sink.assertFinished(FinishReason.STOP);
        this.sink.assertDeltas("text:A");
    }

    @Test
    public void makesOneTerminalCallWhenStreamEndsAfterFailure() {
        this.decoder.event("hint", "{\"type\":\"error\",\"content\":\"No\"}");

        this.decoder.end();

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void keepsTipOutOfAnswer() {
        deltas(SNAPSHOT, "{\"p\":\"response/fragments\",\"o\":\"APPEND\","
                + "\"v\":[{\"type\":\"TIP\",\"content\":\"tip text\"}]}");

        this.sink.assertDeltas("text:A");
    }

    @Test
    public void keepsToolPageOutOfAnswer() {
        deltas(SNAPSHOT,
                "{\"p\":\"response/fragments\",\"o\":\"APPEND\","
                        + "\"v\":[{\"type\":\"TOOL_OPEN\",\"content\":\"page\"}]}",
                "{\"p\":\"response/fragments/-1/content\",\"v\":\"more\"}");

        this.sink.assertDeltas("text:A");
    }

    @Test
    public void keepsUnknownFragmentOutOfAnswer() {
        deltas(SNAPSHOT, "{\"p\":\"response/fragments\",\"o\":\"APPEND\","
                + "\"v\":[{\"type\":\"HOLOGRAM\",\"content\":\"x\"},{\"content\":\"y\"},7]}");

        this.sink.assertDeltas("text:A");
    }

    @Test
    public void bareValueAfterStatusSetsStatusAgain() {
        deltas(SNAPSHOT, "{\"p\":\"response/status\",\"o\":\"SET\",\"v\":\"CHECKING\"}", "{\"v\":\"INCOMPLETE\"}");

        this.sink.assertDeltas("text:A");
        this.sink.assertFinished(FinishReason.LENGTH);
    }

    @Test
    public void bareValueAfterSetReplacesContent() {
        deltas(SNAPSHOT, "{\"p\":\"response/fragments/-1/content\",\"o\":\"SET\",\"v\":\"AB\"}", "{\"v\":\"ABC\"}");

        this.sink.assertDeltas("text:A", "text:B", "text:C");
    }

    @Test
    public void settingEqualContentSendsNothing() {
        deltas(SNAPSHOT, "{\"p\":\"response/fragments/-1/content\",\"o\":\"SET\",\"v\":\"A\"}");

        this.sink.assertDeltas("text:A");
    }

    @Test
    public void settingDifferentContentStopsFragmentAndFinishesAsFiltered() {
        deltas(SNAPSHOT, "{\"p\":\"response/fragments/-1/content\",\"o\":\"SET\",\"v\":\"Sorry\"}",
                "{\"o\":\"APPEND\",\"v\":\", no\"}", FINISHED);
        this.decoder.end();

        this.sink.assertDeltas("text:A");
        this.sink.assertFinished(FinishReason.CONTENT_FILTER);
    }

    @Test
    public void batchAppliesRelativePathsWithInheritedValues() {
        deltas(SNAPSHOT,
                "{\"p\":\"response\",\"o\":\"BATCH\",\"v\":["
                        + "{\"p\":\"fragments/-1/content\",\"o\":\"APPEND\",\"v\":\"B\"},{\"v\":\"C\"},"
                        + "{\"p\":\"status\",\"o\":\"SET\",\"v\":\"FINISHED\"}]}");
        this.decoder.end();

        this.sink.assertDeltas("text:A", "text:B", "text:C");
        this.sink.assertFinished(FinishReason.STOP);
    }

    @Test
    public void batchStartsWithSetInsteadOfOuterOperation() {
        deltas(SNAPSHOT, "{\"p\":\"response/fragments/-1/content\",\"o\":\"APPEND\",\"v\":\"B\"}",
                "{\"p\":\"response\",\"o\":\"BATCH\",\"v\":[{\"p\":\"status\",\"v\":\"FINISHED\"}]}");
        this.decoder.end();

        this.sink.assertFinished(FinishReason.STOP);
    }

    @Test
    public void bareValueAfterBatchIsAnotherBatch() {
        deltas(SNAPSHOT, "{\"p\":\"response\",\"o\":\"BATCH\",\"v\":[{\"p\":\"quasi_status\",\"v\":\"FINISHED\"}]}",
                "{\"v\":[{\"p\":\"status\",\"v\":\"FINISHED\"}]}");
        this.decoder.end();

        this.sink.assertFinished(FinishReason.STOP);
    }

    @Test
    public void indexZeroAndMinusOneChooseTheirFragments() {
        deltas(THINK_THEN_ANSWER, "{\"p\":\"response/fragments/0/content\",\"o\":\"APPEND\",\"v\":\"0\"}",
                "{\"p\":\"response/fragments/-1/content\",\"v\":\"1\"}");

        this.sink.assertDeltas("reasoning:t", "text:a", "reasoning:0", "text:1");
    }

    @Test
    public void missingFragmentIsIgnored() {
        deltas(SNAPSHOT, "{\"p\":\"response/fragments/5/content\",\"o\":\"APPEND\",\"v\":\"x\"}",
                "{\"p\":\"response/fragments/-2/content\",\"v\":\"x\"}",
                "{\"p\":\"response/fragments/last/content\",\"v\":\"x\"}");

        this.sink.assertDeltas("text:A");
        this.sink.assertRunning();
    }

    @Test
    public void replacedListMatchesFragmentsByIdNotPosition() {
        deltas("{\"v\":{\"response\":{\"status\":\"WIP\",\"fragments\":["
                + "{\"id\":7,\"type\":\"THINK\",\"content\":\"t\"}]}}}",
                "{\"p\":\"response/fragments\",\"v\":[{\"id\":6,\"type\":\"SEARCH\"},"
                        + "{\"id\":7,\"type\":\"THINK\",\"content\":\"tu\"},"
                        + "{\"id\":8,\"type\":\"THINK\",\"content\":\"v\"},"
                        + "{\"id\":9,\"type\":\"RESPONSE\",\"content\":\"a\"}]}");

        this.sink.assertDeltas("reasoning:t", "reasoning:u", "reasoning:v", "text:a");
        this.sink.assertRunning();
    }

    @Test
    public void replacedListWithLongerAnswerSendsOnlyAddition() {
        deltas(THINK_THEN_ANSWER, "{\"p\":\"response/fragments\",\"o\":\"SET\",\"v\":["
                + "{\"type\":\"THINK\",\"content\":\"t\"},{\"type\":\"RESPONSE\",\"content\":\"abc\"}]}");

        this.sink.assertDeltas("reasoning:t", "text:a", "text:bc");
    }

    @Test
    public void replacedListWithoutSentAnswerFinishesAsFiltered() {
        deltas(THINK_THEN_ANSWER, "{\"p\":\"response/fragments\",\"o\":\"SET\",\"v\":["
                + "{\"type\":\"RESPONSE\",\"content\":\"other\"}]}", FINISHED);
        this.decoder.end();

        this.sink.assertDeltas("reasoning:t", "text:a");
        this.sink.assertFinished(FinishReason.CONTENT_FILTER);
    }

    @Test
    public void filterOnlyInQuasiStatusFinishesAsFiltered() {
        deltas(SNAPSHOT, "{\"p\":\"response/quasi_status\",\"o\":\"SET\",\"v\":\"CONTENT_FILTER\"}");
        this.decoder.end();

        this.sink.assertFinished(FinishReason.CONTENT_FILTER);
    }

    @Test
    public void filterInStatusFinishesAsFiltered() {
        deltas(SNAPSHOT, "{\"p\":\"response/status\",\"o\":\"SET\",\"v\":\"CONTENT_FILTER\"}");
        this.decoder.end();

        this.sink.assertFinished(FinishReason.CONTENT_FILTER);
    }

    @Test
    public void templateFragmentFinishesAsFilteredWithoutItsText() {
        deltas(SNAPSHOT, "{\"p\":\"response/fragments\",\"o\":\"APPEND\","
                + "\"v\":[{\"type\":\"TEMPLATE_RESPONSE\",\"content\":\"Sorry\"}]}", FINISHED);
        this.decoder.end();

        this.sink.assertDeltas("text:A");
        this.sink.assertFinished(FinishReason.CONTENT_FILTER);
    }

    @Test
    public void endWhileRunningFails() {
        deltas(SNAPSHOT);
        this.decoder.end();

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void endWhileCheckingFails() {
        deltas(SNAPSHOT, "{\"p\":\"response/status\",\"o\":\"SET\",\"v\":\"CHECKING\"}");
        this.decoder.end();

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void endWithUnknownStatusFails() {
        deltas(SNAPSHOT, "{\"p\":\"response/status\",\"o\":\"SET\",\"v\":\"PAUSED\"}");
        this.decoder.end();

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void endBeforeSnapshotFails() {
        this.decoder.event("ready", "{\"response_message_id\":2}");
        this.decoder.end();

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void interruptedReplyFails() {
        deltas(SNAPSHOT, "{\"p\":\"response/status\",\"o\":\"SET\",\"v\":\"INTERRUPTED\"}");
        this.decoder.end();

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void readyEventGivesResponseMessageId() {
        Assert.assertEquals(ReplyDecoder.NO_MESSAGE_ID, this.decoder.responseMessageId());

        this.decoder.event("ready", "{\"request_message_id\":1,\"response_message_id\":2}");

        Assert.assertEquals(2, this.decoder.responseMessageId());
    }

    @Test
    public void readyEventWithoutIdLeavesItUnknown() {
        this.decoder.event("ready", "{\"response_message_id\":null}");

        Assert.assertEquals(ReplyDecoder.NO_MESSAGE_ID, this.decoder.responseMessageId());
    }

    @Test
    public void nestedHintFailsWithoutServerText() {
        this.decoder.event("hint", "{\"hint\":{\"type\":\"error\",\"content\":\"Try again later\"}}");

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
        Assert.assertEquals("DeepSeek did not complete the reply", this.sink.failure.getMessage());
    }

    @Test
    public void flatHintNamingRateLimitIsRateLimited() {
        this.decoder.event("hint",
                "{\"type\":\"error\",\"content\":\"Slow down\",\"finish_reason\":\"rate_limit_reached\"}");

        this.sink.assertFailed(FailureKind.RATE_LIMITED);
    }

    @Test
    public void hintWithoutTypeIsError() {
        this.decoder.event("hint", "{\"content\":\"Failed\"}");

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void hintOfOtherTypeIsIgnored() {
        this.decoder.event("hint", "{\"type\":\"info\",\"content\":\"Note\"}");

        this.sink.assertRunning();
    }

    @Test
    public void hintAboutRunningReplyIsBusy() {
        this.decoder.event("hint", "{\"type\":\"error\",\"content\":\"有消息正在生成，请稍后\"}");

        this.sink.assertFailed(FailureKind.UPSTREAM_BUSY);
    }

    @Test
    public void errorToastFails() {
        this.decoder.event("toast", "{\"type\":\"error\",\"content\":\"A message is being generated\"}");

        this.sink.assertFailed(FailureKind.UPSTREAM_BUSY);
    }

    @Test
    public void successToastIsIgnored() {
        this.decoder.event("toast", "{\"type\":\"success\",\"content\":\"Done\"}");

        this.sink.assertRunning();
    }

    @Test
    public void muteWithoutAnswerIsRateLimited() {
        this.decoder.event("update_chat_status", MUTED);
        this.sink.assertRunning();

        this.decoder.end();

        this.sink.assertFailed(FailureKind.RATE_LIMITED);
        Assert.assertEquals("DeepSeek limits this account at the moment", this.sink.failure.getMessage());
    }

    @Test
    public void muteAfterAnswerDoesNotFailIt() {
        deltas(SNAPSHOT, FINISHED);
        this.decoder.event("update_chat_status", MUTED);
        this.decoder.end();

        this.sink.assertFinished(FinishReason.STOP);
    }

    @Test
    public void exhaustedQuotaOfUsedModelIsRateLimited() {
        deltas(EMPTY_SNAPSHOT);
        this.decoder.event("update_chat_status", "{\"mute\":null,\"quotas\":["
                + "{\"model_type\":\"default\",\"is_exhausted\":true,\"msg\":\"Limit reached\"}]}");
        this.decoder.end();

        this.sink.assertFailed(FailureKind.RATE_LIMITED);
    }

    @Test
    public void exhaustedQuotaOfOtherModelIsNoLimit() {
        deltas(EMPTY_SNAPSHOT);
        this.decoder.event("update_chat_status", "{\"quotas\":[{\"model_type\":\"expert\",\"is_exhausted\":true},"
                + "{\"model_type\":\"default\",\"is_exhausted\":false}]}");
        this.decoder.end();

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void otherNamedEventsAreIgnored() {
        for (String name : new String[] { "title", "update_session", "auto_tts_capability", "check_client_update",
                "update_file", "update_parent_message", "brand_new" }) {
            this.decoder.event(name, "{\"v\":\"x\",\"content\":\"x\",\"type\":\"error\"}");
        }
        this.decoder.event("ready", "{broken");

        this.sink.assertRunning();
        this.sink.assertDeltas();
    }

    @Test
    public void brokenJsonFailsWithoutRepeatingData() {
        deltas(SNAPSHOT, "{\"v\":\"private words");

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
        Assert.assertFalse(this.sink.failure.getMessage().contains("private"));
        Assert.assertNull(this.sink.failure.getCause());
    }

    @Test
    public void unnamedNonObjectFails() {
        deltas("[1]");

        this.sink.assertFailed(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void emptyDataIsIgnored() {
        deltas("", SNAPSHOT);

        this.sink.assertRunning();
        this.sink.assertDeltas("text:A");
    }

    @Test
    public void quotesLineBreaksAndEmojiStayIntact() {
        deltas(EMPTY_SNAPSHOT, "{\"p\":\"response/fragments\",\"o\":\"APPEND\","
                + "\"v\":[{\"type\":\"RESPONSE\",\"content\":\"\\\"a\\\"\\n\\\\ \\ud83d\\ude00\"}]}");

        this.sink.assertDeltas("text:\"a\"\n\\ \ud83d\ude00");
    }

    @Test
    public void unreadablePatchesAreIgnored() {
        deltas(SNAPSHOT, "{}", "{\"p\":\"response/status\",\"o\":\"MOVE\",\"v\":\"FINISHED\"}",
                "{\"p\":\"response\",\"o\":\"BATCH\",\"v\":\"text\"}",
                "{\"p\":\"response/fragments/-1/content\",\"o\":\"APPEND\",\"v\":null}",
                "{\"p\":\"\",\"o\":\"SET\",\"v\":\"text\"}", "{\"p\":\"other/status\",\"v\":\"FINISHED\"}");

        this.sink.assertRunning();
        this.sink.assertDeltas("text:A");
    }

    @Test
    public void accumulatedTokensAreNotTotal() {
        deltas(SNAPSHOT, "{\"p\":\"response/accumulated_token_usage\",\"o\":\"SET\",\"v\":123}", FINISHED);

        Assert.assertEquals(ChatUsage.UNKNOWN, this.sink.finish.usage.totalTokens);
        Assert.assertEquals(ChatUsage.UNKNOWN, this.sink.finish.usage.promptTokens);
        Assert.assertEquals(ChatUsage.UNKNOWN, this.sink.finish.usage.completionTokens);
    }

    private void deltas(String... events) {
        for (String event : events) {
            this.decoder.event(null, event);
        }
    }

}
