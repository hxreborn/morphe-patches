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
package app.hxreborn.extension.outlook.summarize.chat;

import org.json.JSONException;
import org.json.JSONObject;

public final class SavedTurn {

    private static final String QUESTION_FIELD = "question";

    private static final String ANSWER_FIELD = "answer";

    private final String question;

    private final String answer;

    public SavedTurn(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    static SavedTurn fromJson(JSONObject json) {
        String answer = json.optString(ANSWER_FIELD);
        if (answer.isEmpty()) {
            return null;
        }
        String question = json.has(QUESTION_FIELD) ? json.optString(QUESTION_FIELD) : null;
        return new SavedTurn(question, answer);
    }

    JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject().put(ANSWER_FIELD, this.answer);
        if (this.question != null) {
            json.put(QUESTION_FIELD, this.question);
        }
        return json;
    }

    public String question() {
        return this.question;
    }

    public String answer() {
        return this.answer;
    }

}
