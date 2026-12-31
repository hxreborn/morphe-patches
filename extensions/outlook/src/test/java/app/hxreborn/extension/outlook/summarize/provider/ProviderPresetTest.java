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

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public final class ProviderPresetTest {

    @Test
    public void everyPresetResolvesFromItsOwnBaseUrl() {
        // then
        for (ProviderPreset preset : ProviderPreset.values()) {
            assertEquals(preset, ProviderPreset.forBaseUrl(preset.baseUrl()));
        }
    }

    @Test
    public void trailingSlashesAndHostCaseAreIgnored() {
        // then
        assertEquals(ProviderPreset.OPENAI, ProviderPreset.forBaseUrl("https://API.OpenAI.com/v1///"));
        assertEquals(ProviderPreset.OLLAMA, ProviderPreset.forBaseUrl("  http://LocalHost:11434/v1/ "));
    }

    @Test
    public void unknownAndMissingUrlsMatchNothing() {
        // then
        assertNull(ProviderPreset.forBaseUrl("https://example.com/v1"));
        assertNull(ProviderPreset.forBaseUrl(""));
        assertNull(ProviderPreset.forBaseUrl(null));
    }

    @Test
    public void labelsAreHumanReadable() {
        // then
        assertEquals("LM Studio", ProviderPreset.LM_STUDIO.label());
        assertEquals("http://localhost:1234/v1", ProviderPreset.LM_STUDIO.baseUrl());
        assertEquals("OpenCode Go", ProviderPreset.OPENCODE_GO.label());
        assertEquals("https://opencode.ai/zen/go/v1", ProviderPreset.OPENCODE_GO.baseUrl());
        assertEquals(ProviderPreset.OPENROUTER.ordinal() + 1, ProviderPreset.OPENCODE_GO.ordinal());
        assertEquals("AI/ML API", ProviderPreset.AIMLAPI.label());
        assertEquals("https://api.aimlapi.com/v1", ProviderPreset.AIMLAPI.baseUrl());
        assertEquals(ProviderPreset.OPENCODE_GO.ordinal() + 1, ProviderPreset.AIMLAPI.ordinal());
        assertEquals("AI API (aiapi.network)", ProviderPreset.AIAPI_NETWORK.label());
        assertEquals("https://api.aiapi.network/v1", ProviderPreset.AIAPI_NETWORK.baseUrl());
        assertEquals(ProviderPreset.AIMLAPI.ordinal() + 1, ProviderPreset.AIAPI_NETWORK.ordinal());
    }

    @Test
    public void aimlapiMatchesOnlyItsOwnHostAndPath() {
        // then
        assertEquals(ProviderPreset.AIMLAPI, ProviderPreset.forBaseUrl("https://API.AIMLAPI.com/v1/"));
        assertEquals(ProviderPreset.AIMLAPI, ProviderPreset.missingPathFor("https://api.aimlapi.com"));
        assertNull(ProviderPreset.forBaseUrl("https://api.aimlapi.com.example.com/v1"));
        assertNull(ProviderPreset.forBaseUrl("https://aimlapi.com/v1"));
        assertNull(ProviderPreset.missingPathFor("https://api.aimlapi.com.example.com"));
    }

    @Test
    public void aiapiNetworkMatchesOnlyItsOwnHostAndPath() {
        // then
        assertEquals(ProviderPreset.AIAPI_NETWORK, ProviderPreset.forBaseUrl("https://API.AIAPI.network/v1/"));
        assertEquals(ProviderPreset.AIAPI_NETWORK, ProviderPreset.missingPathFor("https://api.aiapi.network"));
        assertNull(ProviderPreset.forBaseUrl("https://api.aiapi.network.example.com/v1"));
        assertNull(ProviderPreset.missingPathFor("https://api.aiapi.network.example.com"));
    }

}
