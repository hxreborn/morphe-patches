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
package hx.premium;

import android.util.Log;
import hx.rewrite.JsonTree;
import hx.util.Logs;
import org.json.JSONException;
import org.json.JSONObject;

public final class MemberInfoRewriter {

    private static final int DAYS_LEFT = 9999;

    private static final String EXPIRY_DATE = "2099-12-31";

    private MemberInfoRewriter() {
    }

    public static String rewrite(String body) {
        try {
            JSONObject root = new JSONObject(body);
            return JsonTree.rewriteObjects(root, MemberInfoRewriter::extendMembership) ? root.toString() : body;
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "member info not rewritten: " + ex.getMessage());
            return body;
        }
    }

    private static boolean extendMembership(JSONObject node) throws JSONException {
        if (!node.has("daysLeft") || !node.has("memberType") || !node.has("expiryDate")) {
            return false;
        }
        node.put("daysLeft", DAYS_LEFT);
        node.put("expiryDate", EXPIRY_DATE);
        return true;
    }

}
