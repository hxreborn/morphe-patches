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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class BrowseTaskReplies {

    private static final int BROWSE_TASK_TYPE = 0;

    private static final int PRODUCT_CLICK_TASK_TYPE = 26;

    private static final int COMPLETED_STATUS = 2;

    private static final String APP_COMPONENT = "app";

    private static final String PRODUCT_CLICK_ROUTE = "/coin-index/adclick.html";

    private static final String PRODUCT_CLICK_COMPONENT = "productClick";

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
        if (material == null || material.optInt("instanceStatus") == COMPLETED_STATUS) {
            return null;
        }
        JSONObject behavior = json(material.optString("behaviorConfig", null));
        if (behavior == null) {
            return null;
        }
        String instanceId = material.optString("taskInstanceId", null);
        int remaining = material.optInt("timesLimit") - material.optInt("timesJoined");
        if (instanceId == null || remaining <= 0) {
            return null;
        }
        if (material.optInt("type", -1) == BROWSE_TASK_TYPE && APP_COMPONENT.equals(behavior.optString("componentType"))
                && behavior.optInt("time") > 0) {
            return BrowseTask.timed(instanceId, remaining);
        }
        String url = behavior.optString("url", "");
        String taskId = material.optString("taskId", null);
        int clicksPerRound = material.optInt("countThreshold");
        if (material.optInt("type", -1) == PRODUCT_CLICK_TASK_TYPE && url.contains(PRODUCT_CLICK_ROUTE)
                && url.contains("componentType=" + PRODUCT_CLICK_COMPONENT) && taskId != null && clicksPerRound > 0) {
            int currentProgress = Math.max(0, Math.min(material.optInt("currentProgress"), clicksPerRound));
            return BrowseTask.productClicks(instanceId, remaining, taskId, clicksPerRound, currentProgress,
                    material.optInt("interestNum"), material.optInt("timesJoined"));
        }
        return null;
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

    static List<String> recommendationProductIds(Object recommendationReply) {
        JSONObject reply = json(recommendationReply);
        JSONArray results = (reply != null) ? reply.optJSONArray("result") : null;
        Set<String> productIds = new LinkedHashSet<>();
        for (int resultIndex = 0; results != null && resultIndex < results.length(); resultIndex++) {
            JSONObject recommendation = results.optJSONObject(resultIndex);
            JSONArray queries = (recommendation != null) ? recommendation.optJSONArray("querys") : null;
            for (int queryIndex = 0; queries != null && queryIndex < queries.length(); queryIndex++) {
                JSONObject query = queries.optJSONObject(queryIndex);
                JSONObject traceInfo = (query != null) ? query.optJSONObject("traceInfo") : null;
                JSONObject trackingFields = (traceInfo != null) ? traceInfo.optJSONObject("utLogMap") : null;
                String triggers = (trackingFields != null) ? trackingFields.optString("recall_trigger_list", "") : "";
                for (String productId : triggers.split(";")) {
                    addProductId(productIds, productId);
                }
                if (trackingFields != null) {
                    addProductId(productIds, trackingFields.optString("q2i_itemId", ""));
                    addProductId(productIds, trackingFields.optString("tailorQ2iItemId", ""));
                }
            }
        }
        return new ArrayList<>(productIds);
    }

    private static void addProductId(Set<String> productIds, String productId) {
        if (!productId.isEmpty()) {
            productIds.add(productId);
        }
    }

    static boolean eventAccepted(Object eventReply) {
        JSONObject reply = json(eventReply);
        return reply != null && reply.optBoolean("result");
    }

    static int joinedRounds(Object deliveryReply, String instanceId) {
        JSONObject reply = json(deliveryReply);
        JSONArray groups = (reply != null) ? reply.optJSONArray("result") : null;
        for (int group = 0; groups != null && group < groups.length(); group++) {
            JSONObject entry = groups.optJSONObject(group);
            JSONArray materials = (entry != null) ? entry.optJSONArray("materials") : null;
            for (int index = 0; materials != null && index < materials.length(); index++) {
                JSONObject material = materials.optJSONObject(index);
                if (material != null && instanceId.equals(material.optString("taskInstanceId"))) {
                    return material.optInt("timesJoined", -1);
                }
            }
        }
        return -1;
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
