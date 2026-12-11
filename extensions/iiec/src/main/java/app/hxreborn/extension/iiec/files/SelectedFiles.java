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
package app.hxreborn.extension.iiec.files;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class SelectedFiles {

    private final Set<String> paths = new HashSet<>();

    boolean isEmpty() {
        return this.paths.isEmpty();
    }

    boolean contains(String path) {
        return this.paths.contains(path);
    }

    void toggle(String path) {
        if (!this.paths.remove(path)) {
            this.paths.add(path);
        }
    }

    void addAll(Collection<String> listedPaths) {
        this.paths.addAll(listedPaths);
    }

    void clear() {
        this.paths.clear();
    }

    void retainListed(Collection<String> listedPaths) {
        this.paths.retainAll(listedPaths);
    }

    List<String> inListOrder(List<String> listedPaths) {
        List<String> ordered = new ArrayList<>();
        for (String path : listedPaths) {
            if (this.paths.contains(path)) {
                ordered.add(path);
            }
        }
        return ordered;
    }

    String openLabel() {
        int count = this.paths.size();
        return (count == 1) ? "Open 1 file" : "Open " + count + " files";
    }

}
