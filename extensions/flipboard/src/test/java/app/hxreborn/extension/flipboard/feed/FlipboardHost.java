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

import java.util.List;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@Implements(StoryFilter.class)
@SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
public final class FlipboardHost {

    @Implementation
    protected static boolean hidesPaywalledStories() {
        return Feed.hidesPaywalledStories;
    }

    @Implementation
    protected static boolean hidesVideoStories() {
        return Feed.hidesVideoStories;
    }

    @Implementation
    protected static boolean isPaywalled(Object story) {
        return ((Story) story).paywalled;
    }

    @Implementation
    protected static boolean isVideo(Object story) {
        return ((Story) story).video;
    }

    @Implementation
    protected static boolean isSectionCover(Object story) {
        return ((Story) story).sectionCover;
    }

    @Implementation
    protected static String storyId(Object story) {
        return ((Story) story).id;
    }

    @Implementation
    protected static List<?> groupedStories(Object story) {
        return ((Story) story).grouped;
    }

    @Implementation
    protected static Object referredStory(Object story) {
        return ((Story) story).referred;
    }

    @Implementation
    protected static List<?> loadedStories(Object section) {
        return ((Feed) section).loaded;
    }

    @Implementation
    protected static boolean isMuted(Object section, Object story) {
        Story candidate = (Story) story;
        if (candidate.mutedByReader || StoryFilter.isHidden(candidate)) {
            return true;
        }
        if (candidate.referred != null) {
            return isMuted(section, candidate.referred);
        }
        if (candidate.grouped == null) {
            return false;
        }
        for (Story grouped : candidate.grouped) {
            if (!isMuted(section, grouped)) {
                return false;
            }
        }
        return true;
    }

    @Implementation
    protected static boolean isFetching(Object section) {
        return ((Feed) section).fetching;
    }

    @Implementation
    protected static void publish(Object section, Object story) {
        ((Feed) section).published.add(story);
    }

    @Implementation
    protected static void loadMore(Object section) {
        ((Feed) section).loadMoreRequests++;
    }

}
