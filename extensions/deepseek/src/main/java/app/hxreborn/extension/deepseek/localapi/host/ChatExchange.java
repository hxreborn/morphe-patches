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

import java.util.Date;
import java.util.concurrent.Future;

import app.hxreborn.extension.deepseek.localapi.chat.ChatCall;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class ChatExchange implements ChatCall {

    private final ChatRequest request;

    private final HeldOutcome outcome;

    private final CheckedHost host;

    private final SessionCleanup sessions;

    private final RequestTimer timer;

    private WorkLimit limit;

    private boolean cancelled;

    private CompletionReader completion;

    ChatExchange(ChatRequest request, HeldOutcome outcome, CheckedHost host, SessionCleanup sessions,
            RequestTimer timer) {
        this.request = request;
        this.outcome = outcome;
        this.host = host;
        this.sessions = sessions;
        this.timer = timer;
    }

    @Override
    public synchronized void cancel() {
        this.cancelled = true;
        if (this.limit != null) {
            this.limit.interrupt(FailureKind.CANCELLED);
        }
    }

    void run() {
        try {
            answer();
        } catch (Exception ex) {
            this.outcome.failed(this.host.failureOf(ex));
        }
    }

    private void answer() throws Exception {
        ModelChoice model = this.host.models().resolve(this.request.model, this.request.reasoning);
        String prompt = PromptText.of(this.request.messages);
        requireFittingPrompt(prompt, model);
        HostSession session = this.host.session();
        this.host.requireNetworkAccess();
        requireNotCancelled();
        String clientStreamId = ClientStreamId.generate(new Date());
        DeepSeekApi api = new DeepSeekApi(session);
        String sessionId = this.timer.runWithin(this.timer.stepMs, api::createSession);
        RequestBodies bodies = new RequestBodies(sessionId, clientStreamId);
        try {
            this.sessions.startUse(session.accountId(), sessionId);
            runUntilInterrupted(() -> complete(session, bodies, model, prompt));
        } finally {
            endChat(api, bodies, sessionId);
        }
    }

    private void endChat(DeepSeekApi api, RequestBodies bodies, String sessionId) {
        if (!this.host.mayUseNetwork()) {
            this.sessions.keepForLater(sessionId);
            return;
        }
        stopUnfinishedReply(api, bodies);
        this.sessions.endUse(api, sessionId);
    }

    private void runUntilInterrupted(InterruptibleWork work) throws Exception {
        WorkLimit current = startLimit();
        Future<?> total = current.interruptAfter(this.timer.totalMs);
        try {
            work.run();
        } catch (Exception ex) {
            throw failureOf(current.end(), ex);
        } finally {
            total.cancel(false);
            current.end();
        }
    }

    private synchronized WorkLimit startLimit() {
        this.limit = this.timer.newLimit();
        if (this.cancelled) {
            this.limit.interrupt(FailureKind.CANCELLED);
        }
        return this.limit;
    }

    private void complete(HostSession session, RequestBodies bodies, ModelChoice model, String prompt)
            throws Exception {
        String deviceId = this.limit.within(this.timer.stepMs, session::deviceId);
        String json = bodies.completion(prompt, model, this.request.search, deviceId);
        AnswerEnvelope refusal = send(session, json, model.modelType);
        if (refusal != null && refusal.isProofOfWorkRefused()) {
            refusal = send(session, json, model.modelType);
        }
        if (refusal != null) {
            throw DeepSeekApi.refusal(refusal);
        }
    }

    private AnswerEnvelope send(HostSession session, String json, String modelType) throws Exception {
        this.host.requireNetworkAccess();
        String proofOfWork = this.limit.within(this.timer.stepMs, session::proofOfWork);
        if (proofOfWork == null || proofOfWork.isEmpty()) {
            throw this.host.unlessOffline(new ChatFailure(FailureKind.UPSTREAM_ERROR,
                    "The DeepSeek app could not prepare the proof of work for the request"));
        }
        this.host.requireNetworkAccess();
        this.limit.requireRunning();
        CompletionReader reader = new CompletionReader(this.limit, this.timer.silenceMs,
                new ReplyDecoder(this.outcome, modelType));
        this.completion = reader;
        Future<?> silence = this.limit.interruptAfter(this.timer.silenceMs);
        try {
            session.post(DeepSeekApi.COMPLETION_PATH, json, proofOfWork, (response) -> {
                silence.cancel(false);
                reader.read(response);
            });
        } finally {
            silence.cancel(false);
        }
        return reader.refusal();
    }

    private void stopUnfinishedReply(DeepSeekApi api, RequestBodies bodies) {
        if (this.completion == null || this.completion.refusal() != null || this.outcome.isFinished()) {
            return;
        }
        int messageId = this.completion.responseMessageId();
        this.sessions.stopReply(api,
                (messageId != ReplyDecoder.NO_MESSAGE_ID) ? bodies.stopMessage(messageId) : bodies.stopClientStream());
    }

    private synchronized void requireNotCancelled() throws ChatFailure {
        if (this.cancelled) {
            throw cancelledFailure();
        }
    }

    private static Exception failureOf(FailureKind interruption, Exception error) {
        if (interruption == null) {
            return error;
        }
        return (interruption == FailureKind.CANCELLED) ? cancelledFailure() : RequestTimer.timeout();
    }

    private static void requireFittingPrompt(String prompt, ModelChoice model) throws ChatFailure {
        if (model.characterLimit != ModelChoice.NO_CHARACTER_LIMIT && prompt.length() > model.characterLimit) {
            throw new ChatFailure(FailureKind.INVALID_REQUEST, "The messages have " + prompt.length()
                    + " characters together, and this model accepts " + model.characterLimit);
        }
    }

    private static ChatFailure cancelledFailure() {
        return new ChatFailure(FailureKind.CANCELLED, "The request was cancelled");
    }

}
