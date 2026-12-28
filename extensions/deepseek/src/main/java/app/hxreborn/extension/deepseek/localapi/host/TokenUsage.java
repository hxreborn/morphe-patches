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
package app.hxreborn.extension.deepseek.localapi.host;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;

final class TokenUsage {

    private static final Pattern QUANTITY = Pattern.compile("(\\d{1,3}(?:,\\d{3}){1,2}|\\d{1,9}) tokens?");

    private static final ChatUsage UNKNOWN = new ChatUsage(ChatUsage.UNKNOWN, ChatUsage.UNKNOWN, ChatUsage.UNKNOWN);

    private TokenUsage() {
    }

    static ChatUsage of(JSONObject breakdown) {
        List<Integer> input = new ArrayList<>();
        List<Integer> output = new ArrayList<>();
        JSONArray sections = arrayOrEmpty(breakdown, "sections");
        for (int section = 0; section < sections.length(); section++) {
            JSONArray items = arrayOrEmpty(sections.optJSONObject(section), "items");
            for (int index = 0; index < items.length(); index++) {
                if (!addTokens(items.optJSONObject(index), input, output)) {
                    return UNKNOWN;
                }
            }
        }
        long prompt = sum(input);
        long completion = sum(output);
        if (input.isEmpty() || output.isEmpty() || prompt + completion > Integer.MAX_VALUE) {
            return UNKNOWN;
        }
        return new ChatUsage((int) prompt, (int) completion, (int) (prompt + completion));
    }

    private static boolean addTokens(JSONObject item, List<Integer> input, List<Integer> output) {
        if (item == null) {
            return false;
        }
        Matcher quantity = QUANTITY.matcher(JsonText.stringOrEmpty(item, "quantity"));
        if (!quantity.matches()) {
            return false;
        }
        int tokens = Integer.parseInt(quantity.group(1).replace(",", ""));
        switch (JsonText.stringOrEmpty(item, "title")) {
            case "Input":
                return input.add(tokens);
            case "Output":
                return output.add(tokens);
            default:
                return false;
        }
    }

    private static long sum(List<Integer> values) {
        long sum = 0L;
        for (int value : values) {
            sum += value;
        }
        return sum;
    }

    private static JSONArray arrayOrEmpty(JSONObject object, String name) {
        JSONArray array = (object != null) ? object.optJSONArray(name) : null;
        return (array != null) ? array : new JSONArray();
    }

}
