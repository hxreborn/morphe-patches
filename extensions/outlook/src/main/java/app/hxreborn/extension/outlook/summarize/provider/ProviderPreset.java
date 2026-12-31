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
package app.hxreborn.extension.outlook.summarize.provider;

import java.util.Locale;

public enum ProviderPreset {

    OPENAI("OpenAI", "https://api.openai.com/v1", false),

    DEEPSEEK("DeepSeek", "https://api.deepseek.com/v1", false),

    OPENROUTER("OpenRouter", "https://openrouter.ai/api/v1", false),

    OPENCODE_GO("OpenCode Go", "https://opencode.ai/zen/go/v1", false),

    AIMLAPI("AI/ML API", "https://api.aimlapi.com/v1", false),

    AIAPI_NETWORK("AI API (aiapi.network)", "https://api.aiapi.network/v1", false),

    GROQ("Groq", "https://api.groq.com/openai/v1", false),

    OLLAMA("Ollama", "http://localhost:11434/v1", true),

    LM_STUDIO("LM Studio", "http://localhost:1234/v1", true);

    private final String label;

    private final String baseUrl;

    private final boolean onThisDevice;

    ProviderPreset(String label, String baseUrl, boolean onThisDevice) {
        this.label = label;
        this.baseUrl = baseUrl;
        this.onThisDevice = onThisDevice;
    }

    public String label() {
        return this.label;
    }

    public String baseUrl() {
        return this.baseUrl;
    }

    public boolean isOnThisDevice() {
        return this.onThisDevice;
    }

    public static ProviderPreset missingPathFor(String baseUrl) {
        String host = ProviderEndpoint.host(baseUrl);
        if (host == null || ProviderEndpoint.hasPath(baseUrl)) {
            return null;
        }
        for (ProviderPreset preset : values()) {
            if (host.equals(ProviderEndpoint.host(preset.baseUrl)) && ProviderEndpoint.hasPath(preset.baseUrl)) {
                return preset;
            }
        }
        return null;
    }

    public static ProviderPreset forBaseUrl(String baseUrl) {
        if (baseUrl == null) {
            return null;
        }
        String normalized = ProviderEndpoint.withoutTrailingSlashes(baseUrl.trim()).toLowerCase(Locale.ROOT);
        for (ProviderPreset preset : values()) {
            if (preset.baseUrl.equals(normalized)) {
                return preset;
            }
        }
        return null;
    }

}
