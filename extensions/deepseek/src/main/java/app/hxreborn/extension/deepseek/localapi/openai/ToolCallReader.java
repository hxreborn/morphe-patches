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
import java.util.List;

import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

final class ToolCallReader {

    static final int MAX_BLOCK_CHARS = 256 * 1024;

    private final ToolOptions options;

    private final HeldText held = new HeldText();

    private boolean plainText;

    ToolCallReader(ToolOptions options) {
        this.options = options;
        this.plainText = !options.mayCall();
    }

    String append(String delta) {
        if (this.plainText) {
            return delta;
        }
        this.held.append(delta);
        int start = this.held.indexOf(ToolCallBlock.START);
        String visible = this.held.release((start >= 0) ? start : this.held.possibleStartOf(ToolCallBlock.START));
        if (this.held.length() > MAX_BLOCK_CHARS) {
            this.plainText = true;
            return visible + this.held.release(this.held.length());
        }
        return visible;
    }

    AnswerEnd finish(FinishReason reason) {
        List<ToolCall> calls = Collections.emptyList();
        if (this.held.indexOf(ToolCallBlock.START) == 0) {
            calls = ToolCallBlock.parse(this.held.toString(), this.options, reason == FinishReason.STOP);
        }
        return new AnswerEnd(calls.isEmpty() ? this.held.release(this.held.length()) : "", calls, reason);
    }

}
