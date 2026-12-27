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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.util.Collections;

import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

final class AnswerText {

    private final ToolCallReader toolCalls;

    private final StopTextCutter stopTexts;

    AnswerText(CompletionRequest request) {
        this.toolCalls = new ToolCallReader(request.tools);
        this.stopTexts = new StopTextCutter(request.stopTexts);
    }

    String append(String delta) {
        return this.stopTexts.append(this.toolCalls.append(delta));
    }

    boolean isStopped() {
        return this.stopTexts.hasMatched();
    }

    AnswerEnd finish(FinishReason reason) {
        AnswerEnd end = this.toolCalls.finish(reason);
        String text = this.stopTexts.append(end.text) + this.stopTexts.finish();
        return isStopped() ? new AnswerEnd(text, Collections.emptyList(), FinishReason.STOP)
                : new AnswerEnd(text, end.calls, reason);
    }

}
