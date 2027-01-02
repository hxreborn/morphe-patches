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
package app.hxreborn.extension.aliexpress.coins;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class CheckInRewards {

    private static final String COINS_PRIZE_TYPE = "coins";

    private static final String STREAK_PLACEHOLDER = "{0}";

    private CheckInRewards() {
    }

    static int collectedCoins(Object signList) {
        JSONObject list = signListData(signList);
        return (list != null) ? todayCoins(list) : 0;
    }

    static long nextDayTime(Object signList) {
        JSONObject list = signListData(signList);
        return (list != null) ? list.optLong("tomorrowStartMills") : 0;
    }

    static String collectedSummary(int coins, Object signList) {
        String summary = "Collected " + coins + ((coins == 1) ? " coin" : " coins");
        JSONObject list = signListData(signList);
        String streak = (list != null) ? streak(list) : null;
        return (streak != null) ? summary + ", " + streak : summary;
    }

    private static JSONObject signListData(Object signList) {
        if (!(signList instanceof String)) {
            return null;
        }
        JSONObject data;
        try {
            data = new JSONObject((String) signList);
        } catch (JSONException ex) {
            return null;
        }
        while (!data.has("signQuerySequenceNodeList")) {
            data = data.optJSONObject("data");
            if (data == null) {
                return null;
            }
        }
        return data;
    }

    private static int todayCoins(JSONObject list) {
        JSONArray sequences = list.optJSONArray("signQuerySequenceNodeList");
        for (int sequence = 0; sequences != null && sequence < sequences.length(); sequence++) {
            JSONObject node = sequences.optJSONObject(sequence);
            JSONArray days = (node != null) ? node.optJSONArray("dailySignNodeList") : null;
            for (int day = 0; days != null && day < days.length(); day++) {
                JSONObject today = days.optJSONObject(day);
                if (today != null && today.has("calendarDayDistance") && today.optInt("calendarDayDistance") == 0) {
                    return coins(today);
                }
            }
        }
        return 0;
    }

    private static int coins(JSONObject day) {
        JSONArray results = day.optJSONArray("signResultList");
        JSONObject result = (results != null) ? results.optJSONObject(0) : null;
        JSONArray prizes = (result != null) ? result.optJSONArray("prizeInfoList") : null;
        for (int index = 0; prizes != null && index < prizes.length(); index++) {
            JSONObject prize = prizes.optJSONObject(index);
            if (prize != null && COINS_PRIZE_TYPE.equals(prize.optString("prizeType"))) {
                return prize.optInt("prizeAmount") * Math.max(1, prize.optInt("multiple", 1));
            }
        }
        return 0;
    }

    private static String streak(JSONObject list) {
        JSONObject info = list.optJSONObject("titleInfo");
        JSONObject title = (info != null) ? info.optJSONObject("mainTitle") : null;
        JSONArray values = (title != null) ? title.optJSONArray("variablelist") : null;
        String text = (title != null) ? title.optString("multilingualContent", null) : null;
        if (text == null || values == null || values.length() == 0 || !text.contains(STREAK_PLACEHOLDER)) {
            return null;
        }
        return text.replace(STREAK_PLACEHOLDER, values.optString(0));
    }

}
