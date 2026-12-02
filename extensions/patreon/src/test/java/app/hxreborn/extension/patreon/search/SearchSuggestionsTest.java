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
package app.hxreborn.extension.patreon.search;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.patreon.PatchSettings;

@RunWith(RobolectricTestRunner.class)
public final class SearchSuggestionsTest {

    private enum SectionType {

        SUGGESTED_CAMPAIGNS, TRENDING_CAMPAIGNS, POPULAR_CAMPAIGNS, NEW_CAMPAIGNS, TOPICS, RECOMMENDED_CAMPAIGNS,
        CURATED_GUIDES, RECENTLY_VISITED_CAMPAIGNS, YOUR_CREATORS, UNKNOWN

    }

    private enum DisplayType {

        ONE_ROW_TOPIC_CAROUSEL, TWO_ROW_TOPIC_CAROUSEL, HIGHLIGHTED_ONE_ROW_TOPIC_CAROUSEL, TILE_CAMPAIGN_CAROUSEL

    }

    @Before
    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void removeSuggestionSectionsByType() {
        List<Object> items = Collections.singletonList(new Object());
        SectionType[] suggestions = { SectionType.SUGGESTED_CAMPAIGNS, SectionType.TRENDING_CAMPAIGNS,
                SectionType.POPULAR_CAMPAIGNS, SectionType.NEW_CAMPAIGNS, SectionType.TOPICS,
                SectionType.RECOMMENDED_CAMPAIGNS, SectionType.CURATED_GUIDES };
        for (SectionType type : suggestions) {
            assertTrue(type.name(), SearchSuggestions.filterItems(null, type, items).isEmpty());
        }
    }

    @Test
    public void removeTopicCarouselsWithoutSectionType() {
        List<Object> items = Collections.singletonList(new Object());
        DisplayType[] topics = { DisplayType.ONE_ROW_TOPIC_CAROUSEL, DisplayType.TWO_ROW_TOPIC_CAROUSEL,
                DisplayType.HIGHLIGHTED_ONE_ROW_TOPIC_CAROUSEL };
        for (DisplayType type : topics) {
            assertTrue(type.name(), SearchSuggestions.filterItems(type, null, items).isEmpty());
            assertTrue(type.name(), SearchSuggestions.filterItems(type, SectionType.UNKNOWN, items).isEmpty());
        }
    }

    @Test
    public void preserveTopicCarouselsWhenDisabled() {
        PatchSettings.setEnabled(SearchSuggestions.HIDE_SEARCH_SUGGESTIONS, false);
        List<Object> items = Collections.singletonList(new Object());
        assertSame(items, SearchSuggestions.filterItems(DisplayType.TWO_ROW_TOPIC_CAROUSEL, null, items));
    }

    @Test
    public void preserveUnknownSectionsWithOtherDisplays() {
        List<Object> items = Collections.singletonList(new Object());
        assertSame(items,
                SearchSuggestions.filterItems(DisplayType.TILE_CAMPAIGN_CAROUSEL, SectionType.UNKNOWN, items));
    }

    @Test
    public void keepOriginalItemsWhenDisabled() {
        PatchSettings.setEnabled(SearchSuggestions.HIDE_SEARCH_SUGGESTIONS, false);
        List<Object> items = Collections.singletonList(new Object());
        assertSame(items, SearchSuggestions.filterItems(null, SectionType.POPULAR_CAMPAIGNS, items));
    }

    @Test
    public void preservePersonalSections() {
        List<Object> items = Collections.singletonList(new Object());
        assertSame(items, SearchSuggestions.filterItems(null, SectionType.RECENTLY_VISITED_CAMPAIGNS, items));
        assertSame(items, SearchSuggestions.filterItems(null, SectionType.YOUR_CREATORS, items));
    }

    @Test
    public void preserveUnknownSections() {
        List<Object> items = Collections.singletonList(new Object());
        assertSame(items, SearchSuggestions.filterItems(null, SectionType.UNKNOWN, items));
        assertSame(items, SearchSuggestions.filterItems(null, null, items));
    }

    @Test
    public void preserveMissingItemsForUnknownSections() {
        assertNull(SearchSuggestions.filterItems(null, SectionType.UNKNOWN, null));
    }

}
