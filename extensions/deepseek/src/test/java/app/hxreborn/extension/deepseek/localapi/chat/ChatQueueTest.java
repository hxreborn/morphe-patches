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
package app.hxreborn.extension.deepseek.localapi.chat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

public class ChatQueueTest {

    private static final long TEST_TIMEOUT_S = 20L;

    private static final long EVENT_TIMEOUT_MS = 5_000L;

    private static final long MAX_WAIT_MS = 1_000L;

    private static final long SHORT_WAIT_MS = 50L;

    private static final int UNREAD_EVENTS = 10_000;

    private static final long COOLDOWN_MS = 30_000L;

    private static final long VERIFICATION_COOLDOWN_MS = 60_000L;

    private static final long DEFAULT_MAX_WAIT_MS = 60_000L;

    private static final long MAX_COOLDOWN_MS = 600_000L;

    private static final int MAX_WAITING = 2;

    private static final int STRESS_THREADS = 8;

    private static final int STRESS_ROUNDS = 500;

    private static final int CLOSE_EVERY = 3;

    @Rule
    public final Timeout timeout = Timeout.seconds(TEST_TIMEOUT_S);

    private final FakeClock clock = new FakeClock();

    private final FakeBackend backend = new FakeBackend();

    private final ChatQueue queue = new ChatQueue(this.backend, this.clock, MAX_WAITING, MAX_WAIT_MS, COOLDOWN_MS);

    @Test
    public void deliversEventsInArrivalOrder() throws Exception {
        ChatReply reply = open("a");
        FakeCall call = this.backend.call(0);

        call.sink.reasoning("r1");
        call.sink.text("t1");
        call.sink.text("t2");
        call.finish();

        Assert.assertEquals(List.of("REASONING r1", "TEXT t1", "TEXT t2", "FINISHED null"), describe(drain(reply)));
    }

    @Test
    public void passesFinishThrough() throws Exception {
        ChatReply reply = open("a");
        ChatFinish finish = new ChatFinish(FinishReason.LENGTH, new ChatUsage(1, 2, 3));

        this.backend.call(0).sink.finished(finish);

        Assert.assertSame(finish, next(reply).finish);
    }

    @Test
    public void returnsNullAtOnceAfterTerminalEvent() throws Exception {
        ChatReply reply = open("a");
        this.backend.call(0).finish();
        next(reply);

        Assert.assertNull(reply.poll(Long.MAX_VALUE));
    }

    @Test
    public void returnsNullWhenNothingArrivesInTime() throws Exception {
        ChatReply reply = open("a");

        Assert.assertNull(reply.poll(1L));
    }

    @Test
    public void returnsNullWhileRequestWaits() throws Exception {
        open("a");
        ChatReply waiting = open("b");

        Assert.assertNull(waiting.poll(1L));
    }

    @Test
    public void wakesBlockedReaderWhenEventArrives() throws Exception {
        ChatReply reply = open("a");
        Future<ChatEvent> event = startBlockedReader(reply);

        this.backend.call(0).sink.text("t");

        Assert.assertEquals("t", event.get(EVENT_TIMEOUT_MS, TimeUnit.MILLISECONDS).text);
    }

    @Test
    public void wakesBlockedReaderWhenReplyCloses() throws Exception {
        ChatReply reply = open("a");
        Future<ChatEvent> event = startBlockedReader(reply);

        reply.close();

        Assert.assertEquals(FailureKind.CANCELLED, event.get(EVENT_TIMEOUT_MS, TimeUnit.MILLISECONDS).failure.kind);
    }

    @Test
    public void acceptsEveryEventWithoutReader() throws Exception {
        ChatReply reply = open("a");
        for (int index = 0; index < UNREAD_EVENTS; index++) {
            this.backend.call(0).sink.text("t");
        }
        this.backend.call(0).finish();

        Assert.assertEquals(UNREAD_EVENTS + 1, drain(reply).size());
    }

    @Test
    public void runsOneRequestAtATime() {
        open("a");
        open("b");

        Assert.assertEquals(List.of("a"), this.backend.sentModels());
    }

    @Test
    public void startsWaitingRequestsInOpeningOrder() {
        open("a");
        open("b");
        open("c");

        this.backend.call(0).finish();
        this.backend.call(1).finish();

        Assert.assertEquals(List.of("a", "b", "c"), this.backend.sentModels());
    }

    @Test
    public void startsNextRequestAfterFailure() {
        open("a");
        open("b");

        this.backend.call(0).fail(FailureKind.NO_NETWORK, 0L);

        Assert.assertEquals(List.of("a", "b"), this.backend.sentModels());
    }

    @Test
    public void rejectsRequestWhenQueueIsFull() throws Exception {
        open("a");
        open("b");
        open("c");

        ChatFailure failure = next(open("d")).failure;

        Assert.assertEquals(FailureKind.QUEUE_FULL, failure.kind);
        Assert.assertTrue(failure.retryAfterMs > 0L);
    }

    @Test
    public void failsRequestThatWaitedTooLong() throws Exception {
        open("a");
        ChatReply waiting = open("b");

        this.clock.advance(MAX_WAIT_MS);

        Assert.assertEquals(FailureKind.TIMEOUT, next(waiting).failure.kind);
    }

    @Test
    public void wakesBlockedReaderWhenWaitLimitPasses() throws Exception {
        ChatQueue realTime = new ChatQueue(this.backend, () -> TimeUnit.NANOSECONDS.toMillis(System.nanoTime()),
                MAX_WAITING, SHORT_WAIT_MS, COOLDOWN_MS);
        realTime.open(request("a"));
        ChatReply waiting = realTime.open(request("b"));

        Assert.assertEquals(FailureKind.TIMEOUT, waiting.poll(Long.MAX_VALUE).failure.kind);
    }

    @Test
    public void skipsExpiredRequestWhenSlotFrees() {
        open("a");
        open("b");
        this.clock.advance(MAX_WAIT_MS - 1L);
        open("c");
        this.clock.advance(1L);

        this.backend.call(0).finish();

        Assert.assertEquals(List.of("a", "c"), this.backend.sentModels());
    }

    @Test
    public void freesPlacesOfExpiredRequestsThatNobodyPolls() throws Exception {
        open("a");
        open("b");
        open("c");
        this.clock.advance(MAX_WAIT_MS);

        Assert.assertNull(open("d").poll(0L));
    }

    @Test
    public void appliesNoWaitLimitToRunningRequest() throws Exception {
        ChatReply reply = open("a");

        this.clock.advance(MAX_WAIT_MS);

        Assert.assertNull(reply.poll(0L));
    }

    @Test
    public void neverSendsRequestClosedWhileWaiting() {
        open("a");
        open("b").close();
        open("c");

        this.backend.call(0).finish();

        Assert.assertEquals(List.of("a", "c"), this.backend.sentModels());
    }

    @Test
    public void endsClosedReplyWithCancelled() throws Exception {
        ChatReply reply = open("a");
        this.backend.call(0).sink.text("unread");

        reply.close();

        Assert.assertEquals(List.of("FAILED CANCELLED"), describe(drain(reply)));
    }

    @Test
    public void cancelsRunningCallOnce() {
        ChatReply reply = open("a");

        reply.close();
        reply.close();

        Assert.assertEquals(1, this.backend.call(0).cancelCount());
    }

    @Test
    public void keepsSlotUntilCancelledCallEnds() {
        open("a").close();

        open("b");

        Assert.assertEquals(List.of("a"), this.backend.sentModels());
    }

    @Test
    public void freesSlotWhenCancelledCallEnds() {
        open("a").close();
        open("b");

        this.backend.call(0).fail(FailureKind.CANCELLED, 0L);

        Assert.assertEquals(List.of("a", "b"), this.backend.sentModels());
    }

    @Test
    public void cancelsCallClosedDuringSendOnce() {
        open("a");
        ChatReply waiting = open("b");
        this.backend.duringNextSend(waiting::close);

        this.backend.call(0).finish();

        Assert.assertEquals(1, this.backend.call(1).cancelCount());
    }

    @Test
    public void freesSlotWhenCancelThrows() {
        ChatReply reply = open("a");
        open("b");
        this.backend.call(0).failCancel(new IllegalStateException());

        reply.close();

        Assert.assertEquals(List.of("a", "b"), this.backend.sentModels());
    }

    @Test
    public void freesSlotWhenCancelThrowsUndeclaredCheckedException() {
        ChatReply reply = open("a");
        open("b");
        this.backend.call(0).failCancel(new IOException());

        reply.close();

        Assert.assertEquals(List.of("a", "b"), this.backend.sentModels());
    }

    @Test
    public void endsReplyClosedWhileWaitingWithCancelled() throws Exception {
        open("a");
        ChatReply waiting = open("b");

        waiting.close();

        Assert.assertEquals(List.of("FAILED CANCELLED"), describe(drain(waiting)));
    }

    @Test
    public void freesPlaceOfRequestClosedWhileWaiting() throws Exception {
        open("a");
        open("b").close();
        open("c");

        Assert.assertNull(open("d").poll(0L));
    }

    @Test
    public void ignoresCloseAfterTerminalEvent() throws Exception {
        ChatReply reply = open("a");
        this.backend.call(0).finish();

        reply.close();

        Assert.assertEquals(0, this.backend.call(0).cancelCount());
        Assert.assertEquals(ChatEventKind.FINISHED, next(reply).kind);
    }

    @Test
    public void rejectsNewRequestsDuringCooldownWithRemainingTime() throws Exception {
        open("a");
        this.backend.call(0).fail(FailureKind.RATE_LIMITED, 10_000L);
        this.clock.advance(4_000L);

        ChatFailure failure = next(open("b")).failure;

        Assert.assertEquals(FailureKind.RATE_LIMITED, failure.kind);
        Assert.assertEquals(6_000L, failure.retryAfterMs);
    }

    @Test
    public void usesDefaultCooldownWhenBusyServerGivesNoTime() throws Exception {
        open("a");
        this.backend.call(0).fail(FailureKind.UPSTREAM_BUSY, 0L);

        ChatFailure failure = next(open("b")).failure;

        Assert.assertEquals(FailureKind.UPSTREAM_BUSY, failure.kind);
        Assert.assertEquals(COOLDOWN_MS, failure.retryAfterMs);
    }

    @Test
    public void pausesForAMinuteWhileDeepSeekAsksForVerification() throws Exception {
        open("a");
        this.backend.call(0).fail(FailureKind.VERIFICATION_NEEDED, 0L);

        ChatFailure failure = next(open("b")).failure;

        Assert.assertEquals(FailureKind.VERIFICATION_NEEDED, failure.kind);
        Assert.assertEquals(VERIFICATION_COOLDOWN_MS, failure.retryAfterMs);
        Assert.assertEquals(List.of("a"), this.backend.sentModels());
    }

    @Test
    public void usesTheTimeGivenWithAVerificationFailure() throws Exception {
        open("a");
        this.backend.call(0).fail(FailureKind.VERIFICATION_NEEDED, 10_000L);

        Assert.assertEquals(10_000L, next(open("b")).failure.retryAfterMs);
    }

    @Test
    public void acceptsRequestsAfterTheVerificationPause() {
        open("a");
        this.backend.call(0).fail(FailureKind.VERIFICATION_NEEDED, 0L);
        this.clock.advance(VERIFICATION_COOLDOWN_MS);

        open("b");

        Assert.assertEquals(List.of("a", "b"), this.backend.sentModels());
    }

    @Test
    public void startsNoPauseWhenSignedOut() {
        open("a");
        this.backend.call(0).fail(FailureKind.SIGNED_OUT, 0L);

        open("b");

        Assert.assertEquals(List.of("a", "b"), this.backend.sentModels());
    }

    @Test
    public void waitsAtMostAMinuteByDefault() throws Exception {
        ChatQueue defaults = new ChatQueue(this.backend, this.clock);
        defaults.open(request("a"));
        ChatReply waiting = defaults.open(request("b"));
        this.clock.advance(DEFAULT_MAX_WAIT_MS - 1L);
        Assert.assertNull(waiting.poll(0L));

        this.clock.advance(1L);

        Assert.assertEquals(FailureKind.TIMEOUT, next(waiting).failure.kind);
    }

    @Test
    public void capsCooldown() throws Exception {
        open("a");
        this.backend.call(0).fail(FailureKind.RATE_LIMITED, Long.MAX_VALUE);

        Assert.assertEquals(MAX_COOLDOWN_MS, next(open("b")).failure.retryAfterMs);
    }

    @Test
    public void acceptsRequestsWhenCooldownExpires() {
        open("a");
        this.backend.call(0).fail(FailureKind.RATE_LIMITED, 0L);
        this.clock.advance(COOLDOWN_MS);

        open("b");

        Assert.assertEquals(List.of("a", "b"), this.backend.sentModels());
    }

    @Test
    public void failsWaitingRequestsWhenCooldownBegins() throws Exception {
        open("a");
        ChatReply waiting = open("b");

        this.backend.call(0).fail(FailureKind.RATE_LIMITED, 0L);

        Assert.assertEquals(FailureKind.RATE_LIMITED, next(waiting).failure.kind);
        Assert.assertEquals(List.of("a"), this.backend.sentModels());
    }

    @Test
    public void beginsCooldownWhenCancelledCallReportsLimit() throws Exception {
        open("a").close();
        this.backend.call(0).fail(FailureKind.RATE_LIMITED, 0L);

        Assert.assertEquals(FailureKind.RATE_LIMITED, next(open("b")).failure.kind);
    }

    @Test
    public void passesModelsThrough() throws Exception {
        Assert.assertSame(FakeBackend.MODELS, this.queue.models());
    }

    @Test
    public void passesModelsFailureThrough() {
        ChatFailure failure = new ChatFailure(FailureKind.SIGNED_OUT, "signed out");
        this.backend.failModels(failure);

        Assert.assertSame(failure, Assert.assertThrows(ChatFailure.class, this.queue::models));
    }

    @Test
    public void dropsCallsAfterTerminalCall() throws Exception {
        ChatReply reply = open("a");
        FakeCall call = this.backend.call(0);
        call.finish();

        call.sink.text("late");
        call.fail(FailureKind.UPSTREAM_ERROR, 0L);

        Assert.assertEquals(List.of("FINISHED null"), describe(drain(reply)));
    }

    @Test
    public void keepsNextRequestRunningAfterSecondTerminalCall() {
        open("a");
        open("b");
        open("c");
        this.backend.call(0).finish();

        this.backend.call(0).finish();

        Assert.assertEquals(List.of("a", "b"), this.backend.sentModels());
    }

    @Test
    public void ignoresCooldownFromSecondTerminalCall() {
        open("a");
        this.backend.call(0).finish();
        this.backend.call(0).fail(FailureKind.RATE_LIMITED, 0L);

        open("b");

        Assert.assertEquals(List.of("a", "b"), this.backend.sentModels());
    }

    @Test
    public void dropsCallsAfterCancel() throws Exception {
        ChatReply reply = open("a");
        reply.close();

        this.backend.call(0).sink.text("late");
        this.backend.call(0).finish();

        Assert.assertEquals(List.of("FAILED CANCELLED"), describe(drain(reply)));
    }

    @Test
    public void dropsEmptyDeltas() throws Exception {
        ChatReply reply = open("a");

        this.backend.call(0).sink.text("");
        this.backend.call(0).sink.reasoning(null);

        Assert.assertNull(reply.poll(0L));
    }

    @Test
    public void reportsMissingFailureAsUpstreamError() throws Exception {
        ChatReply reply = open("a");

        this.backend.call(0).sink.failed(null);

        Assert.assertEquals(FailureKind.UPSTREAM_ERROR, next(reply).failure.kind);
    }

    @Test
    public void hidesMessageOfExceptionThrownBySend() throws Exception {
        throwDuringNextSend(new IllegalStateException("secret"));

        ChatFailure failure = next(open("a")).failure;

        Assert.assertEquals(FailureKind.UPSTREAM_ERROR, failure.kind);
        Assert.assertFalse(failure.getMessage().contains("secret"));
    }

    @Test
    public void reportsLinkageErrorFromSendAsUpstreamError() throws Exception {
        this.backend.duringNextSend(() -> {
            throw new NoSuchMethodError();
        });

        Assert.assertEquals(FailureKind.UPSTREAM_ERROR, next(open("a")).failure.kind);
    }

    @Test
    public void reportsUndeclaredCheckedExceptionFromSendAsUpstreamError() throws Exception {
        this.backend.duringNextSend(() -> FakeCall.<RuntimeException>throwUndeclared(new IOException()));

        Assert.assertEquals(FailureKind.UPSTREAM_ERROR, next(open("a")).failure.kind);
    }

    @Test
    public void startsFollowingRequestWhenSendRunsOutOfMemory() {
        open("a");
        open("b");
        open("c");
        this.backend.duringNextSend(() -> {
            throw new OutOfMemoryError();
        });

        this.backend.call(0).finish();

        Assert.assertEquals(List.of("a", "b", "c"), this.backend.sentModels());
    }

    @Test
    public void startsFollowingRequestWhenSendThrows() {
        open("a");
        open("b");
        open("c");
        throwDuringNextSend(new IllegalStateException());

        this.backend.call(0).finish();

        Assert.assertEquals(List.of("a", "b", "c"), this.backend.sentModels());
    }

    @Test
    public void acceptsTerminalCallDuringSend() throws Exception {
        this.backend.duringNextSend(() -> this.backend.call(0).finish());

        Assert.assertEquals(ChatEventKind.FINISHED, next(open("a")).kind);
    }

    @Test
    public void staysIdleAfterConcurrentOpensAndCloses() throws Exception {
        // given
        ExecutorService answers = Executors.newCachedThreadPool();
        ExecutorService clients = Executors.newFixedThreadPool(STRESS_THREADS);
        AnsweringBackend answering = new AnsweringBackend(answers);
        ChatQueue shared = new ChatQueue(answering, this.clock);
        try {
            // when
            List<Future<Integer>> results = new ArrayList<>();
            for (int thread = 0; thread < STRESS_THREADS; thread++) {
                results.add(clients.submit(() -> countTerminalEvents(shared)));
            }
            int terminalEvents = 0;
            for (Future<Integer> result : results) {
                terminalEvents += result.get();
            }

            // then
            Assert.assertEquals(STRESS_THREADS * STRESS_ROUNDS, terminalEvents);
            Assert.assertEquals(ChatEventKind.FINISHED, last(drain(shared.open(request("probe")))).kind);
            Assert.assertEquals(0, answering.activeCount());
            Assert.assertEquals(0, answering.overlapCount());
        } finally {
            clients.shutdownNow();
            answers.shutdownNow();
        }
    }

    private static Future<ChatEvent> startBlockedReader(ChatReply reply) {
        FutureTask<ChatEvent> event = new FutureTask<>(() -> reply.poll(Long.MAX_VALUE));
        Thread reader = new Thread(event);
        reader.setDaemon(true);
        reader.start();
        while (reader.getState() != Thread.State.TIMED_WAITING) {
            Assert.assertTrue("the reader ended early", reader.isAlive());
            Thread.yield();
        }
        return event;
    }

    private static int countTerminalEvents(ChatQueue queue) throws InterruptedException {
        int terminalEvents = 0;
        for (int round = 0; round < STRESS_ROUNDS; round++) {
            ChatReply reply = queue.open(request("stress"));
            if (round % CLOSE_EVERY == 0) {
                reply.close();
            }
            for (ChatEvent event : drain(reply)) {
                if (event.isTerminal()) {
                    terminalEvents++;
                }
            }
        }
        return terminalEvents;
    }

    private static ChatRequest request(String model) {
        return new ChatRequest(model, List.of(new ChatMessage(ChatRole.USER, "hi")), ReasoningChoice.MODEL_DEFAULT,
                false);
    }

    private static ChatEvent next(ChatReply reply) throws InterruptedException {
        ChatEvent event = reply.poll(EVENT_TIMEOUT_MS);
        Assert.assertNotNull("no event arrived", event);
        return event;
    }

    private static List<ChatEvent> drain(ChatReply reply) throws InterruptedException {
        List<ChatEvent> events = new ArrayList<>();
        do {
            events.add(next(reply));
        } while (!last(events).isTerminal());
        ChatEvent extra = reply.poll(0L);
        Assert.assertNull("an event followed the terminal event", extra);
        return events;
    }

    private static ChatEvent last(List<ChatEvent> events) {
        return events.get(events.size() - 1);
    }

    private static List<String> describe(List<ChatEvent> events) {
        List<String> descriptions = new ArrayList<>();
        for (ChatEvent event : events) {
            descriptions.add(event.kind + " " + ((event.failure != null) ? event.failure.kind : event.text));
        }
        return descriptions;
    }

    private ChatReply open(String model) {
        return this.queue.open(request(model));
    }

    private void throwDuringNextSend(RuntimeException exception) {
        this.backend.duringNextSend(() -> {
            throw exception;
        });
    }

}
