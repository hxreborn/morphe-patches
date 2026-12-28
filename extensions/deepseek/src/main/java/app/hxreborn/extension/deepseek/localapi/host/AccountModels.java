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
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.ReasoningChoice;

final class AccountModels {

    private static final String CHAT_ALIAS = "deepseek-chat";

    private static final String REASONER_ALIAS = "deepseek-reasoner";

    private final List<ModelConfig> configs;

    private AccountModels(List<ModelConfig> configs) {
        this.configs = configs;
    }

    static AccountModels parse(String settingsJson) {
        JSONArray entries = JsonText.arrayOrNull(settingsJson);
        List<ModelConfig> offered = offered(bestPerType((entries != null) ? entries : new JSONArray()));
        return new AccountModels(offered.isEmpty() ? Collections.singletonList(ModelConfig.builtIn()) : offered);
    }

    List<ChatModel> list() {
        List<ChatModel> models = new ArrayList<>();
        for (ModelConfig config : this.configs) {
            models.add(new ChatModel(apiId(config.modelType, false), false));
            if (config.thinking) {
                models.add(new ChatModel(apiId(config.modelType, true), true));
            }
        }
        return models;
    }

    ModelChoice resolve(String id, ReasoningChoice choice) throws ChatFailure {
        for (ModelConfig config : this.configs) {
            if (apiId(config.modelType, false).equals(id)) {
                return choose(config, false, choice);
            }
            if (config.thinking && apiId(config.modelType, true).equals(id)) {
                return choose(config, true, choice);
            }
        }
        if (CHAT_ALIAS.equals(id) || REASONER_ALIAS.equals(id)) {
            for (ModelConfig config : this.configs) {
                if (ModelConfig.DEFAULT_TYPE.equals(config.modelType)) {
                    return choose(config, REASONER_ALIAS.equals(id), choice);
                }
            }
        }
        throw new ChatFailure(FailureKind.UNKNOWN_MODEL, "This DeepSeek account has no model with the requested id");
    }

    private static String apiId(String modelType, boolean thinking) {
        return "deepseek-" + modelType + (thinking ? "-thinking" : "");
    }

    private static ModelChoice choose(ModelConfig config, boolean thinkingById, ReasoningChoice choice) {
        boolean wanted = (choice == ReasoningChoice.MODEL_DEFAULT) ? thinkingById : choice == ReasoningChoice.ON;
        return new ModelChoice(config.modelType, wanted && config.thinking, config.search, config.characterLimit);
    }

    private static Collection<ModelConfig> bestPerType(JSONArray entries) {
        Map<String, ModelConfig> best = new LinkedHashMap<>();
        for (int index = 0; index < entries.length(); index++) {
            ModelConfig config = ModelConfig.fromJsonOrNull(entries.optJSONObject(index));
            if (config == null) {
                continue;
            }
            ModelConfig current = best.get(config.modelType);
            if (current == null || config.isPreferredOver(current)) {
                best.put(config.modelType, config);
            }
        }
        return best.values();
    }

    private static List<ModelConfig> offered(Collection<ModelConfig> configs) {
        List<ModelConfig> offered = new ArrayList<>();
        boolean defaultSeen = false;
        for (ModelConfig config : configs) {
            boolean isAccountDefault = config.isDefault && !defaultSeen;
            defaultSeen |= config.isDefault;
            if (config.selectable || isAccountDefault) {
                offered.add(config);
            }
        }
        return offered;
    }

}
