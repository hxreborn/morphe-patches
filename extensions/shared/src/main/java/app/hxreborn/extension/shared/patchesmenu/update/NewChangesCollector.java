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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class NewChangesCollector implements ChangelogCollector {

    private final BundleVersion installed;

    private final BundleVersion live;

    private final CheckScope checkScope;

    private final List<String> shas = new ArrayList<>();

    private final List<ChangeEntry> entries = new ArrayList<>();

    private final Set<String> installedShas = new HashSet<>();

    private boolean active;

    private boolean installedSection;

    private boolean reachedReadLimit;

    NewChangesCollector(BundleVersion installed, BundleVersion live, CheckScope checkScope) {
        this.installed = installed;
        this.live = live;
        this.checkScope = checkScope;
    }

    @Override
    public boolean onHeading(BundleVersion version, String headingVersion, String date) {
        this.active = false;
        this.installedSection = false;
        if (version == null) {
            return true;
        }
        if (version.compareTo(this.installed) <= 0) {
            if (!isInstalledCycle(version)) {
                return false;
            }
            this.installedSection = true;
            return true;
        }
        this.active = version.compareTo(this.live) <= 0;
        return true;
    }

    @Override
    public void onEntry(ChangeType type, EntryLine entry) {
        if (this.installedSection) {
            if (entry.sha != null) {
                this.installedShas.add(entry.sha);
            }
        } else if (this.active) {
            this.shas.add(entry.sha);
            this.entries.add((type != null) ? ScopeMatcher.match(entry.text, type, entry.sha, this.checkScope) : null);
        }
    }

    @Override
    public void onReadLimit() {
        this.reachedReadLimit = true;
    }

    NewChanges result() {
        if (this.reachedReadLimit) {
            return null;
        }
        List<ChangeEntry> appChanges = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        boolean anyChange = false;
        for (int index = 0; index < this.entries.size(); index++) {
            String sha = this.shas.get(index);
            if (sha != null && (this.installedShas.contains(sha) || !seen.add(sha))) {
                continue;
            }
            anyChange = true;
            ChangeEntry entry = this.entries.get(index);
            if (entry != null) {
                appChanges.add(entry);
            }
        }
        return new NewChanges(appChanges, anyChange);
    }

    private boolean isInstalledCycle(BundleVersion version) {
        return this.installed.isPreRelease() && version.isPreRelease() && version.isSameRelease(this.installed);
    }

}
