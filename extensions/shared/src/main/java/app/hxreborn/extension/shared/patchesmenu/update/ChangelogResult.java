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
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ChangelogResult {

    public final ChangelogStatus status;

    public final List<ChangelogRelease> releases;

    public ChangelogResult(ChangelogStatus status, List<ChangelogRelease> releases) {
        this.status = status;
        this.releases = Collections.unmodifiableList(releases);
    }

    public static ChangelogResult loading() {
        return new ChangelogResult(ChangelogStatus.LOADING, Collections.emptyList());
    }

    static ChangelogResult failed() {
        return new ChangelogResult(ChangelogStatus.FAILED, Collections.emptyList());
    }

    static ChangelogResult loaded(List<ChangelogRelease> releases, BundleVersion installed) {
        List<ChangelogRelease> marked = new ArrayList<>();
        for (ChangelogRelease release : releases) {
            marked.add(release.withInstalled(installed));
        }
        return new ChangelogResult(ChangelogStatus.LOADED, marked);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ChangelogResult)) {
            return false;
        }
        ChangelogResult result = (ChangelogResult) other;
        return this.status == result.status && this.releases.equals(result.releases);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.status, this.releases);
    }

}
