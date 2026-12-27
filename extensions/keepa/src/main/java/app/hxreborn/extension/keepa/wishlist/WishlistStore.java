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
import java.util.Collection;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.keepa.PatchSettings;

final class WishlistStore {

    static final String PREFERENCES_NAME = "hx_keepa_wishlist";

    private static final String LIST = "list";

    private static final String LAST_SYNC = "last_sync";

    private static final String ADDED = "added";

    private final SharedPreferences preferences;

    WishlistStore(Context context) {
        this.preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    Wishlist list() {
        try {
            JSONObject json = read(LIST);
            return (json != null) ? Wishlist.fromJson(json) : null;
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Saved wishlist is not readable");
            return null;
        }
    }

    void selectList(Wishlist list) throws JSONException {
        Wishlist current = list();
        SharedPreferences.Editor editor = this.preferences.edit().putString(LIST, list.toJson().toString());
        if (current == null || !current.id.equals(list.id)) {
            editor.remove(LAST_SYNC);
        }
        editor.apply();
    }

    void deselectList() {
        this.preferences.edit().remove(LIST).remove(LAST_SYNC).apply();
    }

    SyncResult lastSync() {
        try {
            JSONObject json = read(LAST_SYNC);
            return (json != null) ? SyncResult.fromJson(json) : null;
        } catch (JSONException | IllegalArgumentException ex) {
            Log.w(PatchSettings.LOG_TAG, "Saved wishlist sync result is not readable");
            return null;
        }
    }

    void saveLastSync(SyncResult result) throws JSONException {
        this.preferences.edit().putString(LAST_SYNC, result.toJson().toString()).apply();
    }

    List<AddedProduct> added() throws JSONException {
        List<AddedProduct> products = new ArrayList<>();
        JSONArray array = new JSONArray(this.preferences.getString(ADDED, "[]"));
        for (int index = 0; index < array.length(); index++) {
            products.add(AddedProduct.fromJson(array.getJSONObject(index)));
        }
        return products;
    }

    void saveAdded(Collection<AddedProduct> products) throws JSONException {
        JSONArray array = new JSONArray();
        for (AddedProduct product : products) {
            array.put(product.toJson());
        }
        this.preferences.edit().putString(ADDED, array.toString()).apply();
    }

    private JSONObject read(String key) throws JSONException {
        String json = this.preferences.getString(key, null);
        return (json != null) ? new JSONObject(json) : null;
    }

}
