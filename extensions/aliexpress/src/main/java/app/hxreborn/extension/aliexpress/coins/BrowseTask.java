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

final class BrowseTask {

    enum Kind {

        TIMED, PRODUCT_CLICKS

    }

    final String instanceId;

    final int remaining;

    final Kind kind;

    final String taskId;

    final int clicksPerRound;

    final int currentProgress;

    final int coinsPerRound;

    final int joinedRounds;

    private BrowseTask(String instanceId, int remaining, Kind kind, String taskId, int clicksPerRound,
            int currentProgress, int coinsPerRound, int joinedRounds) {
        this.instanceId = instanceId;
        this.remaining = remaining;
        this.kind = kind;
        this.taskId = taskId;
        this.clicksPerRound = clicksPerRound;
        this.currentProgress = currentProgress;
        this.coinsPerRound = coinsPerRound;
        this.joinedRounds = joinedRounds;
    }

    static BrowseTask timed(String instanceId, int remaining) {
        return new BrowseTask(instanceId, remaining, Kind.TIMED, null, 0, 0, 0, 0);
    }

    static BrowseTask productClicks(String instanceId, int remaining, String taskId, int clicksPerRound,
            int currentProgress, int coinsPerRound, int joinedRounds) {
        return new BrowseTask(instanceId, remaining, Kind.PRODUCT_CLICKS, taskId, clicksPerRound, currentProgress,
                coinsPerRound, joinedRounds);
    }

}
