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
package app.hxreborn.extension.duolingo.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.Utils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.settings.AppliedPatches;
import app.hxreborn.extension.duolingo.settings.EveryPatchApplied;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { FakeHostFeed.class, EveryPatchApplied.class })
public final class FeedFilterTest {

    private static final String FRIEND_POST = "friend streak" + FakeHostFeed.FOLLOWED;

    private static final String SUGGESTED_POST = "popular sentence" + FakeHostFeed.SUGGESTED;

    private static final String NEWS = "news";

    private static final List<String> FEED = Arrays.asList(FRIEND_POST, SUGGESTED_POST, NEWS);

    @Before
    public void useApplicationContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    private static void hideSuggestedPosts() {
        PatchSettings.setEnabled(AppliedPatches.HIDE_SUGGESTED_FEED_POSTS, true);
    }

    @Test
    public void returnsHostFeedByDefault() {
        assertSame(FEED, FeedFilter.withoutSuggestedPosts(FEED));
        assertTrue(FeedFilter.hasFriendSuggestions(true));
    }

    @Test
    public void removesOnlySuggestedPosts() {
        hideSuggestedPosts();

        assertEquals(Arrays.asList(FRIEND_POST, NEWS), FeedFilter.withoutSuggestedPosts(FEED));
    }

    @Test
    public void hidesFriendSuggestionsWithSuggestedPosts() {
        hideSuggestedPosts();

        assertFalse(FeedFilter.hasFriendSuggestions(true));
    }

    @Test
    public void addsNoFriendSuggestionsTheHostLeavesOut() {
        assertFalse(FeedFilter.hasFriendSuggestions(false));
    }

    @Test
    public void returnsHostFeedWithoutContext() {
        // given
        hideSuggestedPosts();

        // when
        Utils.setContext(null);

        // then
        assertSame(FEED, FeedFilter.withoutSuggestedPosts(FEED));
    }

}
