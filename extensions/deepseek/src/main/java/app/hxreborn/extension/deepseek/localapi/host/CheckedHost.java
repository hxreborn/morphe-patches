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

import java.net.UnknownHostException;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class CheckedHost {

    private final HostAccess host;

    CheckedHost(HostAccess host) {
        this.host = host;
    }

    AccountModels models() throws ChatFailure {
        try {
            return AccountModels.parse(this.host.modelSettings());
        } catch (Exception ex) {
            throw notReady();
        }
    }

    HostSession session() throws ChatFailure {
        HostSession session;
        try {
            session = this.host.session();
        } catch (Exception ex) {
            throw notReady();
        }
        if (session == null) {
            throw UpstreamFailure.of(FailureKind.SIGNED_OUT);
        }
        if (session.accountId() == null || session.accountId().isEmpty()) {
            throw notReady();
        }
        return session;
    }

    boolean mayUseNetwork() {
        return this.host.mayUseNetwork();
    }

    void requireNetworkAccess() throws ChatFailure {
        if (!mayUseNetwork()) {
            throw new ChatFailure(FailureKind.UNAVAILABLE,
                    "Local API is paused by Android. Open DeepSeek on this phone to start it again.");
        }
    }

    ChatFailure failureOf(Throwable error) {
        if (error instanceof ChatFailure) {
            return (ChatFailure) error;
        }
        if (error instanceof UnsupportedOperationException) {
            return notReady();
        }
        int status = this.host.httpStatusOf(error);
        if (status != HostAccess.NO_STATUS) {
            return UpstreamFailure.ofHttpStatus(status);
        }
        if (isUnknownHost(error)) {
            return unreachable();
        }
        return unlessOffline(new ChatFailure(FailureKind.UPSTREAM_ERROR, "The request to DeepSeek failed"));
    }

    ChatFailure unlessOffline(ChatFailure onlineFailure) {
        return this.host.hasNetwork() ? onlineFailure : unreachable();
    }

    private static boolean isUnknownHost(Throwable error) {
        for (Throwable cause : Causes.of(error)) {
            if (cause instanceof UnknownHostException) {
                return true;
            }
        }
        return false;
    }

    private static ChatFailure notReady() {
        return new ChatFailure(FailureKind.UNAVAILABLE, "The DeepSeek app is not ready. Open it on the phone");
    }

    private static ChatFailure unreachable() {
        return new ChatFailure(FailureKind.NO_NETWORK, "DeepSeek cannot be reached. Check the phone's connection");
    }

}
