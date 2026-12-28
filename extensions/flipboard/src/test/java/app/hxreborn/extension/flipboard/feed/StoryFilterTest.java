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
package app.hxreborn.extension.flipboard.feed;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.os.Handler;
import android.os.Looper;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = FlipboardHost.class, sdk = { 23, 36 })
public final class StoryFilterTest {

    private static final long FETCH_POLL_MS = 10;

    private final Feed feed = new Feed();

    private static List<Story> append(List<Story> loaded, Story... stories) {
        List<Story> combined = new ArrayList<>(loaded);
        Collections.addAll(combined, stories);
        return combined;
    }

    @Before
    public void hidePaywalledStories() {
        Feed.hidesPaywalledStories = true;
        Feed.hidesVideoStories = false;
    }

    @After
    public void showEveryStory() {
        Feed.hidesPaywalledStories = false;
        Feed.hidesVideoStories = false;
    }

    @Test
    public void hidesOnlyPaywalledStories() {
        Assert.assertTrue(StoryFilter.isHidden(Story.paywalled("only-paywalled")));
        Assert.assertFalse(StoryFilter.isHidden(Story.video("only-paywalled-video")));
        Assert.assertFalse(StoryFilter.isHidden(Story.free("only-paywalled-free")));
    }

    @Test
    public void hidesOnlyVideoStories() {
        Feed.hidesPaywalledStories = false;
        Feed.hidesVideoStories = true;

        Assert.assertTrue(StoryFilter.isHidden(Story.video("only-video")));
        Assert.assertFalse(StoryFilter.isHidden(Story.paywalled("only-video-paywalled")));
    }

    @Test
    public void hidesNothingWithBothFiltersOff() {
        Feed.hidesPaywalledStories = false;

        Assert.assertFalse(StoryFilter.isHidden(Story.paywalled("off-paywalled")));
        Assert.assertFalse(StoryFilter.isHidden(Story.video("off-video")));
    }

    @Test
    public void hidesStoryWithoutId() {
        Assert.assertTrue(StoryFilter.isHidden(Story.paywalled(null)));
    }

    @Test
    public void removesFilteredRelatedStories() {
        Story free = Story.free("related-free");

        Assert.assertEquals(List.of(free),
                StoryFilter.withoutFilteredStories(List.of(Story.paywalled("related-paywalled"), free)));
    }

    @Test
    public void returnsSameRelatedStoriesWhenNoneAreFiltered() {
        List<Story> stories = List.of(Story.free("same-first"), Story.video("same-second"));

        Assert.assertSame(stories, StoryFilter.withoutFilteredStories(stories));
    }

    @Test
    public void acceptsMissingRelatedStories() {
        Assert.assertNull(StoryFilter.withoutFilteredStories(null));
    }

    @Test
    public void keepsStoriesHiddenWhenPageShowsAnother() {
        Story paywalled = Story.paywalled("mixed-paywalled");

        StoryFilter.showFullyHiddenPage(feed, List.of(paywalled, Story.free("mixed-free")));

        Assert.assertTrue(StoryFilter.isHidden(paywalled));
        Assert.assertTrue(feed.published.isEmpty());
    }

    @Test
    public void showsPageWithOnlyHiddenStories() {
        Story first = Story.paywalled("full-first");
        Story second = Story.paywalled("full-second");

        StoryFilter.showFullyHiddenPage(feed, List.of(Story.cover("full-cover"), first, second));

        Assert.assertFalse(StoryFilter.isHidden(first));
        Assert.assertEquals(List.of(first, second), feed.published);
    }

    @Test
    public void keepsQueuedStoriesHiddenUntilTheyAreDelivered() throws InterruptedException {
        Story paywalled = Story.paywalled("queued");
        List<Boolean> hiddenOnDelivery = new ArrayList<>();
        new Handler(Looper.getMainLooper()).post(() -> hiddenOnDelivery.add(StoryFilter.isHidden(paywalled)));
        Thread fetch = new Thread(() -> StoryFilter.showFullyHiddenPage(feed, List.of(paywalled)));

        fetch.start();
        while (fetch.isAlive()) {
            ShadowLooper.idleMainLooper();
            fetch.join(FETCH_POLL_MS);
        }

        Assert.assertEquals(List.of(true), hiddenOnDelivery);
        Assert.assertEquals(List.of(paywalled), feed.published);
    }

    @Test
    public void showsCachedPageWithoutPublishingIt() {
        Story paywalled = Story.paywalled("cached-paywalled");
        feed.fetching = false;

        StoryFilter.showFullyHiddenPage(feed, List.of(paywalled));

        Assert.assertFalse(StoryFilter.isHidden(paywalled));
        Assert.assertTrue(feed.published.isEmpty());
    }

    @Test
    public void showsFullyHiddenPageAfterVisibleOnes() {
        Story hiddenEarlier = Story.paywalled("later-hidden-earlier");
        Story next = Story.paywalled("later-next");
        feed.loaded = Arrays.asList(Story.free("later-free"), hiddenEarlier);

        StoryFilter.showFullyHiddenPage(feed, append(feed.loaded, next));

        Assert.assertTrue(StoryFilter.isHidden(hiddenEarlier));
        Assert.assertEquals(List.of(next), feed.published);
    }

    @Test
    public void checksWholePageAfterRefresh() {
        feed.loaded = List.of(Story.free("refresh-old"));
        Story paywalled = Story.paywalled("refresh-paywalled");

        StoryFilter.showFullyHiddenPage(feed, List.of(paywalled, Story.free("refresh-free")));

        Assert.assertTrue(StoryFilter.isHidden(paywalled));
    }

    @Test
    public void showsGroupWithOnlyHiddenStories() {
        Story group = Story.group("group", Story.paywalled("group-first"), Story.paywalled("group-second"));

        StoryFilter.showFullyHiddenPage(feed, List.of(group));

        Assert.assertEquals(List.of(group), feed.published);
    }

    @Test
    public void showsStoryThatRefersToHiddenStory() {
        Story story = Story.referringTo("referring", Story.paywalled("referred"));

        StoryFilter.showFullyHiddenPage(feed, List.of(story));

        Assert.assertEquals(List.of(story), feed.published);
    }

    @Test
    public void leavesStoriesMutedByReaderHidden() {
        Story paywalled = Story.paywalled("reader-paywalled");

        StoryFilter.showFullyHiddenPage(feed, List.of(Story.muted("reader-muted"), paywalled));

        Assert.assertEquals(List.of(paywalled), feed.published);
    }

    @Test
    public void loadsMoreWhenFewStoriesAreVisible() {
        feed.loaded = List.of(Story.free("few-free"), Story.paywalled("few-paywalled"));

        StoryFilter.loadPastHiddenStories(feed);
        ShadowLooper.idleMainLooper();

        Assert.assertEquals(1, feed.loadMoreRequests);
    }

    @Test
    public void loadsMoreWhenLoadedStoriesEndHidden() {
        List<Story> stories = new ArrayList<>();
        for (int index = 0; index < 10; index++) {
            stories.add(Story.free("end-free-" + index));
        }
        for (int index = 0; index < 5; index++) {
            stories.add(Story.paywalled("end-paywalled-" + index));
        }
        feed.loaded = stories;

        StoryFilter.loadPastHiddenStories(feed);
        ShadowLooper.idleMainLooper();

        Assert.assertEquals(1, feed.loadMoreRequests);
    }

    @Test
    public void leavesLoadingToFlipboardWhenNothingIsHidden() {
        feed.loaded = List.of(Story.free("stock-free"));

        StoryFilter.loadPastHiddenStories(feed);
        ShadowLooper.idleMainLooper();

        Assert.assertEquals(0, feed.loadMoreRequests);
    }

}
