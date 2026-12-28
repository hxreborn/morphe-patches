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
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

@SuppressWarnings("unused")
public final class StoryFilter {

    private static final String LOG_TAG = "hxFlipboard";

    private static final long STORY_DELIVERY_TIMEOUT_MS = 2000;

    private static final int STORIES_THAT_FILL_A_SCREEN = 5;

    private static final int LOAD_MORE_DISTANCE = 5;

    private static final Set<String> SHOWN_ON_FULLY_HIDDEN_PAGES = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private StoryFilter() {
    }

    static boolean hidesPaywalledStories() {
        return false;
    }

    static boolean hidesVideoStories() {
        return false;
    }

    static boolean isPaywalled(Object story) {
        return false;
    }

    static boolean isVideo(Object story) {
        return false;
    }

    static boolean isSectionCover(Object story) {
        return false;
    }

    static String storyId(Object story) {
        return null;
    }

    static List<?> groupedStories(Object story) {
        return null;
    }

    static Object referredStory(Object story) {
        return null;
    }

    static List<?> loadedStories(Object section) {
        return Collections.emptyList();
    }

    static boolean isMuted(Object section, Object story) {
        return false;
    }

    static boolean isFetching(Object section) {
        return false;
    }

    static void publish(Object section, Object story) {
    }

    static void loadMore(Object section) {
    }

    public static boolean isHidden(Object story) {
        if (!isFiltered(story)) {
            return false;
        }
        String id = storyId(story);
        return id == null || !SHOWN_ON_FULLY_HIDDEN_PAGES.contains(id);
    }

    public static List<?> withoutFilteredStories(List<?> stories) {
        if (stories == null) {
            return null;
        }
        List<Object> kept = new ArrayList<>(stories.size());
        for (Object story : stories) {
            if (!isFiltered(story)) {
                kept.add(story);
            }
        }
        return (kept.size() != stories.size()) ? kept : stories;
    }

    public static void showFullyHiddenPage(Object section, List<?> stories) {
        List<?> page = stories.subList(newPageStart(loadedStories(section), stories), stories.size());
        for (Object story : page) {
            if (!isSectionCover(story) && !isMuted(section, story)) {
                return;
            }
        }
        boolean fetching = isFetching(section);
        if (fetching) {
            awaitStoryDelivery();
        }
        for (Object story : page) {
            keepVisible(story);
        }
        if (!fetching) {
            return;
        }
        for (Object story : page) {
            if (!isSectionCover(story) && !isMuted(section, story)) {
                publish(section, story);
            }
        }
    }

    public static void loadPastHiddenStories(Object section) {
        List<?> stories = loadedStories(section);
        int visibleCount = 0;
        int lastVisible = -1;
        for (int index = 0; index < stories.size(); index++) {
            if (!isMuted(section, stories.get(index))) {
                visibleCount++;
                lastVisible = index;
            }
        }
        if (visibleCount == stories.size()) {
            return;
        }
        int hiddenAtEnd = stories.size() - 1 - lastVisible;
        if (visibleCount < STORIES_THAT_FILL_A_SCREEN || hiddenAtEnd >= LOAD_MORE_DISTANCE) {
            new Handler(Looper.getMainLooper()).post(() -> loadMore(section));
        }
    }

    private static void awaitStoryDelivery() {
        Looper mainLooper = Looper.getMainLooper();
        if (Looper.myLooper() == mainLooper) {
            return;
        }
        CountDownLatch delivered = new CountDownLatch(1);
        new Handler(mainLooper).post(delivered::countDown);
        try {
            if (!delivered.await(STORY_DELIVERY_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                Log.w(LOG_TAG, "Main thread did not finish showing the fetched stories in time");
            }
        } catch (InterruptedException ex) {
            Log.w(LOG_TAG, "Interrupted while waiting for the fetched stories", ex);
            Thread.currentThread().interrupt();
        }
    }

    private static boolean isFiltered(Object story) {
        return (hidesPaywalledStories() && isPaywalled(story)) || (hidesVideoStories() && isVideo(story));
    }

    private static void keepVisible(Object story) {
        String id = storyId(story);
        if (id != null && isFiltered(story)) {
            SHOWN_ON_FULLY_HIDDEN_PAGES.add(id);
        }
        Object referred = referredStory(story);
        if (referred != null) {
            keepVisible(referred);
        }
        List<?> grouped = groupedStories(story);
        if (grouped != null) {
            for (Object child : grouped) {
                keepVisible(child);
            }
        }
    }

    private static int newPageStart(List<?> loaded, List<?> stories) {
        int count = loaded.size();
        boolean extendsLoaded = count > 0 && count < stories.size() && loaded.get(0) == stories.get(0)
                && loaded.get(count - 1) == stories.get(count - 1);
        return extendsLoaded ? count : 0;
    }

}
