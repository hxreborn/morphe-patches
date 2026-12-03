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
package app.hxreborn.extension.aliexpress.spin;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class SpinResponses {

    static final String NOT_CONFIRMED = "Not confirmed: unexpected reply";

    static final String WON = "Won ";

    static final String WON_A_PRIZE = WON + "a prize";

    private static final String GAME_POINTS_PRIZE_NAME = "game.record.game.points";

    private SpinResponses() {
    }

    static JSONObject result(Object response) {
        if (!(response instanceof String)) {
            return null;
        }
        try {
            return new JSONObject((String) response).optJSONObject("result");
        } catch (JSONException ex) {
            return null;
        }
    }

    static boolean spinAvailable(JSONObject home) {
        JSONObject lottery = home.optJSONObject("lotteryDTO");
        return lottery != null && lottery.optBoolean("canLottery");
    }

    static String prizeSummary(JSONObject home, JSONObject prize) {
        if (!prize.has("prizeId")) {
            return NOT_CONFIRMED;
        }
        int points = prize.optInt("prizeAmount");
        if (points > 0 && paysGamePoints(home, prize.optLong("prizeId"))) {
            return WON + points + ((points == 1) ? " game point" : " game points");
        }
        return WON_A_PRIZE;
    }

    static boolean isPrize(String summary) {
        return summary.startsWith(WON);
    }

    private static boolean paysGamePoints(JSONObject home, long prizeId) {
        JSONObject lottery = home.optJSONObject("lotteryDTO");
        JSONArray prizes = (lottery != null) ? lottery.optJSONArray("lotteryConfigs") : null;
        if (prizes == null) {
            return false;
        }
        for (int index = 0; index < prizes.length(); index++) {
            JSONObject configured = prizes.optJSONObject(index);
            if (configured != null && configured.optLong("prizeId") == prizeId) {
                return GAME_POINTS_PRIZE_NAME.equals(configured.optString("prizeName"));
            }
        }
        return false;
    }

}
