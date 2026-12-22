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
package app.hxreborn.extension.keepa.wishlist;

import org.json.JSONException;
import org.json.JSONObject;

final class SyncResult {

    final SyncStatus status;

    final long finishedAt;

    final int added;

    final int removed;

    final int left;

    final int unknown;

    SyncResult(SyncStatus status, long finishedAt, int added, int removed, int left, int unknown) {
        this.status = status;
        this.finishedAt = finishedAt;
        this.added = added;
        this.removed = removed;
        this.left = left;
        this.unknown = unknown;
    }

    static SyncResult fromJson(JSONObject json) throws JSONException {
        return new SyncResult(SyncStatus.valueOf(json.getString("status")), json.getLong("finishedAt"),
                json.getInt("added"), json.getInt("removed"), json.getInt("left"), json.getInt("unknown"));
    }

    JSONObject toJson() throws JSONException {
        return new JSONObject().put("status", this.status.name())
            .put("finishedAt", this.finishedAt)
            .put("added", this.added)
            .put("removed", this.removed)
            .put("left", this.left)
            .put("unknown", this.unknown);
    }

}
