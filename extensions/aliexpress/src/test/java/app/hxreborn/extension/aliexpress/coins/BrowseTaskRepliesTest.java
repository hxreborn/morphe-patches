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
        Assert.assertEquals(BrowseTask.Kind.TIMED, tasks.get(0).kind);
        Assert.assertEquals(1, tasks.get(1).remaining);
    }

    @Test
    public void productClickTasksAreListedWithTheirThreshold() {
        String productTask = "{\"taskInstanceId\":\"401\",\"taskId\":\"1722001\",\"type\":26," + "\"behaviorConfig\":\""
                + PRODUCT_CLICKS + "\",\"countThreshold\":3,\"currentProgress\":1,\"interestNum\":5,"
                + "\"timesJoined\":1,\"timesLimit\":2,\"instanceStatus\":0}";

        List<BrowseTask> tasks = BrowseTaskReplies.openTasks(taskList(productTask));

        Assert.assertEquals(1, tasks.size());
        Assert.assertEquals(BrowseTask.Kind.PRODUCT_CLICKS, tasks.get(0).kind);
        Assert.assertEquals("1722001", tasks.get(0).taskId);
        Assert.assertEquals("401", tasks.get(0).instanceId);
        Assert.assertEquals(1, tasks.get(0).remaining);
        Assert.assertEquals(3, tasks.get(0).clicksPerRound);
        Assert.assertEquals(1, tasks.get(0).currentProgress);
        Assert.assertEquals(5, tasks.get(0).coinsPerRound);
        Assert.assertEquals(1, tasks.get(0).joinedRounds);
    }

    @Test
    public void tasksWithoutATimedBrowseAreSkipped() {
        List<BrowseTask> tasks = BrowseTaskReplies.openTasks(taskList(material("201", 26, LINK, 0, 2, 0),
                material("202", 0, LINK, 0, 1, 0), material("203", 15, "{}", 0, 1, 0)));

        Assert.assertTrue(tasks.isEmpty());
    }

    @Test
    public void unrelatedLinkTasksAreSkipped() {
        String productTask = "{\"taskInstanceId\":\"402\",\"taskId\":\"1722001\",\"type\":26," + "\"behaviorConfig\":\""
                + LINK + "\",\"countThreshold\":3," + "\"timesJoined\":0,\"timesLimit\":2,\"instanceStatus\":0}";

        Assert.assertTrue(BrowseTaskReplies.openTasks(taskList(productTask)).isEmpty());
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
    public void recommendationProductIdsAreUniqueAndOrdered() {
        String reply = "{\"result\":[{\"querys\":[{\"traceInfo\":{\"utLogMap\":{"
                + "\"recall_trigger_list\":\"100;200;100\",\"q2i_itemId\":\"250\","
                + "\"tailorQ2iItemId\":\"200\"}}},{\"traceInfo\":{\"utLogMap\":{"
                + "\"recall_trigger_list\":\"300\"}}}]}]}";

        Assert.assertEquals(java.util.Arrays.asList("100", "200", "250", "300"),
                BrowseTaskReplies.recommendationProductIds(reply));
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
        String second = material("502", 0, TIMED_BROWSE, 2, 3, 0);
        String reply = taskList(first, second);

        Assert.assertEquals(2, BrowseTaskReplies.joinedRounds(reply, "502"));
        Assert.assertEquals(-1, BrowseTaskReplies.joinedRounds(reply, "missing"));
        Assert.assertEquals(-1, BrowseTaskReplies.joinedRounds(null, "502"));
    }

}
