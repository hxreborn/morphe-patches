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

public final class CheckResult {

    public final UpdateStatus status;

    public final String liveVersion;

    public final List<ChangeEntry> changes;

    public final boolean checkedNow;

    public CheckResult(UpdateStatus status, String liveVersion, List<ChangeEntry> changes, boolean checkedNow) {
        this.status = status;
        this.liveVersion = liveVersion;
        this.changes = Collections.unmodifiableList(changes);
        this.checkedNow = checkedNow;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CheckResult)) {
            return false;
        }
        CheckResult result = (CheckResult) other;
        return this.status == result.status && Objects.equals(this.liveVersion, result.liveVersion)
                && this.changes.equals(result.changes) && this.checkedNow == result.checkedNow;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.status, this.liveVersion, this.changes, this.checkedNow);
    }

}
