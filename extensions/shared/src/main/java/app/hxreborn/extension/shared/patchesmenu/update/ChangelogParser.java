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
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

final class ChangelogParser {

    private static final long READ_BUDGET_CHARS = 1024L * 1024L;

    private ChangelogParser() {
    }

    static boolean parse(InputStream stream, ChangelogCollector... collectors) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return parse(reader, new ArrayList<>(Arrays.asList(collectors)));
        }
    }

    private static boolean parse(BufferedReader reader, List<ChangelogCollector> active) throws IOException {
        boolean first = true;
        ChangeType type = null;
        long readChars = 0;
        String line;
        while (!active.isEmpty() && (line = reader.readLine()) != null) {
            readChars += line.length() + 1;
            if (readChars > READ_BUDGET_CHARS) {
                for (ChangelogCollector collector : active) {
                    collector.onReadLimit();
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
                    return false;
                }
                first = false;
                type = null;
                startRelease(active, version, headingVersion, ChangelogLines.headingDate(line));
                continue;
            }
            if (first) {
                return false;
            }
            if (ChangelogLines.isSection(line)) {
                type = ChangelogLines.sectionType(line);
            } else if (ChangelogLines.isEntry(line)) {
                EntryLine entry = ChangelogLines.entry(line);
                for (ChangelogCollector collector : active) {
                    collector.onEntry(type, entry);
                }
            }
        }
        return !first;
    }

    private static void startRelease(List<ChangelogCollector> active, BundleVersion version, String headingVersion,
            String date) {
        Iterator<ChangelogCollector> collectors = active.iterator();
        while (collectors.hasNext()) {
            if (!collectors.next().onHeading(version, headingVersion, date)) {
                collectors.remove();
            }
        }
    }

}
