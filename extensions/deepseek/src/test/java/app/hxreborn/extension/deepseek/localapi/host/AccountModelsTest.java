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
import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.ReasoningChoice;

public final class AccountModelsTest {

    private static final String DEFAULT = "{\"model_type\":\"default\",\"name\":\"Instant\",\"is_default\":true,"
            + "\"enabled\":true,\"switchable\":true,\"input_character_limit\":2621440,\"think_feature\":{},"
            + "\"search_feature\":{},\"regenerate_options\":null}";

    private static final String HIDDEN_EXPERT = "{\"model_type\":\"expert\",\"is_default\":false,\"enabled\":false,"
            + "\"switchable\":false,\"input_character_limit\":2621440,\"think_feature\":{},\"search_feature\":{}}";

    private static final String CAPTURED_SETTINGS = "[{\"model_type\":\"default\",\"name\":\"Instant\",\"is_defa"
            + "ult\":true,\"enabled\":true,"
            + "\"switchable\":true,\"edit_quota\":5,\"input_character_limit\":2621440,\"think_feature\""
            + ":{},\"search_feature\":{},\"regenerate_options\":null,\"tips\":{},\"camera_mode\":\"phot"
            + "o_edit\"},{\"model_type\":\"expert\",\"name\":\"Expert\",\"is_default\":false,\"enabled"
            + "\":false,\"switchable\":false,\"edit_quota\":5,\"input_character_limit\":2621440,\"think"
            + "_feature\":{},\"search_feature\":{},\"regenerate_options\":null,\"tips\":{},\"camera_mod"
            + "e\":\"photo_edit\"},{\"model_type\":\"vision\",\"name\":\"Vision\",\"is_default\":false,"
            + "\"enabled\":false,\"switchable\":false,\"edit_quota\":5,\"input_character_limit\":262144"
            + "0,\"think_feature\":{},\"search_feature\":{},\"regenerate_options\":null,\"tips\":{},\"c"
            + "amera_mode\":\"photo_edit\"}]";

    private static final String PLAIN_VISION = "{\"model_type\":\"vision\",\"is_default\":false,\"switchable\":true,"
            + "\"think_feature\":null,\"input_character_limit\":null}";

    @Test
    public void capturedSettingsOfferOnlyDefaultType() {
        Assert.assertEquals(Arrays.asList("deepseek-default:false", "deepseek-default-thinking:true"),
                ids(AccountModels.parse(CAPTURED_SETTINGS)));
    }

    @Test
    public void capturedSettingsRefuseExpert() {
        ChatFailure failure = Assert.assertThrows(ChatFailure.class,
                () -> AccountModels.parse(CAPTURED_SETTINGS).resolve("deepseek-expert", ReasoningChoice.MODEL_DEFAULT));

        Assert.assertEquals(FailureKind.UNKNOWN_MODEL, failure.kind);
    }

    @Test
    public void disabledOrFixedEntriesAreNotOffered() {
        Assert.assertEquals(Arrays.asList("deepseek-default:false", "deepseek-default-thinking:true"),
                ids(parse(DEFAULT, "{\"model_type\":\"a\",\"enabled\":false,\"switchable\":true}",
                        "{\"model_type\":\"b\",\"enabled\":true,\"switchable\":false}")));
    }

    @Test
    public void listsPlainAndThinkingIdPerOfferedType() {
        AccountModels models = parse(DEFAULT, HIDDEN_EXPERT, PLAIN_VISION);

        Assert.assertEquals(
                Arrays.asList("deepseek-default:false", "deepseek-default-thinking:true", "deepseek-vision:false"),
                ids(models));
    }

    @Test
    public void defaultEntryIsOfferedWhenNotSwitchable() {
        Assert.assertEquals(Arrays.asList("deepseek-default:false"),
                ids(parse("{\"model_type\":\"default\",\"is_default\":true,\"switchable\":false}")));
    }

    @Test
    public void unreadableSettingsGiveBuiltInModel() throws ChatFailure {
        for (String settings : new String[] { null, "", "{broken", "{}", "[]", "[1,{\"model_type\":null}]",
                "[] trailing" }) {
            AccountModels models = AccountModels.parse(settings);

            Assert.assertEquals(Arrays.asList("deepseek-default:false", "deepseek-default-thinking:true"), ids(models));
            Assert.assertTrue(models.resolve("deepseek-chat", ReasoningChoice.MODEL_DEFAULT).searchAllowed);
        }
    }

    @Test
    public void unconditionalEntryWinsOverRequiredPreferences() throws ChatFailure {
        Assert.assertEquals(1, limitOfWinner(entry(1, 0, "{}"), entry(2, 9, "{\"beta\":true}")));
    }

    @Test
    public void conditionalEntryIsKeptWhenItIsTheOnlyOne() throws ChatFailure {
        Assert.assertEquals(2, limitOfWinner(entry(2, 0, "{\"beta\":true}")));
    }

    @Test
    public void higherPriorityWins() throws ChatFailure {
        Assert.assertEquals(1, limitOfWinner(entry(1, 5, "null"), entry(2, 4, "null")));
    }

    @Test
    public void moreRequiredPreferencesWinAtEqualPriority() throws ChatFailure {
        Assert.assertEquals(1, limitOfWinner(entry(1, 0, "{\"a\":1,\"b\":2}"), entry(2, 0, "{\"a\":1}")));
    }

    @Test
    public void laterEntryWinsTie() throws ChatFailure {
        Assert.assertEquals(2, limitOfWinner(entry(1, 0, "null"), entry(2, 0, "null")));
    }

    @Test
    public void idDecidesThinkingByDefault() throws ChatFailure {
        Assert.assertFalse(resolve("deepseek-default", ReasoningChoice.MODEL_DEFAULT).thinking);
        Assert.assertTrue(resolve("deepseek-default-thinking", ReasoningChoice.MODEL_DEFAULT).thinking);
    }

    @Test
    public void explicitChoiceOverridesId() throws ChatFailure {
        Assert.assertTrue(resolve("deepseek-default", ReasoningChoice.ON).thinking);
        Assert.assertFalse(resolve("deepseek-default-thinking", ReasoningChoice.OFF).thinking);
    }

    @Test
    public void thinkingStaysOffWithoutFeature() throws ChatFailure {
        Assert.assertFalse(resolve("deepseek-vision", ReasoningChoice.ON).thinking);
    }

    @Test
    public void aliasesUseDefaultType() throws ChatFailure {
        ModelChoice chat = resolve("deepseek-chat", ReasoningChoice.MODEL_DEFAULT);
        ModelChoice reasoner = resolve("deepseek-reasoner", ReasoningChoice.MODEL_DEFAULT);

        Assert.assertEquals("default", chat.modelType);
        Assert.assertFalse(chat.thinking);
        Assert.assertEquals("default", reasoner.modelType);
        Assert.assertTrue(reasoner.thinking);
    }

    @Test
    public void choiceCarriesSearchAndCharacterLimit() throws ChatFailure {
        ModelChoice standard = resolve("deepseek-default", ReasoningChoice.MODEL_DEFAULT);
        ModelChoice vision = resolve("deepseek-vision", ReasoningChoice.MODEL_DEFAULT);

        Assert.assertTrue(standard.searchAllowed);
        Assert.assertEquals(2621440, standard.characterLimit);
        Assert.assertFalse(vision.searchAllowed);
        Assert.assertEquals(ModelChoice.NO_CHARACTER_LIMIT, vision.characterLimit);
    }

    @Test
    public void unknownIdsAreRefused() {
        for (String id : new String[] { "gpt-4o", "", null, "deepseek-expert", "deepseek-vision-thinking" }) {
            ChatFailure failure = Assert.assertThrows(id, ChatFailure.class,
                    () -> resolve(id, ReasoningChoice.MODEL_DEFAULT));

            Assert.assertEquals(FailureKind.UNKNOWN_MODEL, failure.kind);
        }
    }

    private static ModelChoice resolve(String id, ReasoningChoice choice) throws ChatFailure {
        return parse(DEFAULT, HIDDEN_EXPERT, PLAIN_VISION).resolve(id, choice);
    }

    private static int limitOfWinner(String... entries) throws ChatFailure {
        return parse(entries).resolve("deepseek-default", ReasoningChoice.MODEL_DEFAULT).characterLimit;
    }

    private static String entry(int limit, int priority, String preferences) {
        return "{\"model_type\":\"default\",\"is_default\":true,\"input_character_limit\":" + limit + ",\"priority\":"
                + priority + ",\"required_preferences\":" + preferences + "}";
    }

    private static AccountModels parse(String... entries) {
        return AccountModels.parse("[" + String.join(",", entries) + "]");
    }

    private static List<String> ids(AccountModels models) {
        List<String> ids = new ArrayList<>();
        for (ChatModel model : models.list()) {
            ids.add(model.id + ":" + model.reasoning);
        }
        return ids;
    }

}
