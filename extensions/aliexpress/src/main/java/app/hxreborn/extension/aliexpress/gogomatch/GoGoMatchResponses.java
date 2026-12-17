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
package app.hxreborn.extension.aliexpress.gogomatch;

import org.json.JSONException;
import org.json.JSONObject;

final class GoGoMatchResponses {

    static final String NOT_CONFIRMED = "Not confirmed: unexpected reply";

    static final String CHECKED_IN = "Checked in";

    private static final String CHECK_IN_STATE = "signDTO";

    private GoGoMatchResponses() {
    }

    static JSONObject parse(Object response) {
        if (!(response instanceof String)) {
            return null;
        }
        try {
            return new JSONObject((String) response);
        } catch (JSONException ex) {
            return null;
        }
    }

    static JSONObject checkInState(JSONObject list) {
        return (list != null) ? list.optJSONObject(CHECK_IN_STATE) : null;
    }

    static boolean checkedInToday(JSONObject state) {
        return state.optBoolean("isSignToday");
    }

    static String checkInSummary(JSONObject checkIn) {
        return (checkIn != null && checkIn.optBoolean("signSuccess")) ? CHECKED_IN : NOT_CONFIRMED;
    }

}
