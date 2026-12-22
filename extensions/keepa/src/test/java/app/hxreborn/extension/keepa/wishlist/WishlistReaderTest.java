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
package app.hxreborn.extension.keepa.wishlist;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import android.os.Looper;
import android.webkit.WebView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class WishlistReaderTest implements ReadListener {

    private static final Wishlist LIST = new Wishlist(1, "LIST000001", "Gifts", 0);

    private final List<SyncStatus> reads = new ArrayList<>();

    @Override
    public void onProgress(int products) {
    }

    @Override
    public void onRead(WishlistRead read) {
        this.reads.add(read.status);
    }

    @Test
    public void aMinuteWithoutProductsIsUnreadable() {
        WishlistReader reader = new WishlistReader(RuntimeEnvironment.getApplication());
        reader.read(LIST, this);

        Shadows.shadowOf(Looper.getMainLooper()).idleFor(59, TimeUnit.SECONDS);
        assertTrue(this.reads.isEmpty());
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(1, TimeUnit.SECONDS);

        assertEquals(List.of(SyncStatus.LIST_UNREADABLE), this.reads);
    }

    @Test
    public void aGoneRendererIsUnreadableAndHandled() {
        WishlistReader reader = new WishlistReader(RuntimeEnvironment.getApplication());
        reader.read(LIST, this);

        boolean handled = reader.onRenderProcessGone(new WebView(RuntimeEnvironment.getApplication()), null);

        assertTrue(handled);
        assertEquals(List.of(SyncStatus.LIST_UNREADABLE), this.reads);
    }

}
