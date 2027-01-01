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
package app.hxreborn.extension.peppedia.premium;

import java.nio.charset.StandardCharsets;

import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class SubscriptionStatus {

    private static final String LOG_TAG = "hxPeppedia";

    private static final String INTRO_ELIGIBLE = "introEligible";

    private static final String STATUS = "status";

    private static final int MAX_RESPONSE_BYTES = 16 * 1024;

    private SubscriptionStatus() {
    }

    public static byte[] grantPremium(byte[] response) {
        if (response == null || response.length > MAX_RESPONSE_BYTES) {
            return response;
        }
        String body = new String(response, StandardCharsets.UTF_8);
        if (!body.contains(INTRO_ELIGIBLE)) {
            return response;
        }
        try {
            JSONObject subscription = new JSONObject(body);
            if (!subscription.has(STATUS)) {
                return response;
            }
            subscription.put(STATUS, "premium").put("expiresAt", JSONObject.NULL);
            return subscription.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException ex) {
            Log.w(LOG_TAG, "Cannot parse the subscription status");
            return response;
        }
    }

}
