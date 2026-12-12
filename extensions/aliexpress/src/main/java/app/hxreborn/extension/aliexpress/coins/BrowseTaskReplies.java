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

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.aliexpress.PatchSettings;

final class BrowseTaskReplies {

    private static final int UNKNOWN_TASK_TYPE = -1;

    private static final int UNREPORTED_JOINED_ROUNDS = -1;

    private static final int BROWSE_TASK_TYPE = 0;

    private static final int CHECK_IN_TASK_TYPE = 15;

    private static final int PRODUCT_CLICK_TASK_TYPE = 26;

    private static final int COMPLETED_STATUS = 2;

    private static final Set<String> TIMED_COMPONENTS = Set.of("app", "page");

    private static final String PRODUCT_CLICK_ROUTE = "/coin-index/adclick.html";

    private static final String PRODUCT_CLICK_COMPONENT_QUERY = "componentType=productClick";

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
        if (instanceId == null || material.optInt("timesLimit") <= material.optInt("timesJoined")) {
            return null;
        }
        int type = material.optInt("type", UNKNOWN_TASK_TYPE);
        if (type == CHECK_IN_TASK_TYPE) {
            return new BrowseTask(instanceId, material, false);
        }
        if (type == BROWSE_TASK_TYPE && TIMED_COMPONENTS.contains(behavior.optString("componentType"))
                && behavior.optInt("time") > 0) {
            return new BrowseTask(instanceId, material, true);
        }
        String url = behavior.optString("url");
        if (type != PRODUCT_CLICK_TASK_TYPE || !url.contains(PRODUCT_CLICK_ROUTE)
                || !url.contains(PRODUCT_CLICK_COMPONENT_QUERY)) {
            Log.i(PatchSettings.LOG_TAG, "Skipped coins task of type " + type + " ("
                    + behavior.optString("componentType", "no component") + ")");
            return null;
        }
        return ProductClickTask.fromMaterial(instanceId, material);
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

    static boolean taskCompleted(Object iconReply) {
        JSONObject reply = json(iconReply);
        JSONObject task = (reply != null) ? reply.optJSONObject("result") : null;
        return task != null && task.optInt("instanceStatus") == COMPLETED_STATUS;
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

    static List<String> feedProductIds(Object feedReply, String feedId) {
        JSONObject reply = json(feedReply);
        JSONObject values = (reply != null) ? reply.optJSONObject("resultValue") : null;
        JSONObject feed = (values != null) ? values.optJSONObject(feedId) : null;
        JSONArray pages = (feed != null) ? feed.optJSONArray("data") : null;
        Set<String> productIds = new LinkedHashSet<>();
        for (int pageIndex = 0; pages != null && pageIndex < pages.length(); pageIndex++) {
            JSONObject page = pages.optJSONObject(pageIndex);
            JSONObject content = (page != null) ? page.optJSONObject("data") : null;
            JSONArray items = (content != null) ? content.optJSONArray("itemList") : null;
            for (int itemIndex = 0; items != null && itemIndex < items.length(); itemIndex++) {
                JSONObject item = items.optJSONObject(itemIndex);
                long productId = (item != null) ? item.optLong("mainId") : 0;
                if (productId > 0) {
                    productIds.add(String.valueOf(productId));
                }
            }
        }
        return new ArrayList<>(productIds);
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
                    return material.optInt("timesJoined", UNREPORTED_JOINED_ROUNDS);
                }
            }
        }
        return UNREPORTED_JOINED_ROUNDS;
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
