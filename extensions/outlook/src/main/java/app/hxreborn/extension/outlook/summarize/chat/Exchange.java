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

import java.util.ArrayList;
import java.util.List;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.message.PlainText;

public final class Exchange {

    static final int MAX_BODY_CHARS = 16 * 1024;

    static final String HIDDEN_AUTHORIZATION = "Authorization: Bearer <redacted>";

    static final int NOT_REPORTED = -1;

    private static final int JSON_INDENT = 2;

    private static final String ESCAPED_SLASH = "\\/";

    final List<String> requestHeaders = new ArrayList<>();

    final List<String> responseHeaders = new ArrayList<>();

    String method = "";

    String url = "";

    String requestBody = "";

    int status;

    String statusMessage = "";

    String responseBody = "";

    int responseChars;

    long durationMs = NOT_REPORTED;

    int promptTokens = NOT_REPORTED;

    int completionTokens = NOT_REPORTED;

    int totalTokens = NOT_REPORTED;

    int reasoningTokens = NOT_REPORTED;

    private final List<String> hiddenValues = new ArrayList<>();

    public boolean wasSent() {
        return !this.method.isEmpty();
    }

    public boolean hasResponse() {
        return this.status > 0;
    }

    public boolean isResponseTruncated() {
        return this.responseChars > this.responseBody.length();
    }

    void setRequestBody(String raw, String apiKey) {
        this.requestBody = PlainText.prefix(readable(raw, apiKey), MAX_BODY_CHARS);
    }

    void setResponseBody(String raw, String apiKey) {
        String text = readable(raw, apiKey);
        this.responseChars = text.length();
        this.responseBody = PlainText.prefix(text, MAX_BODY_CHARS);
    }

    void hideValues(List<String> values) {
        this.hiddenValues.clear();
        this.hiddenValues.addAll(values);
    }

    public String redactSecrets(String text, String apiKey) {
        String redacted = redact(text, apiKey);
        for (String value : this.hiddenValues) {
            redacted = replaceSecret(redacted, value, ChatClient.REDACTED_QUERY_VALUE);
        }
        return redacted;
    }

    void setUsage(JSONObject usage) {
        if (usage == null) {
            return;
        }
        this.promptTokens = usage.optInt("prompt_tokens", this.promptTokens);
        this.completionTokens = usage.optInt("completion_tokens", this.completionTokens);
        this.totalTokens = usage.optInt("total_tokens", this.totalTokens);
        JSONObject details = usage.optJSONObject("completion_tokens_details");
        if (details != null) {
            this.reasoningTokens = details.optInt("reasoning_tokens", this.reasoningTokens);
        }
    }

    public static String redact(String text, String apiKey) {
        return replaceSecret(text, apiKey, ChatClient.REDACTED_KEY);
    }

    private static String replaceSecret(String text, String secret, String replacement) {
        if (secret.isEmpty()) {
            return text;
        }
        String quoted = JSONObject.quote(secret);
        String escaped = quoted.substring(1, quoted.length() - 1);
        return text.replace(secret, replacement)
            .replace(escaped, replacement)
            .replace(escaped.replace(ESCAPED_SLASH, "/"), replacement);
    }

    private String readable(String raw, String apiKey) {
        return redactSecrets(prettyJson(raw), apiKey);
    }

    private static String prettyJson(String raw) {
        String trimmed = raw.trim();
        if (trimmed.length() > MAX_BODY_CHARS || !JsonDepth.isWithinLimit(trimmed)) {
            return raw;
        }
        try {
            if (trimmed.startsWith("{")) {
                return new JSONObject(trimmed).toString(JSON_INDENT).replace(ESCAPED_SLASH, "/");
            }
            if (trimmed.startsWith("[")) {
                return new JSONArray(trimmed).toString(JSON_INDENT).replace(ESCAPED_SLASH, "/");
            }
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Test exchange body is not JSON");
        }
        return raw;
    }

    public String requestText() {
        StringBuilder text = new StringBuilder(this.method).append(' ').append(this.url);
        for (String header : this.requestHeaders) {
            text.append('\n').append(header);
        }
        if (!this.requestBody.isEmpty()) {
            text.append("\n\n").append(this.requestBody);
        }
        return text.toString();
    }

    public String responseText() {
        StringBuilder text = new StringBuilder("HTTP ").append(this.status);
        if (!this.statusMessage.isEmpty()) {
            text.append(' ').append(this.statusMessage);
        }
        for (String header : this.responseHeaders) {
            text.append('\n').append(header);
        }
        if (!this.responseBody.isEmpty()) {
            text.append("\n\n").append(this.responseBody);
        }
        return text.toString();
    }

    public int status() {
        return this.status;
    }

    public String responseBody() {
        return this.responseBody;
    }

    public int responseChars() {
        return this.responseChars;
    }

    public long durationMs() {
        return this.durationMs;
    }

    public int promptTokens() {
        return this.promptTokens;
    }

    public int completionTokens() {
        return this.completionTokens;
    }

    public int reasoningTokens() {
        return this.reasoningTokens;
    }

    public int totalTokens() {
        return this.totalTokens;
    }

    public int tokenTotal() {
        if (this.totalTokens >= 0) {
            return this.totalTokens;
        }
        if (this.promptTokens < 0 && this.completionTokens < 0) {
            return NOT_REPORTED;
        }
        return Math.max(this.promptTokens, 0) + Math.max(this.completionTokens, 0);
    }

}
