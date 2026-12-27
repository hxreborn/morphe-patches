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

import java.io.InputStream;

import android.app.Application;
import android.content.SharedPreferences;

@SuppressWarnings("unused")
final class HostCalls {

    private static final String NOT_CONNECTED = "The app's own client is not connected";

    private HostCalls() {
    }

    static SharedPreferences settings() {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object signedInSession(Application application) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static String accountId(Object session) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object scope(Object session) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object client(Object scope) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object runBlocking(Object function) throws Exception {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object deviceId(Object scope, Object continuation) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object proofOfWork(Object scope, Object continuation) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object proofOfWorkHeader(Object proofOfWork) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object postRequest(String path, String json) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static void addProofOfWork(Object request, String header) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object execute(Object client, Object request, Object responseBlock, Object continuation) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static int status(Object response) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static String header(Object response, String name) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static InputStream body(Object response) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static Object refusedResponse(Throwable error) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

    static String listedSessionId(Object session) {
        throw new UnsupportedOperationException(NOT_CONNECTED);
    }

}
