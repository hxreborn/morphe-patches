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
package app.hxreborn.extension.groundnews.browser;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Looper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowPackageManager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30, shadows = SourceOpenerTest.RecordedHost.class)
public final class SourceOpenerTest {

    private static final String BROWSER_PACKAGE = "org.example.browser";

    private static final String ARTICLE_URL = "https://news.example/article";

    private static final String STORY_ID = "story-1";

    private static final String SOURCE_ID = "source-1";

    private static final int OPEN_SOURCE_ACTION = 7;

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    @Before
    public void installBrowserAndResetHost() {
        RecordedHost.reset();
        SourceOpener.acceptTaps();
        final IntentFilter webPages = new IntentFilter(Intent.ACTION_VIEW);
        webPages.addCategory(Intent.CATEGORY_DEFAULT);
        webPages.addCategory(Intent.CATEGORY_BROWSABLE);
        webPages.addDataScheme("http");
        webPages.addDataScheme("https");
        packages().addActivityIfNotPresent(browser());
        packages().addIntentFilterForActivity(browser(), webPages);
    }

    @Test
    public void tappedSourceOpensInTheDefaultBrowser() {
        tapSource();
        RecordedHost.selectSource(ARTICLE_URL);

        final Intent opened = startedActivity();
        assertEquals(ARTICLE_URL, opened.getDataString());
        assertEquals(BROWSER_PACKAGE, opened.getPackage());
        assertEquals(Collections.emptyList(), RecordedHost.builtInPages);
    }

    @Test
    public void lookupUsesTheTappedStoryAndSource() {
        tapSource();
        assertEquals(List.of(STORY_ID + "/" + SOURCE_ID + "/spectrum"), RecordedHost.lookups);
    }

    @Test
    public void openedSourceCountsAsReadOutsideItsStory() {
        RecordedHost.outsideStory = true;

        tapSource();
        RecordedHost.selectSource(ARTICLE_URL);

        assertEquals(List.of(ARTICLE_URL), RecordedHost.readArticles);
        assertEquals(List.of(STORY_ID), RecordedHost.readStories);
    }

    @Test
    public void openedSourceDoesNotCountItsOpenStoryAgain() {
        tapSource();
        RecordedHost.selectSource(ARTICLE_URL);

        assertEquals(List.of(ARTICLE_URL), RecordedHost.readArticles);
        assertEquals(Collections.emptyList(), RecordedHost.readStories);
    }

    @Test
    public void missingBrowserOpensTheBuiltInPageWithoutALookup() {
        packages().removeActivity(browser());

        tapSource();

        assertEquals(List.of(OPEN_SOURCE_ACTION), RecordedHost.builtInPages);
        assertEquals(Collections.emptyList(), RecordedHost.lookups);
    }

    @Test
    public void unansweredLookupOpensTheBuiltInPageOnce() {
        tapSource();
        shadowOf(Looper.getMainLooper()).idleFor(2 * SourceLookup.TIMEOUT_MS, TimeUnit.MILLISECONDS);

        assertEquals(List.of(OPEN_SOURCE_ACTION), RecordedHost.builtInPages);
        assertNull(RecordedHost.observer);
    }

    @Test
    public void sourceWithoutAWebAddressOpensTheBuiltInPage() {
        tapSource();
        RecordedHost.selectSource("");

        assertEquals(List.of(OPEN_SOURCE_ACTION), RecordedHost.builtInPages);
        assertEquals(Collections.emptyList(), RecordedHost.readArticles);
    }

    @Test
    public void secondTapDuringALookupIsIgnored() {
        tapSource();
        tapSource();

        assertEquals(1, RecordedHost.lookups.size());
    }

    @Test
    public void lookupThatEndsAfterLeavingOpensNothing() {
        tapSource();
        this.activity.finish();
        RecordedHost.selectSource(ARTICLE_URL);

        assertNull(startedActivity());
        assertEquals(Collections.emptyList(), RecordedHost.builtInPages);
    }

    @Test
    public void lookupThatEndsOnAnotherScreenOpensNothing() {
        tapSource();
        RecordedHost.currentScreen = "briefing";
        RecordedHost.selectSource(ARTICLE_URL);

        assertNull(startedActivity());
        assertEquals(Collections.emptyList(), RecordedHost.builtInPages);
        assertEquals(Collections.emptyList(), RecordedHost.readArticles);
    }

    @Test
    public void coveragePageIntentOpensInTheBrowserAndCountsAsAStoryOpen() {
        final Intent page = new Intent().putExtra("eventId", STORY_ID).putExtra("sourceId", SOURCE_ID);

        SourceOpener.openArticlePage(this.activity, page, SourceArticle.FULL_COVERAGE);
        RecordedHost.selectSource(ARTICLE_URL);

        assertEquals(ARTICLE_URL, startedActivity().getDataString());
        assertEquals(List.of(STORY_ID), RecordedHost.readStories);
    }

    @Test
    public void articleWithoutAListedSourceOpensItsOwnLink() {
        assertTrue(SourceOpener.openUnlistedArticle(this.activity, " ", ARTICLE_URL));
        assertEquals(ARTICLE_URL, startedActivity().getDataString());
    }

    @Test
    public void articleWithAListedSourceIsLeftToTheLookup() {
        assertFalse(SourceOpener.openUnlistedArticle(this.activity, SOURCE_ID, ARTICLE_URL));
        assertNull(startedActivity());
    }

    private void tapSource() {
        final Bundle arguments = new Bundle();
        arguments.putString("event_id", STORY_ID);
        arguments.putString("source_id", SOURCE_ID);
        arguments.putString("source_type", "spectrum");
        SourceOpener.navigate(new Object(), OPEN_SOURCE_ACTION, arguments, this.activity);
    }

    private static Intent startedActivity() {
        return shadowOf((Application) RuntimeEnvironment.getApplication()).getNextStartedActivity();
    }

    private static ShadowPackageManager packages() {
        return shadowOf(RuntimeEnvironment.getApplication().getPackageManager());
    }

    private static ComponentName browser() {
        return new ComponentName(BROWSER_PACKAGE, BROWSER_PACKAGE + ".Main");
    }

    @Implements(HostSources.class)
    @SuppressWarnings("unused")
    public static final class RecordedHost {

        static final List<Integer> builtInPages = new ArrayList<>();

        static final List<String> lookups = new ArrayList<>();

        static final List<Object> readArticles = new ArrayList<>();

        static final List<String> readStories = new ArrayList<>();

        static String currentScreen;

        static SourceLookup observer;

        static boolean outsideStory;

        static void reset() {
            builtInPages.clear();
            lookups.clear();
            readArticles.clear();
            readStories.clear();
            currentScreen = "coverage";
            observer = null;
            outsideStory = false;
        }

        static void selectSource(String url) {
            observer.onChanged(url);
        }

        @Implementation
        protected static Object currentScreen(Object navController) {
            return currentScreen;
        }

        @Implementation
        protected static void navigateInApp(Object navController, int action, Bundle arguments) {
            builtInPages.add(action);
        }

        @Implementation
        protected static boolean opensOutsideStory(Activity activity) {
            return outsideStory;
        }

        @Implementation
        protected static void observeSelectedSource(Object sourceFinder, Object lookup) {
            observer = (SourceLookup) lookup;
        }

        @Implementation
        protected static void stopObservingSelectedSource(Object sourceFinder, Object lookup) {
            observer = null;
        }

        @Implementation
        protected static void findSource(Object sourceFinder, String storyId, String sourceId, Serializable sortOrder,
                List<?> filters, String coverage) {
            lookups.add(storyId + "/" + sourceId + "/" + coverage);
        }

        @Implementation
        protected static String articleUrl(Object source) {
            return (String) source;
        }

        @Implementation
        protected static void trackArticleOpened(Object openTracker, Object source) {
            readArticles.add(source);
        }

        @Implementation
        protected static void trackStoryOpened(Object sourceFinder, String storyId) {
            readStories.add(storyId);
        }

    }

}
