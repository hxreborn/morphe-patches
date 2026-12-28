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

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.Future;

final class TimedStream extends FilterInputStream {

    private final WorkLimit limit;

    private final long silenceMs;

    private final ReplyDecoder decoder;

    TimedStream(InputStream input, WorkLimit limit, long silenceMs, ReplyDecoder decoder) {
        super(input);
        this.limit = limit;
        this.silenceMs = silenceMs;
        this.decoder = decoder;
    }

    @Override
    public int read(byte[] buffer, int offset, int length) throws IOException {
        if (this.decoder.isDone()) {
            return -1;
        }
        this.limit.requireRunning();
        Future<?> silence = this.limit.interruptAfter(this.silenceMs);
        try {
            return super.read(buffer, offset, length);
        } finally {
            silence.cancel(false);
        }
    }

}
