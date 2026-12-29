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
package app.hxreborn.extension.aliexpress.coins;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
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

    private static final String CHECKPOINT_SEPARATOR = " \u00B7 ";

    private static final String RUNNING_LABEL = "In progress";

    private static final String PAUSED_LABEL = "Paused";

    private static final String RESUMES_ON_RETURN = "resumes when you return";

    private static final String COUNTDOWN_INTERRUPTED = "Browse tasks interrupted during a countdown";

    private static final String TASK_LIST_API = "mtop.aliexpress.interactive.task.delivery.query";

    private static final String TASK_API = "mtop.aliexpress.social.interactive.taskplatform.icon.query";

    private static final String COMPLETE_API = "mtop.aliexpress.interactive.task.process.complete";

    private static final String PRODUCT_FEED_API = "mtop.aliexpress.fc.gateway.campaign.data";

    private static final String PRODUCT_EVENT_API = "mtop.aliexpress.social.interactive.event.submit";

    private static final String TASK_LIST_API_VERSION = "1.0";

    private static final String PRODUCT_API_VERSION = "1.0";

    private static final String COINS_PROJECT_KEY = "llcvfnh8tuknrw80cgstljy4h2y7i1rh";

    private static final String PRODUCT_FEED_ID = "101003160003";

    private static final String PRODUCT_FEED_GROUP = "campaign-data";

    private static final String PRODUCT_FEED_NAME = "index";

    private static final String PRODUCT_FEED_BUSINESS_CODE = "ug";

    private static final String COINS_PAGE_ID = "coin/index";

    private static final String DEFAULT_LOCALE = "en_US";

    private static final String ANDROID_CLIENT = "android";

    private static final String APP_PLATFORM = "app";

    private static final String NO_ASAC = "";

    private static final String PRODUCT_CLICK_EVENT_TYPE = "0";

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

    private RequestFailure stop;

    private String progress;

    private boolean foundOpenTasks;

    private TaskScene scene;

    private BrowseTasks(String ttid) {
        this.ttid = ttid;
    }

    static Result completeAll() {
        String ttid = ttid();
        if (ttid == null) {
            return new Result(null, false);
        }
        BrowseTasks tasks = new BrowseTasks(ttid);
        tasks.completeRounds();
        String summary = tasks.summary();
        Log.i(PatchSettings.LOG_TAG, summary);
        boolean pausedBeforeAnyTask = tasks.stop == RequestFailure.PAUSED && tasks.progress == null;
        if (!pausedBeforeAnyTask) {
            PatchSettings.saveLastResult(AppliedPatches.BROWSE_TASKS, summary, tasks.failure == null);
        }
        if (tasks.failure != null && tasks.stop == null) {
            RewardToast.showIfChanged(AppliedPatches.BROWSE_TASKS, tasks.failure);
        } else if (tasks.failure == null) {
            RewardToast.clear(AppliedPatches.BROWSE_TASKS);
        }
        return new Result(tasks.stop, tasks.failure == null && tasks.stop == null);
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
        this.foundOpenTasks |= !tasks.isEmpty();
        for (BrowseTask task : tasks) {
            if (!(task instanceof ProductClickTask)) {
                completeTimedRuns(task);
            }
        }
        for (BrowseTask task : tasks) {
            if (task instanceof ProductClickTask productTask && this.failure == null) {
                completeProductClicks(productTask);
            }
        }
    }

    private void completeTimedRuns(BrowseTask task) {
        reportProgress(task.progressAfter(0));
        int runs = Math.min(task.remaining, MAX_RUNS_PER_TASK);
        for (int run = 0; run < runs && this.failure == null; run++) {
            int collected = complete(task);
            if (collected < 0) {
                return;
            }
            this.coins += collected;
            showTaskToast(task, run + 1, collected);
            reportProgress(task.progressAfter(run + 1));
        }
    }

    private void completeProductClicks(ProductClickTask task) {
        reportProgress(task.progressAfter(0));
        int rounds = Math.min(task.remaining, MAX_RUNS_PER_TASK);
        int clicksRequired = task.clicksThroughRound(rounds);
        Object feed = RewardRequests.requestInFront(AppliedPatches.COLLECT_DAILY_COINS, PRODUCT_FEED_API,
                PRODUCT_API_VERSION,
                productFeedParameters(RewardRequests.languageAndCountry(), RewardRequests.currency()), NO_ASAC);
        if (feed instanceof RequestFailure requestFailure) {
            recordRequestFailure(requestFailure);
            return;
        }
        List<String> productIds = BrowseTaskReplies.feedProductIds(feed, PRODUCT_FEED_ID);
        if (productIds.size() < clicksRequired) {
            this.failure = "Browse tasks failed: expected " + clicksRequired + " products, got " + productIds.size();
            return;
        }
        int productIndex = 0;
        for (int round = 1; round <= rounds; round++) {
            int clicksThroughRound = task.clicksThroughRound(round);
            for (; productIndex < clicksThroughRound; productIndex++) {
                if (!submitProductClick(task, productIds.get(productIndex), productIndex)) {
                    return;
                }
            }
            int expected = task.expectedJoinedRounds(round);
            int observed;
            try {
                observed = awaitJoinedRounds(task.instanceId, expected);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                this.failure = "Browse tasks interrupted while confirming product rounds";
                Log.w(PatchSettings.LOG_TAG, this.failure, ex);
                return;
            }
            if (this.failure != null) {
                return;
            }
            if (observed < expected) {
                this.failure = "Browse tasks failed: expected product round " + expected + ", got " + observed;
                return;
            }
            this.coins += task.coinsPerRound;
            showTaskToast(task, round, task.coinsPerRound);
            reportProgress(task.progressAfter(round));
        }
    }

    private int awaitJoinedRounds(String instanceId, int expectedJoinedRounds) throws InterruptedException {
        int joinedRounds = -1;
        for (int attempt = 0; attempt < PRODUCT_CONFIRMATION_ATTEMPTS && joinedRounds < expectedJoinedRounds;
                attempt++) {
            if (attempt > 0) {
                Thread.sleep(PRODUCT_CONFIRMATION_DELAY_MS);
            }
            Object taskList = RewardRequests.requestOnceInFront(AppliedPatches.COLLECT_DAILY_COINS, TASK_LIST_API,
                    TASK_LIST_API_VERSION, taskListParameters(this.scene, this.ttid), this.scene.asac);
            if (taskList instanceof RequestFailure requestFailure) {
                recordRequestFailure(requestFailure);
                return -1;
            }
            joinedRounds = BrowseTaskReplies.joinedRounds(taskList, instanceId);
        }
        return joinedRounds;
    }

    private boolean submitProductClick(ProductClickTask task, String productId, int placeIndex) {
        Object response = RewardRequests.requestOnceInFront(AppliedPatches.COLLECT_DAILY_COINS, PRODUCT_EVENT_API,
                PRODUCT_API_VERSION, productEventParameters(task, productId, placeIndex), NO_ASAC);
        if (response instanceof RequestFailure requestFailure) {
            recordRequestFailure(requestFailure);
            return false;
        }
        if (!BrowseTaskReplies.eventAccepted(response)) {
            this.failure = TASK_REJECTED;
            return false;
        }
        return true;
    }

    private List<BrowseTask> requestOpenTasks() {
        for (TaskScene candidate : TaskScene.values()) {
            if (this.scene != null && this.scene != candidate) {
                continue;
            }
            Object taskList = RewardRequests.requestInFront(AppliedPatches.COLLECT_DAILY_COINS, TASK_LIST_API,
                    TASK_LIST_API_VERSION, taskListParameters(candidate, this.ttid), candidate.asac);
            if (taskList == RequestFailure.SCENE_NOT_FOUND) {
                continue;
            }
            if (taskList instanceof RequestFailure requestFailure) {
                recordRequestFailure(requestFailure);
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

    private int complete(BrowseTask task) {
        String idemId = String.valueOf(System.currentTimeMillis());
        String sceneId = this.scene.id;
        String asac = this.scene.asac;
        if (task.needsCountdown) {
            JSONObject opened = openTaskAndAwaitCountdown(task.instanceId, idemId);
            if (opened == null) {
                return -1;
            }
            sceneId = opened.optString("sceneId");
            asac = opened.optString("asac", "");
            if (asac.isEmpty()) {
                asac = this.scene.asac;
            }
        }
        HashMap<String, String> parameters = taskParameters(task.instanceId, idemId);
        parameters.put("sceneId", sceneId);
        parameters.put("asac", asac);
        Object completion = RewardRequests.requestInFront(AppliedPatches.COLLECT_DAILY_COINS, COMPLETE_API,
                completeApiVersion(), parameters, asac);
        if (completion instanceof RequestFailure requestFailure) {
            recordRequestFailure(requestFailure);
            return -1;
        }
        int collected = BrowseTaskReplies.collectedCoins(completion);
        if (collected < 0) {
            this.failure = TASK_REJECTED;
        }
        return collected;
    }

    private JSONObject openTaskAndAwaitCountdown(String instanceId, String idemId) {
        Object opened = RewardRequests.requestInFront(AppliedPatches.COLLECT_DAILY_COINS, TASK_API, taskApiVersion(),
                taskParameters(instanceId, idemId), this.scene.asac);
        if (opened instanceof RequestFailure requestFailure) {
            recordRequestFailure(requestFailure);
            return null;
        }
        JSONObject task = BrowseTaskReplies.openedTask(opened);
        if (task == null) {
            if (!BrowseTaskReplies.taskCompleted(opened)) {
                this.failure = TASK_REJECTED;
            }
            return null;
        }
        try {
            Thread.sleep(task.optInt("duration") * MS_PER_SECOND + COUNTDOWN_MARGIN_MS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            this.failure = COUNTDOWN_INTERRUPTED;
            Log.w(PatchSettings.LOG_TAG, this.failure, ex);
            return null;
        }
        return task;
    }

    private void recordRequestFailure(RequestFailure failure) {
        this.failure = "Browse tasks " + failure.summary.toLowerCase(Locale.ROOT);
        this.stop = failure.stopped ? failure : null;
    }

    private void showTaskToast(BrowseTask task, int round, int collected) {
        String summary = "Browse tasks: " + task.progressAfter(round);
        if (collected > 0) {
            summary += ", collected " + collected + " " + DailyCoins.COINS_EMOJI;
        }
        RewardToast.show(summary);
    }

    private void reportProgress(String progress) {
        this.progress = progress;
        PatchSettings.saveLastResult(AppliedPatches.BROWSE_TASKS, runningCheckpoint(progress), false);
    }

    static String runningCheckpoint(String progress) {
        return RUNNING_LABEL + CHECKPOINT_SEPARATOR + progress;
    }

    static String pausedCheckpoint(String progress) {
        return PAUSED_LABEL + CHECKPOINT_SEPARATOR + progress + CHECKPOINT_SEPARATOR + RESUMES_ON_RETURN;
    }

    private String summary() {
        if (this.stop == RequestFailure.PAUSED) {
            return pausedCheckpoint(this.progress);
        }
        if (this.failure != null) {
            return (this.coins > 0) ? this.failure + " after " + this.coins + " coins" : this.failure;
        }
        if (!this.foundOpenTasks) {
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
        parameters.put("platform", ANDROID_CLIENT);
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

    static HashMap<String, String> productFeedParameters(String languageAndCountry, String currency) {
        String locale = (languageAndCountry != null) ? languageAndCountry : DEFAULT_LOCALE;
        String[] parts = locale.split("_");
        if (parts.length != 2) {
            locale = DEFAULT_LOCALE;
            parts = locale.split("_");
        }
        String country = parts[1];
        JSONObject parameters = new JSONObject();
        try {
            JSONObject feedSettings = new JSONObject();
            feedSettings.put("currency", currency);
            feedSettings.put("aeCurrency", currency);
            feedSettings.put("aeRegion", country);
            feedSettings.put("aeLocale", locale);
            feedSettings.put("clientType", ANDROID_CLIENT);
            feedSettings.put("pageId", COINS_PAGE_ID);
            feedSettings.put("platform", APP_PLATFORM);
            JSONObject resource = new JSONObject();
            resource.put("id", PRODUCT_FEED_ID);
            resource.put("resourceExpandInfo", feedSettings);
            parameters.put("shipToCountry", country);
            parameters.put("aeDevice", APP_PLATFORM);
            parameters.put("osType", ANDROID_CLIENT);
            parameters.put("platform", APP_PLATFORM);
            parameters.put("aeLocale", locale);
            parameters.put("aeRegion", country);
            parameters.put("aeCurrency", currency);
            parameters.put("businessCode", PRODUCT_FEED_BUSINESS_CODE);
            parameters.put("pageId", COINS_PAGE_ID);
            parameters.put("resources", new JSONArray().put(resource).toString());
        } catch (JSONException ex) {
            throw new IllegalStateException(ex);
        }
        HashMap<String, String> request = new HashMap<>();
        request.put("fcGroup", PRODUCT_FEED_GROUP);
        request.put("fcName", PRODUCT_FEED_NAME);
        request.put("params", parameters.toString());
        return request;
    }

    static HashMap<String, String> productEventParameters(ProductClickTask task, String productId, int placeIndex) {
        JSONObject taskInfo = new JSONObject();
        try {
            taskInfo.put("taskId", task.taskId);
            taskInfo.put("taskInstanceId", task.instanceId);
        } catch (JSONException ex) {
            throw new IllegalStateException(ex);
        }
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("platform", APP_PLATFORM);
        parameters.put("p1", PRODUCT_EVENT_SOURCE);
        parameters.put("eventType", PRODUCT_CLICK_EVENT_TYPE);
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

    static final class Result {

        final RequestFailure stop;

        final boolean successful;

        Result(RequestFailure stop, boolean successful) {
            this.stop = stop;
            this.successful = successful;
        }

    }

}
