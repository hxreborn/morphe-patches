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

final class ProductClickTask extends BrowseTask {

    final String taskId;

    final int coinsPerRound;

    private final int clicksPerRound;

    private final int currentProgress;

    private ProductClickTask(String instanceId, String taskId, int clicksPerRound, JSONObject material) {
        super(instanceId, material, false);
        this.taskId = taskId;
        this.clicksPerRound = clicksPerRound;
        this.currentProgress = Math.max(0, Math.min(material.optInt("currentProgress"), clicksPerRound));
        this.coinsPerRound = material.optInt("interestNum");
    }

    static ProductClickTask fromMaterial(String instanceId, JSONObject material) {
        String taskId = material.optString("taskId", null);
        int clicksPerRound = material.optInt("countThreshold");
        if (taskId == null || clicksPerRound <= 0) {
            return null;
        }
        return new ProductClickTask(instanceId, taskId, clicksPerRound, material);
    }

    int clicksThroughRound(int round) {
        return round * this.clicksPerRound - this.currentProgress;
    }

    int expectedJoinedRounds(int round) {
        return this.joinedRounds + round;
    }

}
