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
package hx.gateway;

import org.json.JSONException;
import org.json.JSONObject;

final class GuestLogin {

    final String token;

    final String deviceId;

    final String replacedToken;

    private GuestLogin(String token, String deviceId, String replacedToken) {
        this.token = token;
        this.deviceId = deviceId;
        this.replacedToken = replacedToken;
    }

    static GuestLogin parse(String user, String deviceId, String replacedToken) throws JSONException {
        JSONObject guest = new JSONObject(user);
        if (guest.getInt("userType") != GuestAccount.USER_TYPE) {
            throw new JSONException("not a guest");
        }
        return new GuestLogin(guest.getString("token"), deviceId, replacedToken);
    }

}
