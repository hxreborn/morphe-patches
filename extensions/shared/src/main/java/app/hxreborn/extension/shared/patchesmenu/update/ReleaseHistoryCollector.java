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
package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class ReleaseHistoryCollector implements ChangelogCollector {

    private static final int MAX_COLLECTED_VERSIONS = 5;

    private static final int MAX_READ_VERSIONS = 15;

    private static final char PRE_RELEASE_MARK = '-';

    private static final char BUILD_MARK = '+';

    private final CheckScope checkScope;

    private final Map<String, ReleaseDraft> drafts = new LinkedHashMap<>();

    private final Set<String> seenShas = new HashSet<>();

    private ReleaseDraft current;

    private CheckScope releaseScope;

    ReleaseHistoryCollector(CheckScope checkScope) {
        this.checkScope = checkScope;
    }

    @Override
    public boolean onHeading(BundleVersion version, String headingVersion, String date) {
        this.current = null;
        if (version == null) {
            return true;
        }
        String base = baseOf(headingVersion);
        ReleaseDraft draft = this.drafts.get(base);
        if (draft == null) {
            if (isEnough()) {
                return false;
            }
            draft = new ReleaseDraft(base);
            this.drafts.put(base, draft);
        }
        draft.addHeading(headingVersion, date);
        this.current = draft;
        this.releaseScope = this.checkScope.forRelease(version);
        return true;
    }

    @Override
    public void onEntry(ChangeType type, EntryLine entry) {
        if (this.current == null || type == null) {
            return;
        }
        if (entry.sha != null && !this.seenShas.add(entry.sha)) {
            return;
        }
        ChangeEntry change = ScopeMatcher.match(entry.text, type, entry.sha, this.releaseScope);
        if (change != null) {
            this.current.changes.add(change);
        }
    }

    @Override
    public void onReadLimit() {
        if (this.current != null) {
            this.drafts.remove(this.current.baseVersion);
        }
    }

    List<ChangelogRelease> releases() {
        List<ChangelogRelease> releases = new ArrayList<>();
        for (ReleaseDraft draft : this.drafts.values()) {
            if (!draft.changes.isEmpty()) {
                releases.add(draft.toRelease());
            }
        }
        return releases;
    }

    private boolean isEnough() {
        if (this.drafts.size() >= MAX_READ_VERSIONS) {
            return true;
        }
        int withChanges = 0;
        for (ReleaseDraft draft : this.drafts.values()) {
            if (!draft.changes.isEmpty()) {
                withChanges++;
            }
        }
        return withChanges >= MAX_COLLECTED_VERSIONS;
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
