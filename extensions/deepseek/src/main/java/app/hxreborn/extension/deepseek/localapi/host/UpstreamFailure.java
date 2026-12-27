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

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class UpstreamFailure {

    private static final int UNAUTHORIZED = 401;

    private static final int FORBIDDEN = 403;

    private static final int TOO_MANY_REQUESTS = 429;

    private UpstreamFailure() {
    }

    static ChatFailure of(FailureKind kind) {
        return new ChatFailure(kind, message(kind));
    }

    static ChatFailure ofHttpStatus(int status) {
        switch (status) {
            case UNAUTHORIZED:
                return of(FailureKind.SIGNED_OUT);
            case FORBIDDEN:
                return of(FailureKind.VERIFICATION_NEEDED);
            case TOO_MANY_REQUESTS:
                return of(FailureKind.RATE_LIMITED);
            default:
                return new ChatFailure(FailureKind.UPSTREAM_ERROR, "DeepSeek answered with HTTP status " + status);
        }
    }

    private static String message(FailureKind kind) {
        switch (kind) {
            case SIGNED_OUT:
                return "Sign in to the DeepSeek app on the phone";
            case VERIFICATION_NEEDED:
                return "DeepSeek wants to verify the user. Open the DeepSeek app on the phone and finish the check";
            case RATE_LIMITED:
                return "DeepSeek limits this account at the moment";
            case UPSTREAM_BUSY:
                return "DeepSeek is still writing another reply for this account";
            case INVALID_REQUEST:
                return "DeepSeek rejected the request as invalid";
            case UNAVAILABLE:
                return "DeepSeek is not available for this account";
            default:
                return "DeepSeek refused the request";
        }
    }

}
