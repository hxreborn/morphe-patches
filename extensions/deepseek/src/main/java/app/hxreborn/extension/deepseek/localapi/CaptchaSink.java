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

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class CaptchaSink implements ChatSink {

    private final ChatSink sink;

    private final CaptchaHold hold;

    CaptchaSink(ChatSink sink, CaptchaHold hold) {
        this.sink = sink;
        this.hold = hold;
    }

    @Override
    public void reasoning(String delta) {
        this.sink.reasoning(delta);
    }

    @Override
    public void text(String delta) {
        this.sink.text(delta);
    }

    @Override
    public void finished(ChatFinish finish) {
        this.sink.finished(finish);
    }

    @Override
    public void failed(ChatFailure failure) {
        if (failure != null && failure.kind == FailureKind.VERIFICATION_NEEDED) {
            this.hold.setPending(true);
        }
        this.sink.failed(failure);
    }

}
