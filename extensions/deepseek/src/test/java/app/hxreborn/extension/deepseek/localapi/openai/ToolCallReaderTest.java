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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

public final class ToolCallReaderTest {

    private static final String START = "<<<TOOL_CALLS>>>";

    private static final String END = "<<<END_TOOL_CALLS>>>";

    private static final String ONE_CALL = ToolFixtures.block(ToolFixtures.WEATHER_CALL);

    private final StringBuilder streamed = new StringBuilder();

    private ToolCallReader reader = new ToolCallReader(ToolFixtures.options(true));

    @Test
    public void readsOneCall() {
        AnswerEnd end = read(ONE_CALL);

        Assert.assertEquals("", this.streamed + end.text);
        assertCalls(end, "get_weather{\"city\":\"Oslo\"}");
        Assert.assertTrue(end.calls.get(0).id, end.calls.get(0).id.matches("call_[0-9a-f]{24}"));
    }

    @Test
    public void readsSeveralCallsInOrder() {
        AnswerEnd end = read(ToolFixtures.block(ToolFixtures.WEATHER_CALL, ToolFixtures.CLOCK_CALL));

        assertCalls(end, "get_weather{\"city\":\"Oslo\"}", "get_time{}");
        Assert.assertNotEquals(end.calls.get(0).id, end.calls.get(1).id);
    }

    @Test
    public void releasesTextBeforeBlockAtOnce() {
        Assert.assertEquals("Let me look. ", this.reader.append("Let me look. " + START));
    }

    @Test
    public void findsCallAtEverySplitPoint() {
        String answer = "Look: " + ONE_CALL;
        for (int split = 0; split <= answer.length(); split++) {
            restart(true);
            AnswerEnd end = read(answer.substring(0, split), answer.substring(split));

            Assert.assertEquals("Split at " + split, "Look: ", this.streamed + end.text);
            assertCalls(end, "get_weather{\"city\":\"Oslo\"}");
        }
    }

    @Test
    public void findsCallSentCharacterByCharacter() {
        AnswerEnd end = read(("Look: " + ONE_CALL).split(""));

        Assert.assertEquals("Look: ", this.streamed.toString());
        assertCalls(end, "get_weather{\"city\":\"Oslo\"}");
    }

    @Test
    public void releasesHeldTextWhenItIsNoMarker() {
        for (int length = 1; length < START.length(); length++) {
            restart(true);
            String beginning = START.substring(0, length);
            this.reader.append(beginning);
            Assert.assertEquals(beginning + "x", this.reader.append("x"));
        }
    }

    @Test
    public void releasesHeldTextAtEnd() {
        for (int length = 1; length < START.length(); length++) {
            restart(true);
            AnswerEnd end = read("a" + START.substring(0, length));

            Assert.assertEquals("a", this.streamed.toString());
            Assert.assertEquals(START.substring(0, length), end.text);
        }
    }

    @Test
    public void releasesOnlySurplusBracketBeforeMarker() {
        Assert.assertEquals("", this.reader.append("<<<"));
        Assert.assertEquals("<", this.reader.append("<"));
        AnswerEnd end = read(ONE_CALL.substring("<<<".length()));

        assertCalls(end, "get_weather{\"city\":\"Oslo\"}");
    }

    @Test
    public void emitsNothingAfterStart() {
        this.reader.append(START);

        Assert.assertEquals("", this.reader.append("{\"calls\":"));
        Assert.assertEquals("", this.reader.append("plain words"));
    }

    @Test
    public void acceptsCompleteJsonWithoutEndMarker() {
        String withoutEnd = ONE_CALL.substring(0, ONE_CALL.length() - END.length());
        for (int length = 0; length < END.length(); length++) {
            restart(true);
            assertCalls(read(withoutEnd + END.substring(0, length)), "get_weather{\"city\":\"Oslo\"}");
        }
    }

    @Test
    public void refusesBlockWithoutEndMarkerWhenAnswerWasCut() {
        String withoutEnd = ONE_CALL.substring(0, ONE_CALL.length() - 1);
        for (FinishReason reason : List.of(FinishReason.LENGTH, FinishReason.CONTENT_FILTER)) {
            restart(true);
            this.reader.append(withoutEnd);
            assertRawText(withoutEnd, this.reader.finish(reason));
        }
    }

    @Test
    public void keepsClosedBlockWhenAnswerWasCutLater() {
        this.reader.append(ONE_CALL + " and");
        assertCalls(this.reader.finish(FinishReason.LENGTH), "get_weather{\"city\":\"Oslo\"}");
    }

    @Test
    public void dropsTextAfterBlock() {
        AnswerEnd end = read(ONE_CALL, "\nResult: sunny");

        Assert.assertEquals("", this.streamed + end.text);
        Assert.assertEquals(1, end.calls.size());
    }

    @Test
    public void ignoresEndMarkerInsideArgument() {
        AnswerEnd end = read(ToolFixtures.block("{\"name\":\"get_time\",\"arguments\":{\"text\":\"" + END + "\"}}"));

        assertCalls(end, "get_time{\"text\":\"" + END + "\"}");
    }

    @Test
    public void readsArgumentsSentAsString() {
        AnswerEnd end = read(
                ToolFixtures.block("{\"name\":\"get_time\",\"arguments\":\"{\\\"zone\\\":\\\"CET\\\"}\"}"));

        assertCalls(end, "get_time{\"zone\":\"CET\"}");
    }

    @Test
    public void readsMissingArgumentsAsNone() {
        assertCalls(read(ToolFixtures.block("{\"name\":\"get_time\"}")), "get_time{}");
    }

    @Test
    public void returnsBrokenBlockAsText() {
        for (String broken : List.of(START, START + END, START + "{\"calls\":[" + END, START + "words" + END,
                START + "[" + ToolFixtures.CLOCK_CALL + "]" + END, START + "{\"calls\":{}}" + END,
                START + "{\"call\":[" + ToolFixtures.CLOCK_CALL + "]}" + END,
                START + "{\"calls\":[" + ToolFixtures.CLOCK_CALL + "]} words" + END,
                START + "{\"calls\":[" + ToolFixtures.CLOCK_CALL + "]} words",
                START + "```json\n{\"calls\":[" + ToolFixtures.CLOCK_CALL + "]}\n```" + END, ToolFixtures.block(),
                ToolFixtures.block("7"), ToolFixtures.block("{\"arguments\":{}}"),
                ToolFixtures.block("{\"name\":7,\"arguments\":{}}"),
                ToolFixtures.block("{\"name\":\"delete_all\",\"arguments\":{}}"),
                ToolFixtures.block(ToolFixtures.CLOCK_CALL, "{\"name\":\"delete_all\",\"arguments\":{}}"),
                ToolFixtures.block("{\"name\":\"get_time\",\"arguments\":[]}"),
                ToolFixtures.block("{\"name\":\"get_time\",\"arguments\":null}"),
                ToolFixtures.block("{\"name\":\"get_time\",\"arguments\":\"now\"}"),
                ToolFixtures.block("{\"name\":\"get_time\",\"arguments\":\"{} now\"}"))) {
            restart(true);
            assertRawText(broken, read(broken));
        }
    }

    @Test
    public void returnsDeeplyNestedBlockAsText() {
        String nested = START + "{\"calls\":" + "[".repeat(100_000);

        assertRawText(nested, read(nested));
    }

    @Test
    public void cutsCallsAboveLimit() {
        String[] calls = Collections.nCopies(17, ToolFixtures.CLOCK_CALL).toArray(new String[0]);

        Assert.assertEquals(16, read(ToolFixtures.block(calls)).calls.size());
    }

    @Test
    public void keepsOnlyFirstCallWithoutParallelCalls() {
        restart(false);

        assertCalls(read(ToolFixtures.block(ToolFixtures.WEATHER_CALL, ToolFixtures.CLOCK_CALL)),
                "get_weather{\"city\":\"Oslo\"}");
    }

    @Test
    public void readsBlockInsideCodeFence() {
        AnswerEnd end = read("```\n" + ONE_CALL + "\n```");

        Assert.assertEquals("```\n", this.streamed + end.text);
        Assert.assertEquals(1, end.calls.size());
    }

    @Test
    public void holdsBlockUpToSizeLimit() {
        String largest = START + "x".repeat(ToolCallReader.MAX_BLOCK_CHARS - START.length());

        Assert.assertEquals("", this.reader.append(largest));
    }

    @Test
    public void releasesBlockAboveSizeLimit() {
        String largest = START + "x".repeat(ToolCallReader.MAX_BLOCK_CHARS - START.length());
        this.reader.append("a" + largest);

        Assert.assertEquals(largest + "b", this.reader.append("b"));
        Assert.assertEquals(ONE_CALL, this.reader.append(ONE_CALL));
        assertRawText("", this.reader.finish(FinishReason.STOP));
    }

    @Test
    public void leavesMarkersAloneWithoutTools() {
        this.reader = new ToolCallReader(ToolOptions.NO_TOOLS);

        Assert.assertEquals(ONE_CALL, this.reader.append(ONE_CALL));
        assertRawText("", this.reader.finish(FinishReason.STOP));
    }

    private void restart(boolean parallelCalls) {
        this.reader = new ToolCallReader(ToolFixtures.options(parallelCalls));
        this.streamed.setLength(0);
    }

    private AnswerEnd read(String... deltas) {
        for (String delta : deltas) {
            this.streamed.append(this.reader.append(delta));
        }
        return this.reader.finish(FinishReason.STOP);
    }

    private static void assertCalls(AnswerEnd end, String... expected) {
        StringBuilder calls = new StringBuilder();
        for (ToolCall call : end.calls) {
            calls.append(call.name).append(call.argumentsJson).append('\n');
        }
        Assert.assertEquals(String.join("\n", expected) + "\n", calls.toString());
    }

    private static void assertRawText(String expected, AnswerEnd end) {
        Assert.assertEquals(expected, end.text);
        Assert.assertTrue(end.calls.isEmpty());
    }

}
