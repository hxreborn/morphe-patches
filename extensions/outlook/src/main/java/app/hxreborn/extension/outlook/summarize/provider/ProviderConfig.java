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
package app.hxreborn.extension.outlook.summarize.provider;

import java.security.SecureRandom;
import java.util.Locale;

public final class ProviderConfig {

    private static final String SESSION_ID_PREFIX = "ses_";

    private static final int SESSION_ID_BYTES = 16;

    final String baseUrl;

    final String model;

    final String apiKey;

    final KeyState keyState;

    final String customInstructions;

    final String sessionId;

    ProviderConfig(String baseUrl, String model, String apiKey, KeyState keyState, String customInstructions) {
        this(baseUrl, model, apiKey, keyState, customInstructions, "");
    }

    private ProviderConfig(String baseUrl, String model, String apiKey, KeyState keyState, String customInstructions,
            String sessionId) {
        this.baseUrl = (baseUrl != null) ? baseUrl.trim() : "";
        this.model = (model != null) ? model.trim() : "";
        this.apiKey = (keyState == KeyState.SAVED && apiKey != null) ? apiKey : "";
        this.keyState = (keyState != null) ? keyState : KeyState.NONE;
        this.customInstructions = (customInstructions != null) ? customInstructions.trim() : "";
        this.sessionId = (sessionId != null) ? sessionId : "";
    }

    public static String newSessionId() {
        byte[] bytes = new byte[SESSION_ID_BYTES];
        new SecureRandom().nextBytes(bytes);
        StringBuilder id = new StringBuilder(SESSION_ID_PREFIX);
        for (byte value : bytes) {
            id.append(String.format(Locale.ROOT, "%02x", value & 0xFF));
        }
        return id.toString();
    }

    public ProviderConfig withSession(String sessionId) {
        return new ProviderConfig(this.baseUrl, this.model, this.apiKey, this.keyState, this.customInstructions,
                sessionId);
    }

    public boolean isConfigured() {
        return !this.baseUrl.isEmpty() && !this.model.isEmpty();
    }

    public String baseUrl() {
        return this.baseUrl;
    }

    public String model() {
        return this.model;
    }

    public String apiKey() {
        return this.apiKey;
    }

    public KeyState keyState() {
        return this.keyState;
    }

    public String customInstructions() {
        return this.customInstructions;
    }

    public String sessionId() {
        return this.sessionId;
    }

}
