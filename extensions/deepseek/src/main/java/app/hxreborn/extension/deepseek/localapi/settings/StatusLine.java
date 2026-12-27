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
package app.hxreborn.extension.deepseek.localapi.settings;

import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.service.LocalApiStatus;

final class StatusLine {

    private static final String PREFIX = "hx_deepseek_local_api_status_";

    final String name;

    final String english;

    final Object[] arguments;

    private StatusLine(String name, String english, Object... arguments) {
        this.name = PREFIX + name;
        this.english = english;
        this.arguments = arguments;
    }

    static StatusLine of(LocalApiStatus status) {
        switch (status.state) {
            case STARTING:
                return new StatusLine("starting", "Starting");
            case LISTENING:
                StatusLine failure = ofFailure(status.lastFailure);
                return (failure != null) ? failure : ofRunning(status);
            case PORT_TAKEN:
                return new StatusLine("port_taken", "Another app uses port %1$d and may have received your key. "
                        + "Choose another port, then replace the key", status.port);
            case FAILED:
                return new StatusLine("failed", "Couldn't start");
            default:
                return new StatusLine("off", "Off");
        }
    }

    private static StatusLine ofRunning(LocalApiStatus status) {
        if (status.mayBeStoppedInBackground) {
            return new StatusLine("may_stop", "Android stopped it in the background. Open DeepSeek to start it again");
        }
        return new StatusLine("running", "Running on port %1$d", status.port);
    }

    private static StatusLine ofFailure(FailureKind failure) {
        if (failure == null) {
            return null;
        }
        switch (failure) {
            case SIGNED_OUT:
                return new StatusLine("signed_out", "Sign in to DeepSeek to answer requests");
            case VERIFICATION_NEEDED:
                return new StatusLine("verification", "Paused: DeepSeek asks for a captcha. Send a message in a chat, "
                        + "solve the captcha, then switch Local API off and on");
            case NO_NETWORK:
                return new StatusLine("no_network", "No network");
            case RATE_LIMITED:
                return new StatusLine("rate_limited", "DeepSeek is limiting this account. Try again later");
            case UPSTREAM_BUSY:
                return new StatusLine("busy", "DeepSeek's server is busy");
            default:
                return null;
        }
    }

}
