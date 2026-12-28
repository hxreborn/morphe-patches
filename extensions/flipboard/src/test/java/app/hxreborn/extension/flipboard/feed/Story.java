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

final class Story {

    final String id;

    boolean paywalled;

    boolean video;

    boolean sectionCover;

    boolean mutedByReader;

    List<Story> grouped;

    Story referred;

    private Story(String id) {
        this.id = id;
    }

    static Story free(String id) {
        return new Story(id);
    }

    static Story paywalled(String id) {
        Story story = new Story(id);
        story.paywalled = true;
        return story;
    }

    static Story video(String id) {
        Story story = new Story(id);
        story.video = true;
        return story;
    }

    static Story muted(String id) {
        Story story = new Story(id);
        story.mutedByReader = true;
        return story;
    }

    static Story cover(String id) {
        Story story = new Story(id);
        story.sectionCover = true;
        return story;
    }

    static Story referringTo(String id, Story referred) {
        Story story = new Story(id);
        story.referred = referred;
        return story;
    }

    static Story group(String id, Story... stories) {
        Story story = new Story(id);
        story.grouped = List.of(stories);
        return story;
    }

}
