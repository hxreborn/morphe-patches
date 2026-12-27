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

import java.util.concurrent.atomic.AtomicReference;

final class AppSession implements HostSession {

    private final String accountId;

    private final Object scope;

    AppSession(Object session) {
        this.accountId = HostCalls.accountId(session);
        this.scope = HostCalls.scope(session);
    }

    @Override
    public String accountId() {
        return this.accountId;
    }

    @Override
    public String deviceId() throws Exception {
        return (String) runBlocking((coroutine, continuation) -> HostCalls.deviceId(this.scope, continuation));
    }

    @Override
    public String proofOfWork() throws Exception {
        Object proofOfWork = runBlocking((coroutine, continuation) -> HostCalls.proofOfWork(this.scope, continuation));
        return (String) HostCalls.proofOfWorkHeader(proofOfWork);
    }

    @Override
    public void post(String path, String json, String proofOfWorkOrNull, HostResponseReader reader) throws Exception {
        Object client = HostCalls.client(this.scope);
        Object request = HostCalls.postRequest(path, json);
        if (proofOfWorkOrNull != null) {
            HostCalls.addProofOfWork(request, proofOfWorkOrNull);
        }
        AtomicReference<Exception> readFailure = new AtomicReference<>();
        HostFunction readResponse = new HostFunction((response, continuation) -> {
            readFailure.set(failureOf(reader, new AppResponse(response)));
            return null;
        });
        runBlocking((coroutine, continuation) -> HostCalls.execute(client, request, readResponse, continuation));
        if (readFailure.get() != null) {
            throw readFailure.get();
        }
    }

    private static Exception failureOf(HostResponseReader reader, HostResponse response) {
        try {
            reader.read(response);
            return null;
        } catch (Exception ex) {
            return ex;
        }
    }

    private static Object runBlocking(HostFunctionBody body) throws Exception {
        return HostCalls.runBlocking(new HostFunction(body));
    }

}
