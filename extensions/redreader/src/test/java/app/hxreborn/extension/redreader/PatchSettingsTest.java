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
package app.hxreborn.extension.redreader;

import java.util.EnumMap;
import java.util.Map;

import app.hxreborn.extension.redreader.filter.FilterField;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 23)
public class PatchSettingsTest {

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    private static Map<FilterField, String> post(String title, String subreddit, String flair, String author,
            String domain) {
        Map<FilterField, String> post = new EnumMap<>(FilterField.class);
        post.put(FilterField.TITLE, title);
        post.put(FilterField.SUBREDDIT, subreddit);
        post.put(FilterField.FLAIR, flair);
        post.put(FilterField.AUTHOR, author);
        post.put(FilterField.DOMAIN, domain);
        return post;
    }

    private static void saveAll() {
        PatchSettings.save(FilterField.TITLE, "spoiler");
        PatchSettings.save(FilterField.SUBREDDIT, "news");
        PatchSettings.save(FilterField.FLAIR, "discussion");
        PatchSettings.save(FilterField.AUTHOR, "spammer");
        PatchSettings.save(FilterField.DOMAIN, "example.com");
    }

    @Test
    public void keepSavedRulesWhenReplacementIsInvalid() {
        saveAll();
        assertThrows(IllegalArgumentException.class, () -> PatchSettings.save(FilterField.SUBREDDIT, "/[/"));
        assertThrows(IllegalArgumentException.class, () -> PatchSettings.save(FilterField.AUTHOR, "/(/"));
        assertEquals("spoiler", PatchSettings.value(FilterField.TITLE));
        assertEquals("news", PatchSettings.value(FilterField.SUBREDDIT));
        assertEquals("discussion", PatchSettings.value(FilterField.FLAIR));
        assertEquals("spammer", PatchSettings.value(FilterField.AUTHOR));
        assertEquals("example.com", PatchSettings.value(FilterField.DOMAIN));
        assertTrue(PatchSettings.isFiltered(post("SPOILER", "pics", null, null, null)));
        assertTrue(PatchSettings.isFiltered(post("Title", "pics", null, "Spammer", null)));
    }

    @Test
    public void applyRulesImmediatelyAndResetToEmptyRules() {
        saveAll();
        assertTrue(PatchSettings.isFiltered(post("Title", "pics", "Discussion", null, null)));
        assertTrue(PatchSettings.isFiltered(post("Title", "pics", null, null, "www.example.com")));
        PatchSettings.resetToDefaults();
        assertFalse(PatchSettings.isFiltered(post("spoiler", "news", "discussion", "spammer", "example.com")));
        for (FilterField field : FilterField.values()) {
            assertEquals("", PatchSettings.value(field));
        }
    }

}
