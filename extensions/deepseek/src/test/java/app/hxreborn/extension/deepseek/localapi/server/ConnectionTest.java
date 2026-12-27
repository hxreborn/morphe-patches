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
package app.hxreborn.extension.deepseek.localapi.server;

import java.io.InputStream;
import java.net.Socket;

import org.junit.Assert;
import org.junit.Test;

public final class ConnectionTest {

    private final RecordingLog log = new RecordingLog();

    @Test
    public void unexpectedFailureWhileReadingEndsOnlyTheConnection() {
        Socket broken = new Socket() {
            @Override
            public void setTcpNoDelay(boolean on) {
            }

            @Override
            public InputStream getInputStream() {
                throw new IllegalStateException("private marker");
            }
        };

        new Connection(broken, (head) -> null, (request, exchange) -> {
        }, ServerLimits.defaults(), this.log).serve();

        Assert.assertEquals("[A connection ended before its answer was complete]", this.log.text());
    }

}
