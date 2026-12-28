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

import android.app.Application;
import android.content.Context;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class ShopBlocking {

    static final long UNKNOWN_SHOP = 0;

    private static final String PREFERENCES_NAME = "hx_etsy_blocked_shops";

    private static Application application;

    private static BlockedShops blockedShops;

    private ShopBlocking() {
    }

    public static void attach(Application host) {
        application = host;
        blockedShops = new BlockedShops(host.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE));
    }

    public static ArrayList<?> removeBlockedListings(ArrayList<?> listings) {
        return blockedShops.removeListings(listings, ShopBlocking::listingShopId);
    }

    static boolean isBlocked(long shopId) {
        return blockedShops.contains(shopId);
    }

    static void toggle(long shopId) {
        String message = blockedShops.toggle(shopId) ? "Shop blocked" : "Shop unblocked";
        Toast.makeText(application, message, Toast.LENGTH_SHORT).show();
    }

    private static long listingShopId(Object listing) {
        return UNKNOWN_SHOP;
    }

}
