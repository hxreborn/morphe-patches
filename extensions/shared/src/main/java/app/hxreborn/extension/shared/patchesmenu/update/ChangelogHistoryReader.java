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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class ChangelogHistoryReader {

    private static final int MAX_COLLECTED_VERSIONS = 5;

    private static final int MAX_READ_VERSIONS = 15;

    private static final long READ_BUDGET_CHARS = 1024L * 1024L;

    private static final char PRE_RELEASE_MARK = '-';

    private static final char BUILD_MARK = '+';

    private ChangelogHistoryReader() {
    }

    static List<ChangelogRelease> read(InputStream stream, CheckScope checkScope) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return parse(reader, checkScope);
        }
    }

    private static List<ChangelogRelease> parse(BufferedReader reader, CheckScope checkScope) throws IOException {
        Map<String, ReleaseDraft> drafts = new LinkedHashMap<>();
        Set<String> seenShas = new HashSet<>();
        ReleaseDraft current = null;
        ChangeType type = null;
        boolean first = true;
        long readChars = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            readChars += line.length() + 1;
            if (readChars > READ_BUDGET_CHARS) {
                if (current != null) {
                    drafts.remove(current.baseVersion);
                }
                break;
            }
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
                current = null;
                if (version != null) {
                    String base = baseOf(headingVersion);
                    current = drafts.get(base);
                    if (current == null) {
                        if (isEnough(drafts)) {
                            break;
                        }
                        current = new ReleaseDraft(base);
                        drafts.put(base, current);
                    }
                    current.addHeading(headingVersion, ChangelogLines.headingDate(line));
                }
                continue;
            }
            if (first) {
                return null;
            }
            if (ChangelogLines.isSection(line)) {
                type = ChangelogLines.sectionType(line);
            } else if (current != null && type != null && ChangelogLines.isEntry(line)) {
                addEntry(current, type, ChangelogLines.entry(line), seenShas, checkScope);
            }
        }
        return first ? null : releasesWithChanges(drafts);
    }

    private static void addEntry(ReleaseDraft draft, ChangeType type, EntryLine entry, Set<String> seenShas,
            CheckScope checkScope) {
        if (entry.sha != null && !seenShas.add(entry.sha)) {
            return;
        }
        ChangeEntry change = ScopeMatcher.match(entry.text, type, entry.sha, checkScope);
        if (change != null) {
            draft.changes.add(change);
        }
    }

    private static boolean isEnough(Map<String, ReleaseDraft> drafts) {
        if (drafts.size() >= MAX_READ_VERSIONS) {
            return true;
        }
        int withChanges = 0;
        for (ReleaseDraft draft : drafts.values()) {
            if (!draft.changes.isEmpty()) {
                withChanges++;
            }
        }
        return withChanges >= MAX_COLLECTED_VERSIONS;
    }

    private static List<ChangelogRelease> releasesWithChanges(Map<String, ReleaseDraft> drafts) {
        List<ChangelogRelease> releases = new ArrayList<>();
        for (ReleaseDraft draft : drafts.values()) {
            if (!draft.changes.isEmpty()) {
                releases.add(draft.toRelease());
            }
        }
        return releases;
    }

    private static String baseOf(String headingVersion) {
        int end = headingVersion.length();
        for (int index = 0; index < headingVersion.length(); index++) {
            char mark = headingVersion.charAt(index);
            if (mark == PRE_RELEASE_MARK || mark == BUILD_MARK) {
                end = index;
                break;
            }
        }
        return headingVersion.substring(0, end);
    }

}
