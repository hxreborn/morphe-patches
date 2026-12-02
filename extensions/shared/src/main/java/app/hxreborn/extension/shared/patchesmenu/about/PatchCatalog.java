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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class PatchCatalog {

    private static final String ENTRY_SEPARATOR = "\n";

    private static final String FIELD_SEPARATOR = "\t";

    private static final int FIELD_COUNT = 2;

    private static final String LIST_MARK = "- ";

    private static final String STATE_SEPARATOR = ": ";

    private final List<CatalogEntry> applied;

    private final List<CatalogEntry> notApplied;

    private PatchCatalog(List<CatalogEntry> applied, List<CatalogEntry> notApplied) {
        this.applied = Collections.unmodifiableList(applied);
        this.notApplied = Collections.unmodifiableList(notApplied);
    }

    static PatchCatalog parse(String catalog, Set<String> appliedNames) {
        List<CatalogEntry> applied = new ArrayList<>();
        List<CatalogEntry> notApplied = new ArrayList<>();
        if (catalog != null) {
            for (String line : catalog.split(ENTRY_SEPARATOR)) {
                CatalogEntry entry = entry(line);
                if (entry == null) {
                    continue;
                }
                if (appliedNames != null && appliedNames.contains(entry.name)) {
                    applied.add(entry);
                } else {
                    notApplied.add(entry);
                }
            }
        }
        Collections.sort(applied, (first, second) -> String.CASE_INSENSITIVE_ORDER.compare(first.name, second.name));
        Collections.sort(notApplied, (first, second) -> String.CASE_INSENSITIVE_ORDER.compare(first.name, second.name));
        return new PatchCatalog(applied, notApplied);
    }

    List<CatalogEntry> applied() {
        return this.applied;
    }

    List<CatalogEntry> notApplied() {
        return this.notApplied;
    }

    int total() {
        return this.applied.size() + this.notApplied.size();
    }

    String summary() {
        return this.applied.size() + " of " + total() + " applied";
    }

    String copyText(String appLabel, String bundleVersion, Map<String, String> stateLabels) {
        StringBuilder text = new StringBuilder();
        text.append(appLabel).append('\n');
        text.append("hxreborn patches ").append(bundleVersion);
        appendSection(text, "Applied", this.applied, stateLabels);
        appendSection(text, "Not applied", this.notApplied, stateLabels);
        return text.toString();
    }

    private static void appendSection(StringBuilder text, String title, List<CatalogEntry> entries,
            Map<String, String> stateLabels) {
        if (entries.isEmpty()) {
            return;
        }
        text.append('\n').append(title).append(" (").append(entries.size()).append(')');
        for (CatalogEntry entry : entries) {
            text.append('\n').append(LIST_MARK).append(entry.name);
            String state = stateLabels.get(entry.name);
            if (state != null) {
                text.append(STATE_SEPARATOR).append(state);
            }
        }
    }

    private static CatalogEntry entry(String line) {
        if (line.trim().isEmpty()) {
            return null;
        }
        String[] fields = line.split(FIELD_SEPARATOR, FIELD_COUNT);
        String name = fields[0].trim();
        if (name.isEmpty()) {
            return null;
        }
        String description = (fields.length > 1) ? fields[1].trim() : "";
        return new CatalogEntry(name, description);
    }

}
