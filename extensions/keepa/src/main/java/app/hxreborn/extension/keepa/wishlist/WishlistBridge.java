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

import java.util.HashMap;
import java.util.Map;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.webkit.ValueCallback;
import android.widget.Toast;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.keepa.PatchSettings;
import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

@SuppressWarnings("unused")
public final class WishlistBridge {

    private static final Map<String, KeepaReply> PENDING = new HashMap<>();

    private static final WishlistAutoSync AUTO_SYNC = new WishlistAutoSync(WishlistBridge::send);

    private static ValueCallback<String> keepa;

    private static int lastRequest;

    private WishlistBridge() {
    }

    public static void connect(ValueCallback<String> receiver) {
        keepa = receiver;
    }

    public static void autoSync(Context context) {
        AUTO_SYNC.startIfDue(context, new WishlistReader(context));
    }

    public static void answer(String id, String json) throws JSONException {
        KeepaReply reply = PENDING.remove(id);
        if (reply != null) {
            reply.onReply(new JSONObject(json));
        }
    }

    public static void select(Context context, String json) throws JSONException {
        JSONObject found = new JSONObject(json);
        int domain = AmazonSite.domainOf(Uri.parse(found.optString("address")).getHost());
        String id = found.optString("id");
        if (domain == 0 || id.isEmpty()) {
            Toast
                .makeText(context,
                        MenuStrings.text(context, "hx_keepa_wishlist_open_list_first", "Open one of your lists first"),
                        Toast.LENGTH_LONG)
                .show();
            return;
        }
        WishlistStore store = new WishlistStore(context);
        Wishlist current = store.list();
        int products = (current != null && current.id.equals(id)) ? current.products : 0;
        store.selectList(new Wishlist(domain, id, found.optString("name"), products));
        HostedComponents.startActivity(context, new Intent()
            .setClassName(context.getPackageName(), WishlistActivity.class.getName())
            .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
    }

    public static void deselect(Context context) {
        new WishlistStore(context).deselectList();
    }

    static boolean isConnected() {
        return keepa != null;
    }

    static void suspendKeepa(KeepaRequests requests) {
        requests.send("suspend", new JSONObject(), (reply) -> {
        });
    }

    static void send(String operation, JSONObject arguments, KeepaReply reply) {
        try {
            if (!isConnected()) {
                Log.w(PatchSettings.LOG_TAG, "Keepa is not connected to the wishlist sync");
                reply.onReply(new JSONObject().put("refused", "failed"));
                return;
            }
            String id = String.valueOf(++lastRequest);
            PENDING.put(id, reply);
            keepa.onReceiveValue(arguments.put("id", id).put("operation", operation).toString());
        } catch (JSONException ex) {
            throw new IllegalStateException("Cannot encode the request " + operation, ex);
        }
    }

}
