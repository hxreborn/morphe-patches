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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;

final class FakeHost implements HostAccess, HostSession {

    static final String SESSION_ID = "session-1";

    static final String CREATED = "{\"code\":0,\"msg\":\"\",\"data\":{\"biz_code\":0,\"biz_msg\":\"\","
            + "\"biz_data\":{\"chat_session\":{\"id\":\"" + SESSION_ID + "\"}}}}";

    static final String DONE = "{\"code\":0,\"msg\":\"\",\"data\":{\"biz_code\":0,\"biz_msg\":\"\"}}";

    final List<String> calls = Collections.synchronizedList(new ArrayList<>());

    volatile boolean signedIn = true;

    volatile boolean mayUseNetwork = true;

    volatile boolean hasNetwork = true;

    volatile boolean connected = true;

    volatile Exception lookupFailure;

    volatile String accountId = "account-1";

    volatile String modelSettings;

    volatile String proofOfWork = "proof";

    volatile boolean blockedAfterProofOfWork;

    private final Map<String, Deque<FakeAnswer>> answers = new HashMap<>();

    FakeHost() {
        answer(DeepSeekApi.CREATE_PATH, () -> FakeResponse.json(CREATED));
        answer(DeepSeekApi.STOP_PATH, () -> FakeResponse.json(DONE));
        answer(DeepSeekApi.DELETE_PATH, () -> FakeResponse.json(DONE));
    }

    void answer(String path, FakeAnswer... scripted) {
        Deque<FakeAnswer> queue = new ArrayDeque<>();
        Collections.addAll(queue, scripted);
        synchronized (this.answers) {
            this.answers.put(path, queue);
        }
    }

    List<String> pathsCalled() {
        List<String> paths = new ArrayList<>();
        synchronized (this.calls) {
            for (String call : this.calls) {
                paths.add(call.split(" ", 2)[0]);
            }
        }
        return paths;
    }

    String bodySentTo(String path) {
        synchronized (this.calls) {
            for (String call : this.calls) {
                if (call.startsWith(path + " ")) {
                    return call.substring(path.length() + 1);
                }
            }
        }
        throw new AssertionError("nothing was sent to " + path);
    }

    @Override
    public String modelSettings() {
        requireConnected();
        return this.modelSettings;
    }

    @Override
    public HostSession session() {
        requireConnected();
        return this.signedIn ? this : null;
    }

    @Override
    public boolean mayUseNetwork() {
        return this.mayUseNetwork;
    }

    @Override
    public boolean hasNetwork() {
        return this.hasNetwork;
    }

    @Override
    public int httpStatusOf(Throwable error) {
        return (error instanceof HttpRefusedException) ? ((HttpRefusedException) error).status : NO_STATUS;
    }

    @Override
    public String accountId() {
        return this.accountId;
    }

    @Override
    public String deviceId() {
        this.calls.add("deviceId");
        return "device-1";
    }

    @Override
    public String proofOfWork() {
        this.calls.add("proofOfWork");
        if (this.blockedAfterProofOfWork) {
            this.mayUseNetwork = false;
        }
        return this.proofOfWork;
    }

    @Override
    public void post(String path, String json, String proofOfWorkOrNull, HostResponseReader reader) throws Exception {
        Assert.assertFalse("the interrupt flag is still set", Thread.currentThread().isInterrupted());
        Assert.assertEquals(DeepSeekApi.COMPLETION_PATH.equals(path), proofOfWorkOrNull != null);
        this.calls.add(path + " " + json);
        reader.read(nextAnswer(path).open());
    }

    private FakeAnswer nextAnswer(String path) {
        synchronized (this.answers) {
            Deque<FakeAnswer> queue = this.answers.get(path);
            return (queue.size() > 1) ? queue.removeFirst() : queue.getFirst();
        }
    }

    private void requireConnected() {
        if (!this.connected) {
            throw new UnsupportedOperationException("not connected");
        }
        if (this.lookupFailure != null) {
            throwUndeclared(this.lookupFailure);
        }
    }

    @SuppressWarnings("unchecked")
    private static <E extends Exception> void throwUndeclared(Exception error) throws E {
        throw (E) error;
    }

}
