/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.aliexpress.coins;

import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.aliexpress.rewards.RequestFailure;

enum CheckInOutcome {

    COLLECTED("Collected"), ALREADY_COLLECTED("Already collected earlier today"),
    NOT_CONFIRMED("Not confirmed: unexpected reply"), NOT_SIGNED_IN(RequestFailure.SIGN_IN_NEEDED.summary),
    FAILED(RequestFailure.CONNECTION.summary), STOPPED_IN_BACKGROUND(RequestFailure.IN_BACKGROUND.summary),
    TURNED_OFF(RequestFailure.TURNED_OFF.summary);

    private static final String[] RESULT_PATH = { "data", "data" };

    final String summary;

    CheckInOutcome(String summary) {
        this.summary = summary;
    }

    boolean stopped() {
        return RequestFailure.isStop(this.summary);
    }

    static CheckInOutcome of(Object response) {
        if (response == RequestFailure.SIGN_IN_NEEDED) {
            return NOT_SIGNED_IN;
        }
        if (response == RequestFailure.IN_BACKGROUND) {
            return STOPPED_IN_BACKGROUND;
        }
        if (response == RequestFailure.TURNED_OFF) {
            return TURNED_OFF;
        }
        if (!(response instanceof String)) {
            return FAILED;
        }
        JSONObject result;
        try {
            result = new JSONObject((String) response);
        } catch (JSONException ex) {
            return NOT_CONFIRMED;
        }
        for (String key : RESULT_PATH) {
            if (result.has("signSuccess") || result.has("todayAlreadySign")) {
                break;
            }
            JSONObject nested = result.optJSONObject(key);
            if (nested == null) {
                break;
            }
            result = nested;
        }
        if (result.optBoolean("signSuccess")) {
            return COLLECTED;
        }
        if (result.optBoolean("todayAlreadySign")) {
            return ALREADY_COLLECTED;
        }
        return NOT_CONFIRMED;
    }

}
