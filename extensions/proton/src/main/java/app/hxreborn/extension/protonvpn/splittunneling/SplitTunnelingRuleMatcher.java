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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class SplitTunnelingRuleMatcher {

    private final Set<SplitTunnelingCategory> categories;

    private final List<String> keywords;

    SplitTunnelingRuleMatcher(Set<SplitTunnelingCategory> categories, List<String> keywords) {
        this.categories = categories;
        this.keywords = keywords;
    }

    List<SplitTunnelingApp> select(List<SplitTunnelingApp> apps) {
        final List<SplitTunnelingApp> selected = new ArrayList<>();
        for (SplitTunnelingApp app : apps) {
            if (matches(app)) {
                selected.add(app);
            }
        }
        return selected;
    }

    boolean matches(SplitTunnelingApp app) {
        for (SplitTunnelingCategory category : this.categories) {
            if (category.contains(app)) {
                return true;
            }
        }

        final String name = normalize(app.label);
        for (String keyword : this.keywords) {
            final String normalizedKeyword = normalize(keyword);
            if (startsAWord(name, normalizedKeyword)) {
                return true;
            }
            if (app.words.contains(normalizedKeyword)) {
                return true;
            }
        }
        return false;
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT);
    }

    private static boolean startsAWord(String name, String keyword) {
        int index = name.indexOf(keyword);
        while (index >= 0) {
            if (index == 0 || !Character.isLetterOrDigit(name.charAt(index - 1))) {
                return true;
            }
            index = name.indexOf(keyword, index + 1);
        }
        return false;
    }

}
