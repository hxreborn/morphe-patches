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

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ChangelogRelease {

    public final String baseVersion;

    public final String date;

    public final boolean installed;

    public final List<ChangeEntry> changes;

    final List<String> headingVersions;

    public ChangelogRelease(String baseVersion, String date, boolean installed, List<ChangeEntry> changes) {
        this(baseVersion, date, installed, changes, Collections.<String>emptyList());
    }

    ChangelogRelease(String baseVersion, String date, boolean installed, List<ChangeEntry> changes,
            List<String> headingVersions) {
        this.baseVersion = baseVersion;
        this.date = date;
        this.installed = installed;
        this.changes = Collections.unmodifiableList(changes);
        this.headingVersions = Collections.unmodifiableList(headingVersions);
    }

    ChangelogRelease withInstalled(BundleVersion installedVersion) {
        boolean exact = false;
        if (!this.headingVersions.isEmpty()) {
            BundleVersion newest = BundleVersion.parse(this.headingVersions.get(0));
            exact = newest != null && newest.compareTo(installedVersion) == 0;
        }
        return new ChangelogRelease(this.baseVersion, this.date, exact, this.changes, this.headingVersions);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ChangelogRelease)) {
            return false;
        }
        ChangelogRelease release = (ChangelogRelease) other;
        return this.installed == release.installed && Objects.equals(this.baseVersion, release.baseVersion)
                && Objects.equals(this.date, release.date) && this.changes.equals(release.changes)
                && this.headingVersions.equals(release.headingVersions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.baseVersion, this.date, this.installed, this.changes, this.headingVersions);
    }

}
