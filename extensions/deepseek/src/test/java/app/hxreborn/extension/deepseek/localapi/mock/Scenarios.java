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
package app.hxreborn.extension.deepseek.localapi.mock;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hxreborn.extension.deepseek.localapi.host.CapturedStreams;

final class Scenarios {

    private static final Pattern NAME_LINE = Pattern.compile("(?m)^scenario: ([a-z_]+)$");

    private static final String TOOL_RESULT = "\n<tool>\n";

    private static final int TOKEN_CHARS = 6;

    private static final long SLOW_FIRST_BYTE_MS = 1_500L;

    private static final String BLOCK_START = "<<<TOOL_CALLS>>>\n";

    private static final String BLOCK_END = "\n<<<END_TOOL_CALLS>>>";

    private static final String WEATHER = "{\"name\":\"get_weather\",\"arguments\":{\"city\":\"Lisbon\"}}";

    private static final String TIME = "{\"name\":\"get_time\",\"arguments\":{\"zone\":\"Europe/Lisbon\"}}";

    private static final String UNKNOWN = "{\"name\":\"delete_all\",\"arguments\":{}}";

    private static final String FAILED = "{\"code\":50000,\"msg\":\"\",\"data\":null}";

    private static final String SIGNED_OUT = "{\"code\":40003,\"msg\":\"\",\"data\":null}";

    private static final String CAPTCHA = "{\"code\":40303,\"msg\":\"\",\"data\":null}";

    private Scenarios() {
    }

    static String nameIn(String prompt) {
        String name = "plain";
        int end = 0;
        Matcher line = NAME_LINE.matcher(prompt);
        while (line.find()) {
            name = line.group(1);
            end = line.end();
        }
        return (prompt.indexOf(TOOL_RESULT, end) >= 0) ? "tool_after_result" : name;
    }

    static long delayMs(String name) {
        return name.startsWith("slow_") ? SLOW_FIRST_BYTE_MS : 0L;
    }

    static String answer(String name) {
        switch (name) {
            case "plain":
            case "slow_first_byte":
                return CapturedStreams.PLAIN;
            case "thinking":
                return CapturedStreams.THINKING;
            case "tool_one":
                return AnswerStream.finished(block(WEATHER), TOKEN_CHARS);
            case "tool_two":
                return AnswerStream.finished(block(WEATHER + "," + TIME), TOKEN_CHARS);
            case "tool_text_then_call":
                return AnswerStream.finished("I will check the weather.\n" + block(WEATHER), TOKEN_CHARS);
            case "tool_split":
                return AnswerStream.finished("a << b <<<TOOL " + block(WEATHER), 1);
            case "tool_bad_json":
                return AnswerStream.finished(block(WEATHER.substring(0, WEATHER.length() - 1)), TOKEN_CHARS);
            case "tool_unknown_name":
                return AnswerStream.finished(block(UNKNOWN), TOKEN_CHARS);
            case "tool_after_result":
                return AnswerStream.finished("It is 19 degrees in Lisbon.", TOKEN_CHARS);
            case "counting":
                return AnswerStream.finished("one two three four", TOKEN_CHARS);
            case "json_fenced":
                return AnswerStream.finished("```json\n{\"city\": \"Lisbon\"}\n```", TOKEN_CHARS);
            case "signed_out":
                return SIGNED_OUT;
            case "slow_captcha":
                return CAPTCHA;
            case "failure":
            case "slow_failure":
                return FAILED;
            case "cut":
                return AnswerStream.cut(BLOCK_START + "{\"calls\":[" + WEATHER + "]}", TOKEN_CHARS);
            default:
                throw new IllegalArgumentException("Unknown scenario " + name);
        }
    }

    private static String block(String calls) {
        return BLOCK_START + "{\"calls\":[" + calls + "]}" + BLOCK_END;
    }

}
