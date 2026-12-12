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

    private static final String PROMPT_TOKENS_FIELD = "prompt_tokens";

    private static final String COMPLETION_TOKENS_FIELD = "completion_tokens";

    private static final String TOTAL_TOKENS_FIELD = "total_tokens";

    private final String question;

    private final String answer;

    private final TokenUsage usage;

    public SavedTurn(String question, String answer) {
        this(question, answer, TokenUsage.NONE);
    }

    public SavedTurn(String question, String answer, TokenUsage usage) {
        this.question = question;
        this.answer = answer;
        this.usage = usage;
    }

    static SavedTurn fromJson(JSONObject json) {
        String answer = json.optString(ANSWER_FIELD);
        if (answer.isEmpty()) {
            return null;
        }
        String question = json.has(QUESTION_FIELD) ? json.optString(QUESTION_FIELD) : null;
        TokenUsage usage = new TokenUsage(json.optInt(PROMPT_TOKENS_FIELD, Exchange.NOT_REPORTED),
                json.optInt(COMPLETION_TOKENS_FIELD, Exchange.NOT_REPORTED),
                json.optInt(TOTAL_TOKENS_FIELD, Exchange.NOT_REPORTED));
        return new SavedTurn(question, answer, usage);
    }

    JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject().put(ANSWER_FIELD, this.answer);
        if (this.question != null) {
            json.put(QUESTION_FIELD, this.question);
        }
        if (this.usage.isReported()) {
            json.put(PROMPT_TOKENS_FIELD, this.usage.promptTokens())
                .put(COMPLETION_TOKENS_FIELD, this.usage.completionTokens())
                .put(TOTAL_TOKENS_FIELD, this.usage.totalTokens());
        }
        return json;
    }

    public String question() {
        return this.question;
    }

    public String answer() {
        return this.answer;
    }

    public TokenUsage usage() {
        return this.usage;
    }

}
