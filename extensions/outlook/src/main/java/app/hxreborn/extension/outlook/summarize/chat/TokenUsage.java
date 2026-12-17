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
package app.hxreborn.extension.outlook.summarize.chat;

public final class TokenUsage {

    public static final TokenUsage NONE = new TokenUsage(Exchange.NOT_REPORTED, Exchange.NOT_REPORTED,
            Exchange.NOT_REPORTED);

    private final int promptTokens;

    private final int completionTokens;

    private final int totalTokens;

    public TokenUsage(int promptTokens, int completionTokens, int totalTokens) {
        this.promptTokens = promptTokens;
        this.completionTokens = completionTokens;
        this.totalTokens = totalTokens;
    }

    public static TokenUsage of(Exchange exchange) {
        if (exchange == null) {
            return NONE;
        }
        return new TokenUsage(exchange.promptTokens(), exchange.completionTokens(), exchange.totalTokens());
    }

    public boolean isReported() {
        return this.totalTokens != Exchange.NOT_REPORTED || this.promptTokens != Exchange.NOT_REPORTED
                || this.completionTokens != Exchange.NOT_REPORTED;
    }

    public int promptTokens() {
        return this.promptTokens;
    }

    public int completionTokens() {
        return this.completionTokens;
    }

    public int totalTokens() {
        return this.totalTokens;
    }

    public int total() {
        if (this.totalTokens >= 0) {
            return this.totalTokens;
        }
        if (this.promptTokens < 0 && this.completionTokens < 0) {
            return Exchange.NOT_REPORTED;
        }
        return Math.max(this.promptTokens, 0) + Math.max(this.completionTokens, 0);
    }

}
