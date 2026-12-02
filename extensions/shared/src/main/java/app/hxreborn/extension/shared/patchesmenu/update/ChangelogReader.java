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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class ChangelogReader {

    private ChangelogReader() {
    }

    static NewChanges read(InputStream stream, BundleVersion installed, BundleVersion live, CheckScope checkScope)
            throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return parse(reader, installed, live, checkScope);
        }
    }

    private static NewChanges parse(BufferedReader reader, BundleVersion installed, BundleVersion live,
            CheckScope checkScope) throws IOException {
        List<String> shas = new ArrayList<>();
        List<ChangeEntry> entries = new ArrayList<>();
        Set<String> installedShas = new HashSet<>();
        boolean first = true;
        boolean active = false;
        boolean installedSection = false;
        ChangeType type = null;
        String line;
        while ((line = reader.readLine()) != null) {
            if (first) {
                line = ChangelogLines.withoutByteOrderMark(line);
            }
            String headingVersion = ChangelogLines.headingVersion(line);
            if (headingVersion != null) {
                BundleVersion version = BundleVersion.parse(headingVersion);
                if (version == null && first) {
                    return null;
                }
                first = false;
                type = null;
                active = false;
                installedSection = false;
                if (version != null) {
                    if (version.compareTo(installed) <= 0) {
                        if (!isInstalledCycle(version, installed)) {
                            break;
                        }
                        installedSection = true;
                        continue;
                    }
                    active = version.compareTo(live) <= 0;
                }
                continue;
            }
            if (first) {
                return null;
            }
            if (ChangelogLines.isSection(line)) {
                type = ChangelogLines.sectionType(line);
            } else if (installedSection && ChangelogLines.isEntry(line)) {
                String sha = ChangelogLines.entry(line).sha;
                if (sha != null) {
                    installedShas.add(sha);
                }
            } else if (active && ChangelogLines.isEntry(line)) {
                EntryLine entry = ChangelogLines.entry(line);
                shas.add(entry.sha);
                entries.add((type != null) ? ScopeMatcher.match(entry.text, type, entry.sha, checkScope) : null);
            }
        }
        return first ? null : newChanges(shas, entries, installedShas);
    }

    private static boolean isInstalledCycle(BundleVersion version, BundleVersion installed) {
        return installed.isPreRelease() && version.isPreRelease() && version.isSameRelease(installed);
    }

    private static NewChanges newChanges(List<String> shas, List<ChangeEntry> entries, Set<String> installedShas) {
        List<ChangeEntry> appChanges = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        boolean anyChange = false;
        for (int index = 0; index < entries.size(); index++) {
            String sha = shas.get(index);
            if (sha != null && (installedShas.contains(sha) || !seen.add(sha))) {
                continue;
            }
            anyChange = true;
            ChangeEntry entry = entries.get(index);
            if (entry != null) {
                appChanges.add(entry);
            }
        }
        return new NewChanges(appChanges, anyChange);
    }

}
