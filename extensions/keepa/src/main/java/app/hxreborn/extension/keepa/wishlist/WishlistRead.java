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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class WishlistRead {

    private static final String RUNNING = "running";

    private static final String COMPLETE = "complete";

    final SyncStatus status;

    final String name;

    final List<WishlistItem> items;

    WishlistRead(SyncStatus status, String name, List<WishlistItem> items) {
        this.status = status;
        this.name = name;
        this.items = items;
    }

    static WishlistRead refused(SyncStatus status) {
        return new WishlistRead(status, "", new ArrayList<>());
    }

    static boolean isRunning(JSONObject read) {
        return RUNNING.equals(read.optString("status"));
    }

    static WishlistRead fromJson(JSONObject read, String listId) throws JSONException {
        String status = read.getString("status");
        if (!COMPLETE.equals(status)) {
            return refused(refusal(status));
        }
        if (!listId.equals(read.getString("id"))) {
            return refused(SyncStatus.LIST_UNREADABLE);
        }
        List<WishlistItem> items = new ArrayList<>();
        JSONArray array = read.getJSONArray("items");
        for (int index = 0; index < array.length(); index++) {
            JSONObject item = array.getJSONObject(index);
            items.add(new WishlistItem(item.getString("id"), item.getString("asin")));
        }
        return new WishlistRead(SyncStatus.DONE, read.getString("name"), items);
    }

    private static SyncStatus refusal(String status) {
        switch (status) {
            case "signIn":
                return SyncStatus.AMAZON_SIGN_IN;
            case "captcha":
                return SyncStatus.AMAZON_CAPTCHA;
            case "empty":
                return SyncStatus.LIST_EMPTY;
            default:
                return SyncStatus.LIST_UNREADABLE;
        }
    }

}
