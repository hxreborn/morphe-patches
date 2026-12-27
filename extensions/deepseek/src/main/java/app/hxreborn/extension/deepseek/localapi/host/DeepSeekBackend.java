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

import java.util.List;

import android.app.Application;
import android.content.SharedPreferences;

import app.hxreborn.extension.deepseek.localapi.chat.ChatBackend;
import app.hxreborn.extension.deepseek.localapi.chat.ChatCall;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

public final class DeepSeekBackend implements ChatBackend {

    private final HostAccess host;

    private final CheckedHost checkedHost;

    private final RequestTimer timer;

    private final SessionCleanup sessions;

    private final HostLog log;

    public DeepSeekBackend(Application application, SharedPreferences preferences, NetworkReadiness readiness,
            HostLog log) {
        this(new AppHost(application, readiness), new OwnedSessions(preferences, HiddenSessions.OF_THIS_PROCESS),
                RequestTimer.withDefaultLimits(), log);
    }

    DeepSeekBackend(HostAccess host, OwnedSessions sessions, RequestTimer timer, HostLog log) {
        this.host = host;
        this.checkedHost = new CheckedHost(host);
        this.timer = timer;
        this.sessions = new SessionCleanup(sessions, timer, log);
        this.log = log;
    }

    @Override
    public List<ChatModel> models() throws ChatFailure {
        this.checkedHost.session();
        return this.checkedHost.models().list();
    }

    @Override
    public ChatCall send(ChatRequest request, ChatSink sink) {
        HeldOutcome outcome = new HeldOutcome(sink);
        ChatExchange exchange = new ChatExchange(request, outcome, this.checkedHost, this.sessions, this.timer);
        BackgroundThreads.create("hx-local-api-request", () -> answer(exchange, outcome)).start();
        return exchange;
    }

    public void deleteLeftoverSessions() {
        BackgroundThreads.create("hx-local-api-cleanup", () -> this.sessions.deleteLeftovers(this.host)).start();
    }

    private void answer(ChatExchange exchange, HeldOutcome outcome) {
        try {
            exchange.run();
        } catch (Throwable ex) {
            outcome.failed(new ChatFailure(FailureKind.UPSTREAM_ERROR, "The request to DeepSeek failed"));
        }
        ChatFailure failure = outcome.failure();
        if (failure == null) {
            this.log.info("Local API request finished");
        } else if (failure.kind == FailureKind.CANCELLED) {
            this.log.info("Local API request was cancelled");
        } else {
            this.log.warn("Local API request failed: " + failure.kind + ", " + failure.getMessage());
        }
        outcome.deliver();
    }

}
