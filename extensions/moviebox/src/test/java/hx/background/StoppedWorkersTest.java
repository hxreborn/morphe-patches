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
package hx.background;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class StoppedWorkersTest {

    private static final String PUSH_WORKER = "com.transsion.mpush.core.trigger.PushWorker";

    private static final String EXIT_CHECK_WORKER = "com.wecloud.load.lib.ExitCheckWorker";

    @Test
    public void readsOneWorkerPerLine() throws IOException {
        Assertions.assertThat(StoppedWorkers.parse(asset(PUSH_WORKER + "\n" + EXIT_CHECK_WORKER + "\n")))
            .containsExactly(PUSH_WORKER, EXIT_CHECK_WORKER);
    }

    @Test
    public void skipsBlankLinesAndSurroundingSpaces() throws IOException {
        Assertions.assertThat(StoppedWorkers.parse(asset("\n  " + PUSH_WORKER + "  \n\n")))
            .containsExactly(PUSH_WORKER);
    }

    @Test
    public void rejectsAnAssetWithoutWorkers() {
        Assertions.assertThatThrownBy(() -> StoppedWorkers.parse(asset("\n \n"))).isInstanceOf(IOException.class);
    }

    private static InputStream asset(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

}
