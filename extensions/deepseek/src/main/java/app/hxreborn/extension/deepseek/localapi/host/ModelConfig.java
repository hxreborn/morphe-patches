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

import org.json.JSONObject;

final class ModelConfig {

    static final String DEFAULT_TYPE = "default";

    private static final int BUILT_IN_CHARACTER_LIMIT = 163840;

    final String modelType;

    final boolean isDefault;

    final boolean selectable;

    final boolean thinking;

    final boolean search;

    final int characterLimit;

    private final int priority;

    private final int requiredPreferences;

    private ModelConfig(JSONObject json) {
        this.modelType = JsonText.stringOrEmpty(json, "model_type");
        this.isDefault = json.optBoolean("is_default", false);
        this.selectable = json.optBoolean("enabled", true) && json.optBoolean("switchable", true);
        this.thinking = !json.isNull("think_feature");
        this.search = !json.isNull("search_feature");
        int limit = json.optInt("input_character_limit", ModelChoice.NO_CHARACTER_LIMIT);
        this.characterLimit = (limit > 0) ? limit : ModelChoice.NO_CHARACTER_LIMIT;
        this.priority = json.optInt("priority", 0);
        JSONObject preferences = json.optJSONObject("required_preferences");
        this.requiredPreferences = (preferences != null) ? preferences.length() : 0;
    }

    private ModelConfig() {
        this.modelType = DEFAULT_TYPE;
        this.isDefault = true;
        this.selectable = true;
        this.thinking = true;
        this.search = true;
        this.characterLimit = BUILT_IN_CHARACTER_LIMIT;
        this.priority = 0;
        this.requiredPreferences = 0;
    }

    static ModelConfig builtIn() {
        return new ModelConfig();
    }

    static ModelConfig fromJsonOrNull(JSONObject json) {
        if (json == null || JsonText.stringOrEmpty(json, "model_type").isEmpty()) {
            return null;
        }
        return new ModelConfig(json);
    }

    boolean isPreferredOver(ModelConfig other) {
        boolean conditional = this.requiredPreferences > 0;
        if (conditional != other.requiredPreferences > 0) {
            return !conditional;
        }
        if (this.priority != other.priority) {
            return this.priority > other.priority;
        }
        return this.requiredPreferences >= other.requiredPreferences;
    }

}
