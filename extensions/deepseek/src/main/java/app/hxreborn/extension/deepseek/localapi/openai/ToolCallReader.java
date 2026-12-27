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

    private final StringBuilder held = new StringBuilder();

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
        String visible = release((start >= 0) ? start : possibleStart());
        if (this.held.length() > MAX_BLOCK_CHARS) {
            this.plainText = true;
            return visible + release(this.held.length());
        }
        return visible;
    }

    AnswerEnd finish(FinishReason reason) {
        List<ToolCall> calls = Collections.emptyList();
        if (this.held.indexOf(ToolCallBlock.START) == 0) {
            calls = ToolCallBlock.parse(this.held.toString(), this.options, reason == FinishReason.STOP);
        }
        return new AnswerEnd(calls.isEmpty() ? release(this.held.length()) : "", calls);
    }

    private int possibleStart() {
        int length = this.held.length();
        for (int index = Math.max(0, length - ToolCallBlock.START.length() + 1); index < length; index++) {
            if (ToolCallBlock.START.startsWith(this.held.substring(index))) {
                return index;
            }
        }
        return length;
    }

    private String release(int end) {
        String released = this.held.substring(0, end);
        this.held.delete(0, end);
        return released;
    }

}
