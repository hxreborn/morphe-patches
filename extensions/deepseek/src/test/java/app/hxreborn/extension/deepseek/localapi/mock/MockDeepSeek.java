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
package app.hxreborn.extension.deepseek.localapi.mock;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;

import app.hxreborn.extension.deepseek.localapi.LocalApi;
import app.hxreborn.extension.deepseek.localapi.UnsavedCaptchaHold;
import app.hxreborn.extension.deepseek.localapi.host.MockedApp;
import app.hxreborn.extension.deepseek.localapi.openai.OpenAiRoutes;
import app.hxreborn.extension.deepseek.localapi.server.HttpServer;
import app.hxreborn.extension.deepseek.localapi.server.ServerLimits;

public final class MockDeepSeek {

    private static final long MILLISECOND_NS = 1_000_000L;

    private MockDeepSeek() {
    }

    public static void main(String[] arguments) throws IOException, InterruptedException {
        int port = Integer.parseInt(arguments[0]);
        String key = arguments[1];
        PromptLog prompts = new PromptLog();
        long keepAliveIntervalMs = Long.getLong("mock.keepAliveMs", OpenAiRoutes.KEEP_ALIVE_INTERVAL_MS);
        LocalApi api = new LocalApi(new MockedApp(prompts).backend(), () -> key,
                () -> System.nanoTime() / MILLISECOND_NS, System.err::println, new UnsavedCaptchaHold(),
                keepAliveIntervalMs);
        HttpServer control = new HttpServer((head) -> null, prompts, ServerLimits.defaults(), System.err::println);
        System.out.println("MOCK READY port=" + api.start(port) + " control=" + control.start(0));
        new CountDownLatch(1).await();
    }

}
