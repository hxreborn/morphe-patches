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
package app.hxreborn.extension.deepseek.localapi;

import java.io.IOException;

import app.hxreborn.extension.deepseek.localapi.access.AccessGate;
import app.hxreborn.extension.deepseek.localapi.access.ApiKeySource;
import app.hxreborn.extension.deepseek.localapi.chat.ChatBackend;
import app.hxreborn.extension.deepseek.localapi.chat.ChatClock;
import app.hxreborn.extension.deepseek.localapi.chat.ChatQueue;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.openai.OpenAiErrors;
import app.hxreborn.extension.deepseek.localapi.openai.OpenAiRoutes;
import app.hxreborn.extension.deepseek.localapi.server.HttpRequest;
import app.hxreborn.extension.deepseek.localapi.server.HttpResponse;
import app.hxreborn.extension.deepseek.localapi.server.HttpServer;
import app.hxreborn.extension.deepseek.localapi.server.ServerLimits;
import app.hxreborn.extension.deepseek.localapi.server.ServerLog;

public final class LocalApi {

    private final AccessGate gate;

    private final CaptchaHold captchaHold;

    private final ObservedChat chat;

    private final HttpServer server;

    public LocalApi(ChatBackend backend, ApiKeySource keys, ChatClock clock, ServerLog log, CaptchaHold captchaHold) {
        this(backend, keys, clock, log, captchaHold, OpenAiRoutes.KEEP_ALIVE_INTERVAL_MS);
    }

    public LocalApi(ChatBackend backend, ApiKeySource keys, ChatClock clock, ServerLog log, CaptchaHold captchaHold,
            long keepAliveIntervalMs) {
        this.gate = new AccessGate(keys);
        this.captchaHold = captchaHold;
        this.chat = new ObservedChat(new ChatQueue(new CaptchaGuard(backend, captchaHold), clock));
        this.server = new HttpServer(this::refusalOf, new OpenAiRoutes(this.chat, keepAliveIntervalMs),
                ServerLimits.defaults(), log);
    }

    public int start(int port) throws IOException {
        return this.server.start(port);
    }

    public void stop() {
        this.server.stop();
    }

    public boolean isRunning() {
        return this.server.isRunning();
    }

    public int port() {
        return this.server.port();
    }

    public FailureKind lastFailure() {
        return this.captchaHold.isPending() ? FailureKind.VERIFICATION_NEEDED : this.chat.lastFailure();
    }

    private HttpResponse refusalOf(HttpRequest head) {
        switch (this.gate.check(head)) {
            case ALLOWED:
                return null;
            case FOREIGN_HOST:
                return OpenAiErrors.foreignHost();
            case CROSS_ORIGIN:
                return OpenAiErrors.crossOrigin();
            case MISSING_KEY:
                return OpenAiErrors.missingKey();
            case WRONG_KEY:
            default:
                return OpenAiErrors.wrongKey();
        }
    }

}
