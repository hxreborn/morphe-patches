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

import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatBackend;

public final class MockedApp {

    private final FakeHost host = new FakeHost();

    public MockedApp(StreamScript script) {
        this.host.answer(DeepSeekApi.COMPLETION_PATH, () -> response(script.answerFor(lastPrompt())));
    }

    public ChatBackend backend() {
        OwnedSessions sessions = new OwnedSessions(MemoryPreferences.create(), new HiddenSessions(() -> 0L));
        return new DeepSeekBackend(this.host, sessions, RequestTimer.withDefaultLimits(), new RecordingLog());
    }

    private static FakeResponse response(String answer) {
        return answer.startsWith("{") ? FakeResponse.json(answer) : FakeResponse.stream(answer);
    }

    private String lastPrompt() throws JSONException {
        String call = this.host.calls.get(this.host.calls.size() - 1);
        return new JSONObject(call.substring(call.indexOf(' ') + 1)).getString("prompt");
    }

}
