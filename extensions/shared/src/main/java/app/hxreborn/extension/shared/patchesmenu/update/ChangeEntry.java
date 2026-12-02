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

import java.util.Objects;

public final class ChangeEntry {

    public final ChangeType type;

    public final String scope;

    public final String text;

    public final String sha;

    public ChangeEntry(ChangeType type, String scope, String text, String sha) {
        this.type = type;
        this.scope = scope;
        this.text = text;
        this.sha = sha;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ChangeEntry)) {
            return false;
        }
        ChangeEntry entry = (ChangeEntry) other;
        return this.type == entry.type && Objects.equals(this.scope, entry.scope)
                && Objects.equals(this.text, entry.text) && Objects.equals(this.sha, entry.sha);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.type, this.scope, this.text, this.sha);
    }

}
