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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.util.List;

final class ToolFixtures {

    static final String WEATHER = "{\"type\":\"function\",\"function\":{\"name\":\"get_weather\","
            + "\"description\":\"Reads the weather.\",\"parameters\":{\"type\":\"object\"},\"strict\":true}}";

    static final String CLOCK = "{\"type\":\"function\",\"function\":{\"name\":\"get_time\"}}";

    static final String TOOLS = "\"tools\":[" + WEATHER + "," + CLOCK + "]";

    static final String WEATHER_CALL = "{\"name\":\"get_weather\",\"arguments\":{\"city\":\"Oslo\"}}";

    static final String CLOCK_CALL = "{\"name\":\"get_time\",\"arguments\":{}}";

    private ToolFixtures() {
    }

    static ToolOptions options(boolean parallelCalls) {
        ToolDefinition weather = new ToolDefinition("get_weather", "Reads the weather.", "{\"type\":\"object\"}");
        ToolDefinition clock = new ToolDefinition("get_time", "", "{}");
        return new ToolOptions(List.of(weather, clock), false, null, parallelCalls);
    }

    static String block(String... calls) {
        return "<<<TOOL_CALLS>>>\n{\"calls\":[" + String.join(",", calls) + "]}\n<<<END_TOOL_CALLS>>>";
    }

}
