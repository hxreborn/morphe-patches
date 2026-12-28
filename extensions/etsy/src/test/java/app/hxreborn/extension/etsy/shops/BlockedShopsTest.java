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
package app.hxreborn.extension.etsy.shops;

import java.util.ArrayList;
import java.util.Arrays;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class BlockedShopsTest {

    private static final long RESELLER = 11L;

    private static final long POTTER = 22L;

    private static final ShopIdReader LISTING_IS_ITS_SHOP_ID = (listing) -> (Long) listing;

    private SharedPreferences preferences;

    private BlockedShops blockedShops;

    @Before
    public void createBlockedShops() {
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences("blocked_shops_test", Context.MODE_PRIVATE);
        this.blockedShops = new BlockedShops(this.preferences);
    }

    @Test
    public void blocksNoShopAtFirst() {
        Assert.assertFalse(this.blockedShops.contains(RESELLER));
    }

    @Test
    public void togglingBlocksOnlyThatShop() {
        boolean blocked = this.blockedShops.toggle(RESELLER);

        Assert.assertTrue(blocked);
        Assert.assertTrue(this.blockedShops.contains(RESELLER));
        Assert.assertFalse(this.blockedShops.contains(POTTER));
    }

    @Test
    public void togglingAgainUnblocksTheShop() {
        this.blockedShops.toggle(RESELLER);

        boolean blocked = this.blockedShops.toggle(RESELLER);

        Assert.assertFalse(blocked);
        Assert.assertFalse(this.blockedShops.contains(RESELLER));
    }

    @Test
    public void keepsBlockedShopsAfterARestart() {
        this.blockedShops.toggle(RESELLER);
        this.blockedShops.toggle(POTTER);

        BlockedShops restarted = new BlockedShops(this.preferences);

        Assert.assertTrue(restarted.contains(RESELLER));
        Assert.assertTrue(restarted.contains(POTTER));
    }

    @Test
    public void removesListingsOfBlockedShopsInOrder() {
        this.blockedShops.toggle(RESELLER);
        ArrayList<Long> listings = new ArrayList<>(Arrays.asList(POTTER, RESELLER, 33L, RESELLER));

        ArrayList<?> kept = this.blockedShops.removeListings(listings, LISTING_IS_ITS_SHOP_ID);

        Assert.assertEquals(Arrays.asList(POTTER, 33L), kept);
    }

    @Test
    public void leavesTheListAloneWithoutBlockedShops() {
        ArrayList<Long> listings = new ArrayList<>(Arrays.asList(POTTER, RESELLER));

        ArrayList<?> kept = this.blockedShops.removeListings(listings, LISTING_IS_ITS_SHOP_ID);

        Assert.assertSame(listings, kept);
    }

}
