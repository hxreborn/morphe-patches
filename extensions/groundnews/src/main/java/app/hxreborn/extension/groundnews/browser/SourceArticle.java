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
import java.util.Collections;
import java.util.List;

import android.content.Intent;
import android.os.Bundle;

final class SourceArticle {

    static final String FULL_COVERAGE = "all";

    final String storyId;

    final String sourceId;

    final Serializable sortOrder;

    final List<?> filters;

    final String coverage;

    final boolean countsAsStoryOpen;

    private SourceArticle(String storyId, String sourceId, Serializable sortOrder, List<?> filters, String coverage,
            boolean countsAsStoryOpen) {
        this.storyId = storyId;
        this.sourceId = sourceId;
        this.sortOrder = sortOrder;
        this.filters = filters;
        this.coverage = coverage;
        this.countsAsStoryOpen = countsAsStoryOpen;
    }

    static SourceArticle fromNavigation(Bundle arguments, boolean opensOutsideStory) {
        final Object filters = arguments.get("filter_oder");
        return new SourceArticle(arguments.getString("event_id", ""), arguments.getString("source_id", ""),
                arguments.getSerializable("sort_oder"),
                (filters instanceof List) ? (List<?>) filters : Collections.emptyList(),
                arguments.getString("source_type", FULL_COVERAGE), opensOutsideStory);
    }

    static SourceArticle fromIntent(Intent page, String coverage) {
        final Bundle extras = page.getExtras();
        return new SourceArticle(extras.getString("eventId", ""), extras.getString("sourceId", ""),
                extras.getSerializable("sort"), Collections.emptyList(), coverage, FULL_COVERAGE.equals(coverage));
    }

}
