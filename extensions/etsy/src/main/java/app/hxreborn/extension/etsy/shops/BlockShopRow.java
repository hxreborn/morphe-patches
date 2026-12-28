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

import kotlin.jvm.functions.Function0;

@SuppressWarnings("unused")
public final class BlockShopRow implements Function0<Object> {

    private final long shopId;

    private final Function0<?> closeMenu;

    private BlockShopRow(long shopId, Function0<?> closeMenu) {
        this.shopId = shopId;
        this.closeMenu = closeMenu;
    }

    public static BlockShopRow create(Object topBar, Function0<?> closeMenu) {
        long shopId = topBarShopId(topBar);
        return (shopId != ShopBlocking.UNKNOWN_SHOP) ? new BlockShopRow(shopId, closeMenu) : null;
    }

    public String label() {
        return ShopBlocking.isBlocked(this.shopId) ? "Unblock shop" : "Block shop";
    }

    public Object icon() {
        return iconNamed(ShopBlocking.isBlocked(this.shopId) ? "eye" : "eyeoff");
    }

    @Override
    public Object invoke() {
        this.closeMenu.invoke();
        ShopBlocking.toggle(this.shopId);
        return null;
    }

    private static long topBarShopId(Object topBar) {
        return ShopBlocking.UNKNOWN_SHOP;
    }

    private static Object iconNamed(String name) {
        return null;
    }

}
