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

import org.json.JSONException;
import org.json.JSONObject;

final class Wishlist {

    static final String LISTS_PATH = "/hz/wishlist/ls";

    private static final String READ_FILTER = "?filter=unpurchased&sort=date-added";

    final int domain;

    final String id;

    final String name;

    final int products;

    Wishlist(int domain, String id, String name, int products) {
        this.domain = domain;
        this.id = id;
        this.name = name;
        this.products = products;
    }

    static Wishlist fromJson(JSONObject json) throws JSONException {
        return new Wishlist(json.getInt("domain"), json.getString("id"), json.getString("name"),
                json.getInt("products"));
    }

    JSONObject toJson() throws JSONException {
        return new JSONObject().put("domain", this.domain)
            .put("id", this.id)
            .put("name", this.name)
            .put("products", this.products);
    }

    Wishlist withContents(String currentName, int currentProducts) {
        return new Wishlist(this.domain, this.id, currentName, currentProducts);
    }

    String path() {
        return LISTS_PATH + "/" + this.id;
    }

    String readAddress() {
        return AmazonSite.address(this.domain, path()) + READ_FILTER;
    }

}
