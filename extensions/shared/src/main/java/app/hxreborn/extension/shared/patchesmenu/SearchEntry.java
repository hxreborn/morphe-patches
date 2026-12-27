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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;
import java.util.List;

public final class SearchEntry {

    final String title;

    final String description;

    final String group;

    private final SearchText titleText;

    private final SearchText descriptionText;

    private final SearchText groupText;

    public SearchEntry(String title, String description, String group) {
        this.title = title;
        this.description = description;
        this.group = group;
        this.titleText = new SearchText(title);
        this.descriptionText = new SearchText(description);
        this.groupText = new SearchText(group);
    }

    SearchMatch match(List<String> words, MatchPrecision precision) {
        List<TextRange> titleRanges = new ArrayList<>();
        List<TextRange> descriptionRanges = new ArrayList<>();
        for (String word : words) {
            List<TextRange> inTitle = this.titleText.find(word, precision);
            List<TextRange> inDescription = this.descriptionText.find(word, precision);
            if (inTitle.isEmpty() && inDescription.isEmpty() && this.groupText.find(word, precision).isEmpty()) {
                return null;
            }
            titleRanges.addAll(inTitle);
            descriptionRanges.addAll(inDescription);
        }
        return (titleRanges.isEmpty() && descriptionRanges.isEmpty()) ? null
                : new SearchMatch(this, titleRanges, descriptionRanges);
    }

    boolean isInGroupNamed(List<String> words) {
        return this.groupText.words().containsAll(words);
    }

    boolean isInGroupMatching(List<String> words, MatchPrecision precision) {
        for (String word : words) {
            if (this.groupText.find(word, precision).isEmpty()) {
                return false;
            }
        }
        return true;
    }

}
