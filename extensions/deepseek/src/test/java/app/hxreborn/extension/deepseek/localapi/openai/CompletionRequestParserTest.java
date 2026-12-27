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

import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatMessage;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRole;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.ReasoningChoice;

public final class CompletionRequestParserTest {

    private static final int DEEP_NESTING = 200_000;

    @Test
    public void keepsModelId() throws ChatFailure {
        Assert.assertEquals("deepseek-chat", CompletionRequestParser.parse(RouteCalls.WHOLE).chat.model);
    }

    @Test
    public void mapsEveryRoleInOrder() throws ChatFailure {
        List<ChatMessage> messages = messages("{\"role\":\"system\",\"content\":\"a\"},"
                + "{\"role\":\"developer\",\"content\":\"b\"},{\"role\":\"user\",\"content\":\"c\"},"
                + "{\"role\":\"assistant\",\"content\":\"d\"},{\"role\":\"function\",\"content\":\"e\"}");

        StringBuilder mapped = new StringBuilder();
        for (ChatMessage message : messages) {
            mapped.append(message.role).append(message.text).append(' ');
        }
        Assert.assertEquals("SYSTEMa SYSTEMb USERc ASSISTANTd TOOLe ", mapped.toString());
    }

    @Test
    public void joinsTextPartsWithNewline() throws ChatFailure {
        List<ChatMessage> messages = messages("{\"role\":\"user\",\"content\":[{\"type\":\"text\",\"text\":\"one\"},"
                + "{\"type\":\"text\",\"text\":\"two\"}]}");

        Assert.assertEquals("one\ntwo", messages.get(0).text);
    }

    @Test
    public void readsNullAssistantContentAsEmpty() throws ChatFailure {
        ChatMessage message = messages("{\"role\":\"assistant\",\"content\":null,\"tool_calls\":[]}").get(0);

        Assert.assertEquals(ChatRole.ASSISTANT, message.role);
        Assert.assertEquals("", message.text);
    }

    @Test
    public void readsMissingAssistantContentAsEmpty() throws ChatFailure {
        Assert.assertEquals("", messages("{\"role\":\"assistant\"}").get(0).text);
    }

    @Test
    public void refusesMissingUserContent() {
        assertRefused(body("{\"role\":\"user\"}"), "content");
    }

    @Test
    public void refusesNumericContent() {
        assertRefused(body("{\"role\":\"user\",\"content\":7}"), "content");
    }

    @Test
    public void namesUnsupportedPartType() {
        for (String type : List.of("image_url", "input_audio", "file")) {
            assertRefused(body("{\"role\":\"user\",\"content\":[{\"type\":\"" + type + "\"}]}"), type);
        }
    }

    @Test
    public void keepsArbitraryPartTypeOutOfMessage() {
        ChatFailure failure = refusal(body("{\"role\":\"user\",\"content\":[{\"type\":\"My private text\"}]}"));

        Assert.assertFalse(failure.getMessage().contains("private"));
    }

    @Test
    public void refusesPartWithoutType() {
        assertRefused(body("{\"role\":\"user\",\"content\":[\"Hi\"]}"), "content part");
    }

    @Test
    public void refusesTextPartWithoutText() {
        assertRefused(body("{\"role\":\"user\",\"content\":[{\"type\":\"text\"}]}"), "text");
    }

    @Test
    public void refusesUnknownRole() {
        assertRefused(body("{\"role\":\"robot\",\"content\":\"Hi\"}"), "role");
    }

    @Test
    public void refusesMessageThatIsNoObject() {
        assertRefused(body("\"Hi\""), "messages");
    }

    @Test
    public void refusesMissingModel() {
        assertRefused("{\"messages\":[{\"role\":\"user\",\"content\":\"Hi\"}]}", "model");
    }

    @Test
    public void refusesNumericModel() {
        assertRefused("{\"model\":3,\"messages\":[{\"role\":\"user\",\"content\":\"Hi\"}]}", "model");
    }

    @Test
    public void refusesMissingMessages() {
        assertRefused("{\"model\":\"deepseek-chat\"}", "messages");
    }

    @Test
    public void refusesEmptyMessages() {
        assertRefused(body(""), "messages");
    }

    @Test
    public void refusesBodyThatIsNoObject() {
        for (String body : List.of("", "[]", "\"text\"", "{\"model\":")) {
            assertRefused(body, "JSON object");
        }
    }

    @Test
    public void refusesDeeplyNestedBody() {
        assertRefused("{\"a\":" + String.join("", Collections.nCopies(DEEP_NESTING, "[")), "JSON object");
    }

    @Test
    public void refusesMalformedUnicodeEscape() {
        assertRefused(body("{\"role\":\"user\",\"content\":\"\\u00zz\"}"), "JSON object");
    }

    @Test
    public void refusesSeveralChoices() {
        assertRefused(RouteCalls.with("\"n\":2"), "n must be 1");
    }

    @Test
    public void refusesZeroChoices() {
        assertRefused(RouteCalls.with("\"n\":0"), "n must be 1");
    }

    @Test
    public void acceptsSingleChoice() throws ChatFailure {
        Assert.assertEquals(1, CompletionRequestParser.parse(RouteCalls.with("\"n\":1")).chat.messages.size());
    }

    @Test
    public void answersWholeByDefault() throws ChatFailure {
        Assert.assertFalse(CompletionRequestParser.parse(RouteCalls.WHOLE).stream);
    }

    @Test
    public void readsStreamFlag() throws ChatFailure {
        Assert.assertTrue(CompletionRequestParser.parse(RouteCalls.STREAMED).stream);
    }

    @Test
    public void refusesStreamThatIsNoBoolean() {
        assertRefused(RouteCalls.with("\"stream\":\"yes\""), "stream");
    }

    @Test
    public void readsIncludeUsage() throws ChatFailure {
        Assert.assertTrue(CompletionRequestParser.parse(RouteCalls.STREAMED_WITH_USAGE).includeUsage);
    }

    @Test
    public void refusesIncludeUsageThatIsNoBoolean() {
        assertRefused(RouteCalls.with("\"stream_options\":{\"include_usage\":1}"), "include_usage");
    }

    @Test
    public void leavesReasoningToModelByDefault() throws ChatFailure {
        Assert.assertEquals(ReasoningChoice.MODEL_DEFAULT,
                CompletionRequestParser.parse(RouteCalls.WHOLE).chat.reasoning);
    }

    @Test
    public void turnsReasoningOffForLowestEfforts() throws ChatFailure {
        for (String effort : List.of("none", "minimal")) {
            Assert.assertEquals(ReasoningChoice.OFF, reasoning("\"reasoning_effort\":\"" + effort + "\""));
        }
    }

    @Test
    public void turnsReasoningOnForOtherEfforts() throws ChatFailure {
        for (String effort : List.of("low", "medium", "high", "xhigh", "max", "ultra")) {
            Assert.assertEquals(ReasoningChoice.ON, reasoning("\"reasoning_effort\":\"" + effort + "\""));
        }
    }

    @Test
    public void turnsReasoningOnForUnknownEffort() throws ChatFailure {
        Assert.assertEquals(ReasoningChoice.ON, reasoning("\"reasoning_effort\":\"huge\""));
    }

    @Test
    public void readsEffortOfReasoningObject() throws ChatFailure {
        Assert.assertEquals(ReasoningChoice.OFF, reasoning("\"reasoning\":{\"effort\":\"none\"}"));
        Assert.assertEquals(ReasoningChoice.OFF, reasoning("\"reasoning\":{\"effort\":\"minimal\"}"));
        Assert.assertEquals(ReasoningChoice.ON, reasoning("\"reasoning\":{\"effort\":\"low\"}"));
    }

    @Test
    public void skipsReasoningObjectWithoutEffort() throws ChatFailure {
        Assert.assertEquals(ReasoningChoice.OFF,
                reasoning("\"reasoning\":{\"summary\":\"auto\"},\"reasoning_effort\":\"none\""));
        Assert.assertEquals(ReasoningChoice.MODEL_DEFAULT, reasoning("\"reasoning\":{\"effort\":null}"));
    }

    @Test
    public void readsThinkingFlags() throws ChatFailure {
        for (String name : List.of("thinking", "enable_thinking", "thinking_enabled", "deep_think")) {
            Assert.assertEquals(name, ReasoningChoice.ON, reasoning("\"" + name + "\":true"));
            Assert.assertEquals(name, ReasoningChoice.OFF, reasoning("\"" + name + "\":false"));
        }
    }

    @Test
    public void refusesThinkingSwitchesOfWrongType() {
        for (String field : List.of("\"thinking\":\"on\"", "\"thinking\":1", "\"thinking\":{}",
                "\"enable_thinking\":\"true\"", "\"thinking_enabled\":1", "\"deep_think\":{}", "\"reasoning\":true",
                "\"reasoning\":{\"effort\":3}", "\"reasoning_effort\":3")) {
            assertRefused(RouteCalls.with(field), field.split("\"")[1]);
        }
    }

    @Test
    public void letsThinkingModelNameOverrideSwitch() throws ChatFailure {
        String body = RouteCalls.with("\"enable_thinking\":false")
            .replace("deepseek-chat", "deepseek-default-thinking");

        Assert.assertEquals(ReasoningChoice.MODEL_DEFAULT, CompletionRequestParser.parse(body).chat.reasoning);
    }

    @Test
    public void readsThinkingSwitch() throws ChatFailure {
        Assert.assertEquals(ReasoningChoice.ON, reasoning("\"thinking\":{\"type\":\"enabled\"}"));
        Assert.assertEquals(ReasoningChoice.ON, reasoning("\"thinking\":{\"type\":\"adaptive\"}"));
        Assert.assertEquals(ReasoningChoice.OFF, reasoning("\"thinking\":{\"type\":\"disabled\"}"));
    }

    @Test
    public void prefersThinkingSwitchOverEffort() throws ChatFailure {
        Assert.assertEquals(ReasoningChoice.OFF,
                reasoning("\"thinking\":{\"type\":\"disabled\"},\"reasoning_effort\":\"high\""));
    }

    @Test
    public void refusesUnknownThinkingType() {
        assertRefused(RouteCalls.with("\"thinking\":{\"type\":\"maybe\"}"), "thinking");
    }

    @Test
    public void leavesSearchOffByDefault() throws ChatFailure {
        Assert.assertFalse(search("\"seed\":1"));
    }

    @Test
    public void turnsSearchOnByFlag() throws ChatFailure {
        Assert.assertTrue(search("\"web_search\":true"));
    }

    @Test
    public void turnsSearchOnByOptions() throws ChatFailure {
        Assert.assertTrue(search("\"web_search_options\":{}"));
    }

    @Test
    public void letsSearchFlagOverrideOptions() throws ChatFailure {
        Assert.assertFalse(search("\"web_search\":false,\"web_search_options\":{}"));
    }

    @Test
    public void refusesSearchFlagThatIsNoBoolean() {
        assertRefused(RouteCalls.with("\"web_search\":\"yes\""), "web_search");
    }

    @Test
    public void ignoresFieldsTheAppCannotHonour() throws ChatFailure {
        String fields = "\"temperature\":0.2,\"top_p\":1,\"max_tokens\":5,\"max_completion_tokens\":5,"
                + "\"presence_penalty\":0,\"frequency_penalty\":0,\"seed\":1,\"logprobs\":true,"
                + "\"top_logprobs\":2,\"logit_bias\":{},\"tools\":[],"
                + "\"tool_choice\":\"auto\",\"parallel_tool_calls\":true,"
                + "\"user\":\"u\",\"metadata\":{},\"store\":false,\"service_tier\":\"auto\",\"something_new\":[1]";

        Assert.assertEquals("Hi", CompletionRequestParser.parse(RouteCalls.with(fields)).chat.messages.get(0).text);
    }

    @Test
    public void readsNullOptionsAsAbsent() throws ChatFailure {
        String fields = "\"n\":null,\"stream\":null,\"stream_options\":null,\"thinking\":null,"
                + "\"reasoning_effort\":null,\"web_search\":null,\"web_search_options\":null,"
                + "\"tools\":null,\"tool_choice\":null,\"parallel_tool_calls\":null,\"functions\":null,"
                + "\"function_call\":null,\"stop\":null,\"response_format\":null,\"reasoning\":null,"
                + "\"enable_thinking\":null,\"thinking_enabled\":null,\"deep_think\":null";

        CompletionRequest request = CompletionRequestParser.parse(RouteCalls.with(fields));

        Assert.assertFalse(request.stream || request.includeUsage || request.chat.search || request.tools.mayCall());
        Assert.assertFalse(request.format.isJson());
        Assert.assertEquals(List.of(), request.stopTexts);
        Assert.assertEquals(ReasoningChoice.MODEL_DEFAULT, request.chat.reasoning);
    }

    @Test
    public void readsStopTexts() throws ChatFailure {
        Assert.assertEquals(List.of("x"), stopTexts("\"x\""));
        Assert.assertEquals(List.of("a", "b", "c", "d"), stopTexts("[\"a\",\"b\",\"c\",\"d\"]"));
        Assert.assertEquals(List.of(), stopTexts("[]"));
    }

    @Test
    public void refusesUnusableStopTexts() {
        for (String stop : List.of("\"\"", "7", "{}", "[\"\"]", "[7]", "[null]", "[\"a\",\"b\",\"c\",\"d\",\"e\"]")) {
            assertRefused(RouteCalls.with("\"stop\":" + stop), "stop");
        }
    }

    @Test
    public void refusesTextAfterBody() {
        for (String rest : List.of("x", "{}", "}", ",")) {
            assertRefused(RouteCalls.WHOLE + rest, "nothing after it");
        }
    }

    @Test
    public void acceptsLineBreakAfterBody() throws ChatFailure {
        Assert.assertEquals("deepseek-chat", CompletionRequestParser.parse(RouteCalls.WHOLE + "\r\n").chat.model);
    }

    @Test
    public void readsAssistantRefusalAsText() throws ChatFailure {
        ChatMessage message = messages(
                "{\"role\":\"assistant\",\"content\":[{\"type\":\"refusal\",\"refusal\":\"I cannot\"}]}")
            .get(0);

        Assert.assertEquals("I cannot", message.text);
    }

    @Test
    public void refusesUnusableRefusalPart() {
        assertRefused(body("{\"role\":\"user\",\"content\":[{\"type\":\"refusal\",\"refusal\":\"No\"}]}"),
                "refusal is not supported");
        assertRefused(body("{\"role\":\"assistant\",\"content\":[{\"type\":\"refusal\"}]}"), "refusal string");
    }

    @Test
    public void saysThatImagesAreNotPassedOn() {
        for (String type : List.of("image_url", "input_image", "image")) {
            assertRefused(body("{\"role\":\"user\",\"content\":[{\"type\":\"" + type + "\"}]}"),
                    type + " is not supported. This server cannot pass images on");
        }
    }

    private static String body(String messages) {
        return "{\"model\":\"deepseek-chat\",\"messages\":[" + messages + "]}";
    }

    private static List<ChatMessage> messages(String messages) throws ChatFailure {
        return CompletionRequestParser.parse(body(messages)).chat.messages;
    }

    private static ReasoningChoice reasoning(String fields) throws ChatFailure {
        return CompletionRequestParser.parse(RouteCalls.with(fields)).chat.reasoning;
    }

    private static List<String> stopTexts(String stop) throws ChatFailure {
        return CompletionRequestParser.parse(RouteCalls.with("\"stop\":" + stop)).stopTexts;
    }

    private static boolean search(String fields) throws ChatFailure {
        return CompletionRequestParser.parse(RouteCalls.with(fields)).chat.search;
    }

    private static ChatFailure refusal(String body) {
        return Assert.assertThrows(ChatFailure.class, () -> CompletionRequestParser.parse(body));
    }

    private static void assertRefused(String body, String mentioned) {
        ChatFailure failure = refusal(body);
        Assert.assertEquals(FailureKind.INVALID_REQUEST, failure.kind);
        Assert.assertTrue(failure.getMessage(), failure.getMessage().contains(mentioned));
    }

}
