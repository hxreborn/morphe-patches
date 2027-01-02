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
package hx.dash;

import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class PlayedBlocks {

    public static final int KEPT_BLOCKS = 16;

    static final int BLOCK_BYTES = 1024 * 1024;

    private static final long IDLE_THREAD_SECONDS = 30L;

    private final ThreadPoolExecutor reads = new ThreadPoolExecutor(KEPT_BLOCKS, KEPT_BLOCKS, IDLE_THREAD_SECONDS,
            TimeUnit.SECONDS, new LinkedBlockingQueue<>());

    private final Map<String, Future<byte[]>> blocks;

    public PlayedBlocks(Map<String, Future<byte[]>> blocks) {
        this.blocks = blocks;
        this.reads.allowCoreThreadTimeOut(true);
    }

    synchronized Future<byte[]> read(String key, Callable<byte[]> reader) {
        Future<byte[]> block = this.blocks.get(key);
        if (block == null) {
            block = this.reads.submit(() -> readOrForget(key, reader));
            this.blocks.put(key, block);
        }
        return block;
    }

    private byte[] readOrForget(String key, Callable<byte[]> reader) throws Exception {
        boolean completed = false;
        try {
            byte[] bytes = reader.call();
            completed = true;
            return bytes;
        } finally {
            if (!completed) {
                forget(key);
            }
        }
    }

    private synchronized void forget(String key) {
        this.blocks.remove(key);
    }

}
