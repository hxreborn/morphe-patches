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
    }

}
