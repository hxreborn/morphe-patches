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
package app.hxreborn.extension.deepseek.statistics;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.PatchSettings;

final class FragmentText {

    private static final String TYPE = "type";

    private static final String CONTENT = "content";

    private static final String REQUEST = "REQUEST";

    private static final String RESPONSE = "RESPONSE";

    private static final String TEMPLATE_RESPONSE = "TEMPLATE_RESPONSE";

    private static final String THINK = "THINK";

    private FragmentText() {
    }

    static FragmentCharacters characters(String fragmentsJson, boolean fromUser) {
        if (fragmentsJson == null) {
            return FragmentCharacters.NONE;
        }
        try {
            return count(new JSONArray(fragmentsJson), fromUser);
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading chat fragments failed");
            return FragmentCharacters.NONE;
        }
    }

    private static FragmentCharacters count(JSONArray fragments, boolean fromUser) {
        long request = 0;
        long response = 0;
        long template = 0;
        long reasoning = 0;
        boolean hasResponse = false;
        for (int index = 0; index < fragments.length(); index++) {
            JSONObject fragment = fragments.optJSONObject(index);
            if (fragment == null) {
                continue;
            }
            long length = contentLength(fragment);
            String type = fragment.optString(TYPE);
            if (REQUEST.equals(type)) {
                request += length;
            } else if (RESPONSE.equals(type)) {
                response += length;
                hasResponse = true;
            } else if (TEMPLATE_RESPONSE.equals(type)) {
                template += length;
            } else if (THINK.equals(type)) {
                reasoning += length;
            }
        }
        long replyText = hasResponse ? response : template;
        return new FragmentCharacters(fromUser ? request : replyText, fromUser ? 0 : reasoning);
    }

    private static long contentLength(JSONObject fragment) {
        Object content = fragment.opt(CONTENT);
        if (!(content instanceof String)) {
            return 0;
        }
        String text = (String) content;
        return text.codePointCount(0, text.length());
    }

}
