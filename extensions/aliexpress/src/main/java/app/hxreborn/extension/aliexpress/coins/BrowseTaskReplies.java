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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class BrowseTaskReplies {

    private static final int BROWSE_TASK_TYPE = 0;

    private static final int COMPLETED_STATUS = 2;

    private static final String APP_COMPONENT = "app";

    private BrowseTaskReplies() {
    }

    static List<BrowseTask> openTasks(Object deliveryReply) {
        JSONObject reply = json(deliveryReply);
        JSONArray groups = (reply != null) ? reply.optJSONArray("result") : null;
        if (groups == null) {
            return null;
        }
        List<BrowseTask> tasks = new ArrayList<>();
        for (int group = 0; group < groups.length(); group++) {
            JSONObject entry = groups.optJSONObject(group);
            JSONArray materials = (entry != null) ? entry.optJSONArray("materials") : null;
            for (int index = 0; materials != null && index < materials.length(); index++) {
                BrowseTask task = openTask(materials.optJSONObject(index));
                if (task != null) {
                    tasks.add(task);
                }
            }
        }
        return tasks;
    }

    private static BrowseTask openTask(JSONObject material) {
        if (material == null || material.optInt("type", -1) != BROWSE_TASK_TYPE
                || material.optInt("instanceStatus") == COMPLETED_STATUS) {
            return null;
        }
        JSONObject behavior = json(material.optString("behaviorConfig", null));
        if (behavior == null || !APP_COMPONENT.equals(behavior.optString("componentType"))
                || behavior.optInt("time") <= 0) {
            return null;
        }
        String instanceId = material.optString("taskInstanceId", null);
        int remaining = material.optInt("timesLimit") - material.optInt("timesJoined");
        return (instanceId != null && remaining > 0) ? new BrowseTask(instanceId, remaining) : null;
    }

    static JSONObject openedTask(Object iconReply) {
        JSONObject reply = json(iconReply);
        JSONObject task = (reply != null) ? reply.optJSONObject("result") : null;
        if (task == null || task.optInt("instanceStatus") == COMPLETED_STATUS || task.optInt("duration") <= 0
                || task.optString("sceneId", "").isEmpty()) {
            return null;
        }
        return task;
    }

    static int collectedCoins(Object completeReply) {
        JSONObject reply = json(completeReply);
        JSONObject result = (reply != null) ? reply.optJSONObject("result") : null;
        if (result == null || !result.optBoolean("completeSuccess")) {
            return -1;
        }
        JSONObject issued = result.optJSONObject("interestIssueResultMap");
        int coins = 0;
        Iterator<String> keys = (issued != null) ? issued.keys() : Collections.<String>emptyIterator();
        while (keys.hasNext()) {
            JSONObject interest = issued.optJSONObject(keys.next());
            if (interest != null && interest.optBoolean("issueHandleResult")) {
                coins += interest.optInt("interestNum");
            }
        }
        return coins;
    }

    private static JSONObject json(Object reply) {
        if (!(reply instanceof String)) {
            return null;
        }
        try {
            return new JSONObject((String) reply);
        } catch (JSONException ex) {
            return null;
        }
    }

}
