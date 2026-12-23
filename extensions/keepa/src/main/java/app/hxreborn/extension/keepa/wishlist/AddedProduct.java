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

final class AddedProduct {

    final String asin;

    final long createDate;

    final String listId;

    final String itemId;

    AddedProduct(String asin, long createDate, String listId, String itemId) {
        this.asin = asin;
        this.createDate = createDate;
        this.listId = listId;
        this.itemId = itemId;
    }

    static AddedProduct fromJson(JSONObject json) throws JSONException {
        return new AddedProduct(json.getString("asin"), json.getLong("createDate"), json.getString("listId"),
                json.getString("itemId"));
    }

    JSONObject toJson() throws JSONException {
        return new JSONObject().put("asin", this.asin)
            .put("createDate", this.createDate)
            .put("listId", this.listId)
            .put("itemId", this.itemId);
    }

}
