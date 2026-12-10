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

import java.util.List;

import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class BrowseTaskRepliesTest {

    private static final String TIMED_BROWSE = "{\\\"componentType\\\":\\\"app\\\",\\\"time\\\":15}";

    private static final String PAGE_BROWSE = "{\\\"componentType\\\":\\\"page\\\",\\\"time\\\":1}";

    private static final String NO_BEHAVIOR = "{}";

    private static final String LINK = "{\\\"url\\\":\\\"https://example.invalid\\\"}";

    private static final String PRODUCT_CLICKS = "{\\\"url\\\":\\\"https://m.aliexpress.com/p/coin-index/"
            + "adclick.html?componentType=productClick&adpost=true\\\"}";

    private static String material(String instanceId, int type, String behavior, int joined, int limit, int status) {
        return "{\"taskInstanceId\":\"" + instanceId + "\",\"type\":" + type + ",\"behaviorConfig\":\"" + behavior
                + "\",\"timesJoined\":" + joined + ",\"timesLimit\":" + limit + ",\"instanceStatus\":" + status + "}";
    }

    private static String taskList(String... materials) {
        return "{\"result\":[{\"materials\":[" + String.join(",", materials) + "]}]}";
    }

    private static String opened(int status, int duration) {
        return "{\"result\":{\"asac\":\"ASAC\",\"duration\":" + duration + ",\"instanceStatus\":" + status
                + ",\"sceneId\":983,\"taskInstanceId\":101}}";
    }

    @Test
    public void openTimedBrowseTasksAreListedWithRemainingRuns() {
        List<BrowseTask> tasks = BrowseTaskReplies
            .openTasks(taskList(material("101", 0, TIMED_BROWSE, 2, 6, 0), material("102", 0, TIMED_BROWSE, 0, 1, 0)));

        Assert.assertEquals(2, tasks.size());
        Assert.assertEquals("101", tasks.get(0).instanceId);
        Assert.assertEquals(4, tasks.get(0).remaining);
        Assert.assertEquals(BrowseTask.class, tasks.get(0).getClass());
        Assert.assertEquals(1, tasks.get(1).remaining);
    }

    @Test
    public void pageBrowseTaskIsListedAsTimedBrowse() {
        List<BrowseTask> tasks = BrowseTaskReplies.openTasks(taskList(material("103", 0, PAGE_BROWSE, 0, 1, 0)));

        Assert.assertEquals(1, tasks.size());
        Assert.assertTrue(tasks.get(0).needsCountdown);
    }

    @Test
    public void checkInTaskIsListedWithoutCountdown() {
        List<BrowseTask> tasks = BrowseTaskReplies.openTasks(taskList(material("104", 15, NO_BEHAVIOR, 0, 1, 0),
                material("105", 15, NO_BEHAVIOR, 1, 1, 2)));

        Assert.assertEquals(1, tasks.size());
        Assert.assertEquals("104", tasks.get(0).instanceId);
        Assert.assertFalse(tasks.get(0).needsCountdown);
    }

    @Test
    public void taskProgressNamesTheTaskAndCountsRounds() {
        String titled = material("101", 0, TIMED_BROWSE, 1, 2, 0).replaceFirst("\\{",
                "{\"mainTitle\":\"Explore sponsored items\\\\n\",");
        List<BrowseTask> tasks = BrowseTaskReplies
            .openTasks(taskList(titled, material("102", 0, TIMED_BROWSE, 0, 1, 0)));

        Assert.assertEquals("Explore sponsored items 1/2", tasks.get(0).progressAfter(0));
        Assert.assertEquals("Explore sponsored items 2/2", tasks.get(0).progressAfter(1));
        Assert.assertEquals("Browse task 0/1", tasks.get(1).progressAfter(0));
    }

    private static String productMaterial(int type, String behavior, int progress) {
        return "{\"taskInstanceId\":\"401\",\"taskId\":\"1722001\",\"type\":" + type + ",\"behaviorConfig\":\""
                + behavior + "\",\"countThreshold\":3,\"currentProgress\":" + progress + ",\"interestNum\":5,"
                + "\"timesJoined\":1,\"timesLimit\":3,\"instanceStatus\":0}";
    }

    @Test
    public void partialProgressReducesOnlyTheFirstProductRound() {
        List<BrowseTask> tasks = BrowseTaskReplies.openTasks(taskList(productMaterial(26, PRODUCT_CLICKS, 1)));

        Assert.assertEquals(1, tasks.size());
        ProductClickTask product = (ProductClickTask) tasks.get(0);
        Assert.assertEquals("401", product.instanceId);
        Assert.assertEquals(2, product.remaining);
        Assert.assertEquals("1722001", product.taskId);
        Assert.assertEquals(2, product.clicksThroughRound(1));
        Assert.assertEquals(5, product.clicksThroughRound(2));
        Assert.assertEquals(5, product.coinsPerRound);
        Assert.assertEquals(2, product.expectedJoinedRounds(1));
        Assert.assertEquals(3, product.expectedJoinedRounds(2));
    }

    @Test
    public void productProgressIsClampedToTheRoundThreshold() {
        List<BrowseTask> tasks = BrowseTaskReplies
            .openTasks(taskList(productMaterial(26, PRODUCT_CLICKS, 4), productMaterial(26, PRODUCT_CLICKS, -1)));

        ProductClickTask aboveThreshold = (ProductClickTask) tasks.get(0);
        ProductClickTask belowZero = (ProductClickTask) tasks.get(1);
        Assert.assertEquals(0, aboveThreshold.clicksThroughRound(1));
        Assert.assertEquals(3, aboveThreshold.clicksThroughRound(2));
        Assert.assertEquals(3, belowZero.clicksThroughRound(1));
    }

    @Test
    public void tasksWithoutATimedBrowseAreSkipped() {
        List<BrowseTask> tasks = BrowseTaskReplies.openTasks(taskList(material("201", 26, LINK, 0, 2, 0),
                material("202", 0, LINK, 0, 1, 0), material("203", 30, LINK, 0, 1, 0)));

        Assert.assertTrue(tasks.isEmpty());
    }

    @Test
    public void productClickTasksRequireTheTypeRouteAndComponent() {
        Assert.assertTrue(
                BrowseTaskReplies
                    .openTasks(taskList(productMaterial(26, LINK, 0), productMaterial(25, PRODUCT_CLICKS, 0),
                            productMaterial(26, PRODUCT_CLICKS.replace("adclick.html", "other.html"), 0),
                            productMaterial(26, PRODUCT_CLICKS.replace("productClick", "other"), 0)))
                    .isEmpty());
    }

    @Test
    public void finishedTasksAreSkipped() {
        List<BrowseTask> tasks = BrowseTaskReplies
            .openTasks(taskList(material("301", 0, TIMED_BROWSE, 6, 6, 0), material("302", 0, TIMED_BROWSE, 3, 6, 2)));

        Assert.assertTrue(tasks.isEmpty());
    }

    @Test
    public void onlyAResultArrayIsATaskList() {
        Assert.assertNotNull(BrowseTaskReplies.openTasks(taskList()));
        Assert.assertNull(BrowseTaskReplies.openTasks("{\"result\":{}}"));
        Assert.assertNull(BrowseTaskReplies.openTasks("{\"errorCode\":\"E\"}"));
        Assert.assertNull(BrowseTaskReplies.openTasks("not json"));
        Assert.assertNull(BrowseTaskReplies.openTasks(null));
    }

    @Test
    public void openedTaskCarriesTheCountdown() {
        JSONObject task = BrowseTaskReplies.openedTask(opened(0, 15));

        Assert.assertNotNull(task);
        Assert.assertEquals(15, task.optInt("duration"));
        Assert.assertEquals("983", task.optString("sceneId"));
    }

    @Test
    public void openedTaskWithoutAsacIsStillOpened() {
        String reply = "{\"result\":{\"duration\":15,\"instanceStatus\":0,\"sceneId\":149,"
                + "\"taskInstanceId\":2226380295007}}";

        Assert.assertNotNull(BrowseTaskReplies.openedTask(reply));
    }

    @Test
    public void completedOrUntimedTaskIsNotOpened() {
        Assert.assertNull(BrowseTaskReplies.openedTask(opened(2, 15)));
        Assert.assertNull(BrowseTaskReplies.openedTask(opened(0, 0)));
        Assert.assertNull(BrowseTaskReplies.openedTask("{\"errorCode\":\"E\"}"));
    }

    @Test
    public void onlyACompletedStatusMeansTheTaskIsDone() {
        Assert.assertTrue(BrowseTaskReplies.taskCompleted(opened(2, 15)));
        Assert.assertFalse(BrowseTaskReplies.taskCompleted(opened(0, 0)));
        Assert.assertFalse(BrowseTaskReplies.taskCompleted("{\"errorCode\":\"E\"}"));
    }

    @Test
    public void completionCountsIssuedCoins() {
        String reply = "{\"result\":{\"completeSuccess\":true,\"interestIssueResultMap\":{"
                + "\"1\":{\"interestNum\":5,\"issueHandleResult\":true},"
                + "\"2\":{\"interestNum\":7,\"issueHandleResult\":false}},\"timesJoined\":1,\"timesLimit\":6}}";

        Assert.assertEquals(5, BrowseTaskReplies.collectedCoins(reply));
    }

    @Test
    public void rejectedCompletionIsAFailure() {
        String reply = "{\"errorCode\":\"TASK_DELIVERY_INSTANCE_ALREADY_COMPLETE\","
                + "\"result\":{\"errorCode\":\"TASK_DELIVERY_INSTANCE_ALREADY_COMPLETE\"}}";

        Assert.assertEquals(-1, BrowseTaskReplies.collectedCoins(reply));
        Assert.assertEquals(-1, BrowseTaskReplies.collectedCoins(null));
    }

    @Test
    public void feedProductIdsAreUniqueAndOrdered() {
        String reply = "{\"resultValue\":{\"101\":{\"data\":[{\"data\":{\"itemList\":["
                + "{\"mainId\":1005012654823492},{\"mainId\":1005007469119276},{\"mainId\":1005012654823492},"
                + "{\"title\":\"no id\"}]}}]}}}";

        Assert.assertEquals(java.util.Arrays.asList("1005012654823492", "1005007469119276"),
                BrowseTaskReplies.feedProductIds(reply, "101"));
    }

    @Test
    public void feedProductIdsComeOnlyFromTheRequestedFeed() {
        String reply = "{\"resultValue\":{\"202\":{\"data\":[{\"data\":{\"itemList\":["
                + "{\"mainId\":1005012654823492}]}}]}}}";

        Assert.assertTrue(BrowseTaskReplies.feedProductIds(reply, "101").isEmpty());
        Assert.assertTrue(BrowseTaskReplies.feedProductIds("not json", "101").isEmpty());
        Assert.assertTrue(BrowseTaskReplies.feedProductIds(null, "101").isEmpty());
    }

    @Test
    public void productEventMustBeAccepted() {
        Assert.assertTrue(BrowseTaskReplies.eventAccepted("{\"result\":true}"));
        Assert.assertFalse(BrowseTaskReplies.eventAccepted("{\"result\":false}"));
        Assert.assertFalse(BrowseTaskReplies.eventAccepted(null));
    }

    @Test
    public void joinedRoundsComeFromTheMatchingTaskInstance() {
        String first = material("501", 0, TIMED_BROWSE, 1, 2, 0);
        String second = material("502", 26, PRODUCT_CLICKS, 2, 2, 2);
        String reply = taskList(first, second);

        Assert.assertEquals(2, BrowseTaskReplies.joinedRounds(reply, "502"));
        Assert.assertEquals(-1, BrowseTaskReplies.joinedRounds(reply, "missing"));
        Assert.assertEquals(-1, BrowseTaskReplies.joinedRounds(null, "502"));
    }

}
