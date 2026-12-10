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
package app.hxreborn.extension.aliexpress.coins;

import org.json.JSONObject;

class BrowseTask {

    private static final String UNTITLED = "Browse task";

    final String instanceId;

    final int remaining;

    final int joinedRounds;

    final boolean needsCountdown;

    private final String title;

    private final int roundLimit;

    BrowseTask(String instanceId, JSONObject material, boolean needsCountdown) {
        this.instanceId = instanceId;
        this.needsCountdown = needsCountdown;
        this.title = material.optString("mainTitle").trim();
        this.joinedRounds = material.optInt("timesJoined");
        this.roundLimit = material.optInt("timesLimit");
        this.remaining = this.roundLimit - this.joinedRounds;
    }

    String progressAfter(int rounds) {
        String name = this.title.isEmpty() ? UNTITLED : this.title;
        return name + " " + (this.joinedRounds + rounds) + "/" + this.roundLimit;
    }

}
