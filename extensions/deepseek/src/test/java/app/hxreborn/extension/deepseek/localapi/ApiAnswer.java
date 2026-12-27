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
package app.hxreborn.extension.deepseek.localapi;

import org.json.JSONException;
import org.json.JSONObject;

final class ApiAnswer {

    final int status;

    final String retryAfter;

    final String body;

    ApiAnswer(int status, String retryAfter, String body) {
        this.status = status;
        this.retryAfter = retryAfter;
        this.body = body;
    }

    JSONObject json() throws JSONException {
        return new JSONObject(this.body);
    }

    String errorCode() throws JSONException {
        return json().getJSONObject("error").getString("code");
    }

    JSONObject message() throws JSONException {
        return json().getJSONArray("choices").getJSONObject(0).getJSONObject("message");
    }

}
