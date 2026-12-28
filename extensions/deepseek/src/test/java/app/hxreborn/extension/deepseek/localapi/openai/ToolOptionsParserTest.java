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

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

public final class ToolOptionsParserTest {

    @Test
    public void readsToolDefinition() throws ChatFailure {
        ToolOptions options = parse(ToolFixtures.TOOLS);

        ToolDefinition weather = options.tools.get(0);
        Assert.assertEquals("get_weather", weather.name);
        Assert.assertEquals("Reads the weather.", weather.description);
        Assert.assertEquals("{\"type\":\"object\"}", weather.parametersJson);
        Assert.assertEquals("", options.tools.get(1).description);
        Assert.assertEquals("{}", options.tools.get(1).parametersJson);
    }

    @Test
    public void leavesChoiceToModelByDefault() throws ChatFailure {
        for (String choice : new String[] { "", ",\"tool_choice\":null", ",\"tool_choice\":\"auto\"" }) {
            ToolOptions options = parse(ToolFixtures.TOOLS + choice);
            Assert.assertTrue(options.mayCall() && options.parallelCalls);
            Assert.assertFalse(options.callRequired);
        }
    }

    @Test
    public void readsRequiredChoice() throws ChatFailure {
        ToolOptions options = parse(ToolFixtures.TOOLS + ",\"tool_choice\":\"required\"");

        Assert.assertTrue(options.callRequired);
        Assert.assertNull(options.requiredTool);
    }

    @Test
    public void readsNamedChoice() throws ChatFailure {
        ToolOptions options = parse(ToolFixtures.TOOLS + "," + namedChoice("get_time"));

        Assert.assertTrue(options.callRequired);
        Assert.assertEquals("get_time", options.requiredTool);
    }

    @Test
    public void offersNoToolsForNone() throws ChatFailure {
        Assert.assertFalse(parse(ToolFixtures.TOOLS + ",\"tool_choice\":\"none\"").mayCall());
        Assert.assertFalse(parse("\"tool_choice\":\"none\"").mayCall());
    }

    @Test
    public void offersNoToolsForEmptyList() throws ChatFailure {
        Assert.assertFalse(parse("\"tools\":[],\"parallel_tool_calls\":true").mayCall());
        Assert.assertFalse(parse("\"tools\":null").mayCall());
    }

    @Test
    public void acceptsAutomaticChoiceWithoutTools() throws ChatFailure {
        for (String tools : new String[] { "", "\"tools\":null,", "\"tools\":[]," }) {
            Assert.assertFalse(parse(tools + "\"tool_choice\":\"auto\"").mayCall());
        }
    }

    @Test
    public void readsParallelSwitch() throws ChatFailure {
        Assert.assertFalse(parse(ToolFixtures.TOOLS + ",\"parallel_tool_calls\":false").parallelCalls);
        Assert.assertTrue(parse(ToolFixtures.TOOLS + ",\"parallel_tool_calls\":null").parallelCalls);
    }

    @Test
    public void refusesParallelSwitchThatIsNoBoolean() {
        assertRefused(ToolFixtures.TOOLS + ",\"parallel_tool_calls\":\"no\"", "parallel_tool_calls");
    }

    @Test
    public void refusesToolsThatAreNoArray() {
        assertRefused("\"tools\":{}", "tools must be an array");
    }

    @Test
    public void refusesUnknownToolType() {
        for (String tool : new String[] { "{\"type\":\"custom\",\"custom\":{\"name\":\"a\"}}",
                "{\"function\":{\"name\":\"a\"}}", "7" }) {
            assertRefused("\"tools\":[" + tool + "]", "tools[0]");
        }
    }

    @Test
    public void refusesToolWithoutFunction() {
        assertRefused("\"tools\":[{\"type\":\"function\",\"name\":\"a\"}]", "tools[0].function");
    }

    @Test
    public void acceptsLongestToolName() throws ChatFailure {
        String name = "Aa0_.-" + "x".repeat(58);
        Assert.assertEquals(name, parse("\"tools\":[" + tool(name) + "]").tools.get(0).name);
    }

    @Test
    public void refusesBadToolName() {
        for (String name : new String[] { "", "get weather", "get/weather", "wett\u00e9r", "a\\n", "x".repeat(65) }) {
            assertRefused("\"tools\":[" + ToolFixtures.CLOCK + "," + tool(name) + "]", "tools[1].function.name");
        }
        assertRefused("\"tools\":[{\"type\":\"function\",\"function\":{\"name\":3}}]", "tools[0].function.name");
    }

    @Test
    public void refusesDuplicateToolName() {
        assertRefused("\"tools\":[" + tool("a") + "," + tool("b") + "," + tool("a") + "]", "tools[2].function.name");
    }

    @Test
    public void refusesDescriptionThatIsNoString() {
        assertRefused("\"tools\":[{\"type\":\"function\",\"function\":{\"name\":\"a\",\"description\":1}}]",
                "description");
    }

    @Test
    public void refusesParametersThatAreNoObject() {
        assertRefused("\"tools\":[{\"type\":\"function\",\"function\":{\"name\":\"a\",\"parameters\":[]}}]",
                "parameters");
    }

    @Test
    public void limitsNumberOfTools() throws ChatFailure {
        Assert.assertEquals(128, parse(manyTools(128)).tools.size());
        assertRefused(manyTools(129), "128");
    }

    @Test
    public void refusesChoiceOfUnlistedTool() {
        assertRefused(ToolFixtures.TOOLS + "," + namedChoice("delete_all"), "tool_choice");
    }

    @Test
    public void refusesUnknownChoice() {
        for (String choice : new String[] { "\"any\"", "7", "{}", "{\"type\":\"function\"}",
                "{\"type\":\"custom\",\"function\":{\"name\":\"get_time\"}}" }) {
            assertRefused(ToolFixtures.TOOLS + ",\"tool_choice\":" + choice, "tool_choice");
        }
    }

    @Test
    public void refusesChoiceWithoutTools() {
        for (String fields : new String[] { "\"tool_choice\":\"required\"", "\"tools\":[],\"tool_choice\":\"required\"",
                namedChoice("get_time") }) {
            assertRefused(fields, "tool_choice");
        }
    }

    @Test
    public void refusesLegacyFunctionFields() {
        assertRefused("\"functions\":[{\"name\":\"a\"}]", "tools");
        assertRefused("\"function_call\":\"auto\"", "tools");
    }

    @Test
    public void keepsToolNameOutOfMessage() {
        ChatFailure failure = refusal("\"tools\":[" + tool("my private name") + "]");

        Assert.assertFalse(failure.getMessage().contains("private"));
    }

    private static String tool(String name) {
        return "{\"type\":\"function\",\"function\":{\"name\":\"" + name + "\"}}";
    }

    private static String namedChoice(String name) {
        return "\"tool_choice\":" + tool(name);
    }

    private static String manyTools(int count) {
        StringBuilder tools = new StringBuilder(tool("tool_0"));
        for (int index = 1; index < count; index++) {
            tools.append(',').append(tool("tool_" + index));
        }
        return "\"tools\":[" + tools + "]";
    }

    private static ToolOptions parse(String fields) throws ChatFailure {
        return CompletionRequestParser.parse(RouteCalls.with(fields)).tools;
    }

    private static ChatFailure refusal(String fields) {
        return Assert.assertThrows(ChatFailure.class, () -> parse(fields));
    }

    private static void assertRefused(String fields, String mentioned) {
        ChatFailure failure = refusal(fields);
        Assert.assertEquals(FailureKind.INVALID_REQUEST, failure.kind);
        Assert.assertTrue(failure.getMessage(), failure.getMessage().contains(mentioned));
    }

}
