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

import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;
import org.json.JSONObject;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.rewards.RequestFailure;
import app.hxreborn.extension.aliexpress.rewards.RewardRequests;
import app.hxreborn.extension.aliexpress.rewards.RewardToast;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;

final class BrowseTasks {

    private static final String TASK_LIST_REJECTED = "Browse tasks failed: task list not recognised";

    private static final String TASK_REJECTED = "Browse tasks failed: a task was rejected";

    private static final String NO_TASKS_OPEN = "No browse tasks open";

    private static final String TASK_LIST_API = "mtop.aliexpress.interactive.task.delivery.query";

    private static final String TASK_API = "mtop.aliexpress.social.interactive.taskplatform.icon.query";

    private static final String COMPLETE_API = "mtop.aliexpress.interactive.task.process.complete";

    private static final String RECOMMENDATIONS_API = "mtop.relationrecommend.AliexpressRecommend.recommend";

    private static final String PRODUCT_EVENT_API = "mtop.aliexpress.social.interactive.event.submit";

    private static final String TASK_LIST_API_VERSION = "1.0";

    private static final String PRODUCT_API_VERSION = "1.0";

    private static final String COINS_PROJECT_KEY = "llcvfnh8tuknrw80cgstljy4h2y7i1rh";

    private static final String RECOMMENDATIONS_APP_ID = "31908";

    private static final String RECOMMENDATIONS_SOURCE = "golden_channel";

    private static final String PRODUCT_EVENT_SOURCE = "a1z65";

    private static final String TTID_PREFIX = "@ae_android_";

    private static final int MAX_ROUNDS = 3;

    private static final int MAX_RUNS_PER_TASK = 10;

    private static final int PRODUCT_CONFIRMATION_ATTEMPTS = 3;

    private static final long PRODUCT_CONFIRMATION_DELAY_MS = 1000;

    private static final long COUNTDOWN_MARGIN_MS = 1000;

    private static final long MS_PER_SECOND = 1000;

    private final String ttid;

    private int coins;

    private String failure;

    private TaskScene scene;

    private BrowseTasks(String ttid) {
        this.ttid = ttid;
    }

    static void completeAll() {
        String ttid = ttid();
        if (ttid == null) {
            return;
        }
        BrowseTasks tasks = new BrowseTasks(ttid);
        tasks.completeRounds();
        String summary = tasks.summary();
        Log.i(PatchSettings.LOG_TAG, summary);
        PatchSettings.saveLastResult(AppliedPatches.BROWSE_TASKS, summary, tasks.failure == null);
        if (tasks.coins > 0) {
            RewardToast.show("Browse tasks, collected " + tasks.coins + " " + DailyCoins.COINS_EMOJI);
        } else if (tasks.failure != null) {
            RewardToast.show(tasks.failure);
        }
    }

    private void completeRounds() {
        for (int round = 0; round < MAX_ROUNDS && this.failure == null; round++) {
            int before = this.coins;
            completeOpenTasks();
            if (this.coins == before) {
                return;
            }
        }
    }

    private void completeOpenTasks() {
        List<BrowseTask> tasks = requestOpenTasks();
        if (tasks == null) {
            return;
        }
        for (BrowseTask task : tasks) {
            if (task.kind == BrowseTask.Kind.PRODUCT_CLICKS) {
                completeProductClicks(task);
                continue;
            }
            int runs = Math.min(task.remaining, MAX_RUNS_PER_TASK);
            for (int run = 0; run < runs && this.failure == null; run++) {
                int collected = complete(task.instanceId);
                if (collected < 0) {
                    break;
                }
                this.coins += collected;
            }
        }
    }

    private void completeProductClicks(BrowseTask task) {
        int rounds = Math.min(task.remaining, MAX_RUNS_PER_TASK);
        int clicksRequired = rounds * task.clicksPerRound - task.currentProgress;
        List<String> productIds = recommendationProductIds();
        if (productIds.size() < clicksRequired) {
            this.failure = "Browse tasks failed: expected " + clicksRequired + " recommended items, got "
                    + productIds.size();
            return;
        }
        int productIndex = 0;
        for (int round = 0; round < rounds; round++) {
            int firstClick = (round == 0) ? task.currentProgress : 0;
            for (int click = firstClick; click < task.clicksPerRound; click++) {
                String productId = productIds.get(productIndex);
                if (!submitProductClick(task, productId, productIndex)) {
                    this.failure = TASK_REJECTED;
                    return;
                }
                productIndex++;
            }
            if (!confirmJoinedRounds(task, task.joinedRounds + round + 1)) {
                return;
            }
            this.coins += task.coinsPerRound;
        }
    }

    private boolean confirmJoinedRounds(BrowseTask task, int expectedJoinedRounds) {
        int observedJoinedRounds = -1;
        for (int attempt = 0; attempt < PRODUCT_CONFIRMATION_ATTEMPTS; attempt++) {
            Object taskList = RewardRequests.requestOnce(TASK_LIST_API, TASK_LIST_API_VERSION,
                    taskListParameters(this.scene, this.ttid), this.scene.asac);
            observedJoinedRounds = BrowseTaskReplies.joinedRounds(taskList, task.instanceId);
            if (observedJoinedRounds >= expectedJoinedRounds) {
                return true;
            }
            if (attempt + 1 < PRODUCT_CONFIRMATION_ATTEMPTS) {
                try {
                    Thread.sleep(PRODUCT_CONFIRMATION_DELAY_MS);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        this.failure = "Browse tasks failed: expected product round " + expectedJoinedRounds + ", got "
                + observedJoinedRounds;
        return false;
    }

    private List<String> recommendationProductIds() {
        Object response = RewardRequests.request(RECOMMENDATIONS_API, PRODUCT_API_VERSION,
                recommendationParameters(RewardRequests.languageAndCountry()), "");
        return BrowseTaskReplies.recommendationProductIds(response);
    }

    private boolean submitProductClick(BrowseTask task, String productId, int placeIndex) {
        Object response = RewardRequests.requestOnce(PRODUCT_EVENT_API, PRODUCT_API_VERSION,
                productEventParameters(task, productId, placeIndex), "");
        return BrowseTaskReplies.eventAccepted(response);
    }

    private List<BrowseTask> requestOpenTasks() {
        for (TaskScene candidate : TaskScene.values()) {
            if (this.scene != null && this.scene != candidate) {
                continue;
            }
            Object taskList = RewardRequests.request(TASK_LIST_API, TASK_LIST_API_VERSION,
                    taskListParameters(candidate, this.ttid), candidate.asac);
            if (taskList == RequestFailure.SCENE_NOT_FOUND) {
                continue;
            }
            if (taskList instanceof RequestFailure) {
                this.failure = "Browse tasks " + ((RequestFailure) taskList).summary.toLowerCase(Locale.ROOT);
                return null;
            }
            List<BrowseTask> tasks = BrowseTaskReplies.openTasks(taskList);
            if (tasks == null) {
                this.failure = TASK_LIST_REJECTED;
                return null;
            }
            this.scene = candidate;
            return tasks;
        }
        return null;
    }

    private int complete(String instanceId) {
        String idemId = String.valueOf(System.currentTimeMillis());
        JSONObject task = BrowseTaskReplies.openedTask(RewardRequests.requestOnce(TASK_API, taskApiVersion(),
                taskParameters(instanceId, idemId), this.scene.asac));
        if (task == null) {
            return -1;
        }
        try {
            Thread.sleep(task.optInt("duration") * MS_PER_SECOND + COUNTDOWN_MARGIN_MS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return -1;
        }
        String asac = task.optString("asac", "");
        if (asac.isEmpty()) {
            asac = this.scene.asac;
        }
        HashMap<String, String> parameters = taskParameters(instanceId, idemId);
        parameters.put("sceneId", task.optString("sceneId"));
        parameters.put("asac", asac);
        int collected = BrowseTaskReplies
            .collectedCoins(RewardRequests.requestOnce(COMPLETE_API, completeApiVersion(), parameters, asac));
        if (collected < 0) {
            this.failure = TASK_REJECTED;
        }
        return collected;
    }

    private String summary() {
        if (this.failure != null) {
            return (this.coins > 0) ? this.failure + " after " + this.coins + " coins" : this.failure;
        }
        if (this.scene == null) {
            return NO_TASKS_OPEN;
        }
        return "Browse tasks collected " + this.coins + ((this.coins == 1) ? " coin" : " coins");
    }

    private static String taskApiVersion() {
        return "1.1";
    }

    private static String completeApiVersion() {
        return "1.0";
    }

    private static HashMap<String, String> taskListParameters(TaskScene scene, String ttid) {
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("sceneId", scene.id);
        parameters.put("projectAppKey", COINS_PROJECT_KEY);
        parameters.put("fromNew", "true");
        parameters.put("platform", "android");
        parameters.put("ttid", ttid);
        parameters.put("asac", scene.asac);
        return parameters;
    }

    private static HashMap<String, String> taskParameters(String instanceId, String idemId) {
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("taskInstanceId", instanceId);
        parameters.put("idemId", idemId);
        return parameters;
    }

    static HashMap<String, String> recommendationParameters(String languageAndCountry) {
        String language = "en";
        String locale = "en_US";
        String country = "US";
        if (languageAndCountry != null) {
            String[] parts = languageAndCountry.split("_");
            if (parts.length == 2) {
                language = parts[0];
                country = parts[1];
                locale = languageAndCountry;
            }
        }
        JSONObject parameters = new JSONObject();
        try {
            parameters.put("clientType", "android");
            parameters.put("language", language);
            parameters.put("locale", locale);
            parameters.put("shading_query", "");
            parameters.put("osf", RECOMMENDATIONS_SOURCE);
            parameters.put("shipToCountry", country);
        } catch (org.json.JSONException ex) {
            throw new IllegalStateException(ex);
        }
        HashMap<String, String> request = new HashMap<>();
        request.put("appId", RECOMMENDATIONS_APP_ID);
        request.put("params", parameters.toString());
        return request;
    }

    static HashMap<String, String> productEventParameters(BrowseTask task, String productId, int placeIndex) {
        JSONObject taskInfo = new JSONObject();
        try {
            taskInfo.put("taskId", task.taskId);
            taskInfo.put("taskInstanceId", task.instanceId);
        } catch (org.json.JSONException ex) {
            throw new IllegalStateException(ex);
        }
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("platform", "app");
        parameters.put("p1", PRODUCT_EVENT_SOURCE);
        parameters.put("eventType", "0");
        parameters.put("itemId", productId);
        parameters.put("placeIndex", String.valueOf(placeIndex));
        parameters.put("extendInfo", taskInfo.toString());
        return parameters;
    }

    private static String ttid() {
        Context context = PatchSettings.applicationContext();
        if (context == null) {
            return null;
        }
        try {
            String version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            return (version != null) ? TTID_PREFIX + version : null;
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "Package info lookup failed for the browse task list", ex);
            return null;
        }
    }

}
