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
package app.hxreborn.extension.outlook.summarize.chat;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ReplyAssemblerTest {

    private static final int WHITESPACE_DELTAS = 200_000;

    private static final long WHITESPACE_TIMEOUT_MS = 10_000;

    private static final int ADJACENT_THINK_PAIRS = 100_000;

    private static final String EMOJI = "\uD83D\uDE00";

    private static final long THINK_PAIRS_TIMEOUT_MS = 10_000;

    @Test
    public void everyThinkBlockIsMovedToThinking() throws JSONException {
        // given
        ReplyAssembler assembler = new ReplyAssembler(null);

        // when
        assembler.add(content("<think>a</think><think>b</think>answer"));
        ChatReply reply = assembler.reply();

        // then
        assertEquals("answer", reply.text);
        assertEquals("ab", reply.thinking);
    }

    @Test
    public void thinkBlockAfterAPreambleIsMovedToThinking() throws JSONException {
        // given
        ReplyAssembler assembler = new ReplyAssembler(null);

        // when
        assembler.add(content("Sure.<think>hidden plan</think> Here it is."));
        ChatReply reply = assembler.reply();

        // then
        assertEquals("Sure. Here it is.", reply.text);
        assertEquals("hidden plan", reply.thinking);
    }

    @Test
    public void thinkBlockSplitAcrossDeltasInsideTheAnswerIsMoved() throws JSONException {
        // given
        RecordingProgress progress = new RecordingProgress();
        ReplyAssembler assembler = new ReplyAssembler(progress);

        // when
        for (String delta : new String[] { "Hi <th", "ink>pla", "n</thi", "nk> there<", "think>more</think>." }) {
            assembler.add(content(delta));
        }
        ChatReply reply = assembler.reply();

        // then
        assertEquals("Hi  there.", reply.text);
        assertEquals("planmore", reply.thinking);
        assertFalse(progress.answer.toString().contains("plan"));
        assertFalse(progress.answer.toString().contains("<"));
        assertEquals("planmore", progress.thinking.toString());
    }

    @Test
    public void lessThanSignThatIsNoTagStaysInTheAnswer() throws JSONException {
        // given
        ReplyAssembler assembler = new ReplyAssembler(null);

        // when
        assembler.add(content("a <"));
        assembler.add(content("b and <thin"));
        ChatReply reply = assembler.reply();

        // then
        assertEquals("a <b and <thin", reply.text);
    }

    @Test
    public void tagSplitAcrossDeltasIsHeldBackThenClassified() throws JSONException {
        // given
        RecordingProgress progress = new RecordingProgress();
        ReplyAssembler assembler = new ReplyAssembler(progress);

        // when
        assembler.add(content("hi <thi"));
        String heldBack = progress.answer.toString();
        assembler.add(content("nk>plan</thi"));
        assembler.add(content("nk>done"));
        ChatReply reply = assembler.reply();

        // then
        assertEquals("hi ", heldBack);
        assertEquals("hi done", reply.text);
        assertEquals("plan", progress.thinking.toString());
    }

    @Test(timeout = WHITESPACE_TIMEOUT_MS)
    public void manyWhitespaceDeltasAreScannedOnce() throws JSONException {
        // given
        RecordingProgress progress = new RecordingProgress();
        ReplyAssembler assembler = new ReplyAssembler(progress);
        JSONObject space = content(" ");

        // when
        for (int index = 0; index < WHITESPACE_DELTAS; index++) {
            assembler.add(space);
        }
        assembler.add(content("<think>x</think>answer"));
        ChatReply reply = assembler.reply();

        // then
        assertEquals("answer", reply.text);
        assertEquals("x", reply.thinking);
        assertEquals("answer", progress.answer.toString());
    }

    @Test(timeout = THINK_PAIRS_TIMEOUT_MS)
    public void manyAdjacentThinkPairsInOneDeltaAreScannedOnce() throws JSONException {
        // given
        ReplyAssembler assembler = new ReplyAssembler(null);
        StringBuilder delta = new StringBuilder();
        for (int index = 0; index < ADJACENT_THINK_PAIRS; index++) {
            delta.append("<think></think>");
        }
        delta.append("answer");

        // when
        assembler.add(content(delta.toString()));
        ChatReply reply = assembler.reply();

        // then
        assertEquals("answer", reply.text);
        assertEquals("", reply.thinking);
    }

    @Test
    public void errorFinishReasonIsReported() {
        // given
        ReplyAssembler assembler = new ReplyAssembler(null);

        // when
        assembler.finishWith("stop");
        boolean afterStop = assembler.finishedWithError();
        assembler.finishWith("error");

        // then
        assertFalse(afterStop);
        assertTrue(assembler.finishedWithError());
    }

    @Test
    public void failureDropsAHeldBackTagStart() throws JSONException {
        // given
        ReplyAssembler assembler = new ReplyAssembler(null);
        assembler.add(content("Summary <thi"));

        // when
        ChatReply reply = assembler.failed(ChatReply.failure(ChatFailure.PROVIDER_ERROR));

        // then
        assertEquals("Summary", reply.partialText);
    }

    @Test
    public void thinkingStaysCutWhereAnEmojiFirstDidNotFit() throws JSONException {
        // given
        String filler = repeat(ReplyAssembler.MAX_THINKING_CHARS - 1);
        ReplyAssembler split = new ReplyAssembler(null);
        ReplyAssembler joined = new ReplyAssembler(null);

        // when
        split.add(reasoning(filler));
        split.add(reasoning(EMOJI));
        split.add(reasoning("z"));
        joined.add(reasoning(filler));
        joined.add(reasoning(EMOJI + "z"));

        // then
        assertEquals(filler, split.failed(ChatReply.failure(ChatFailure.PROVIDER_ERROR)).thinking);
        assertEquals(filler, joined.failed(ChatReply.failure(ChatFailure.PROVIDER_ERROR)).thinking);
    }

    @Test
    public void finishReasonIsTracked() {
        // given
        ReplyAssembler assembler = new ReplyAssembler(null);

        // when
        boolean before = assembler.hasFinishReason();
        assembler.finishWith("");
        boolean afterEmpty = assembler.hasFinishReason();
        assembler.finishWith("stop");

        // then
        assertFalse(before);
        assertFalse(afterEmpty);
        assertTrue(assembler.hasFinishReason());
    }

    private static JSONObject content(String text) throws JSONException {
        return new JSONObject().put("content", text);
    }

    private static JSONObject reasoning(String text) throws JSONException {
        return new JSONObject().put("reasoning_content", text);
    }

    private static String repeat(int count) {
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < count; index++) {
            text.append('a');
        }
        return text.toString();
    }

    private static final class RecordingProgress implements ChatProgressListener {

        private final StringBuilder thinking = new StringBuilder();

        private final StringBuilder answer = new StringBuilder();

        @Override
        public void onThinking(String delta) {
            this.thinking.append(delta);
        }

        @Override
        public void onAnswer(String delta) {
            this.answer.append(delta);
        }

    }

}
