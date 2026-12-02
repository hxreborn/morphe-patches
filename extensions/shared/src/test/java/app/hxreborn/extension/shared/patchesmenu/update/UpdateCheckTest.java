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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.Executor;

import android.app.Application;
import android.content.Context;
import android.os.Looper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public class UpdateCheckTest {

    private static final String INTERNET = "android.permission.INTERNET";

    private static final String LOG_TAG = SettingsRows.LOG_TAG;

    private static final String DEV_INSTALLED = "1.95.0-dev.10";

    private static final String LIVE = "1.95.0-dev.18";

    private static final String ETAG = "\"etag-1\"";

    private static final String CHANGELOG = "## [1.95.0-dev.18](x) (d)\n\n### Bug Fixes\n\n"
            + "* **Proton Mail - Floating navigation bar:** keep labels ([abc1234](https://github.com/hxreborn/"
            + "morphe-patches/commit/abc1234000000000000000000000000000000000))\n\n"
            + "## [1.95.0-dev.9](x) (d)\n\n### Bug Fixes\n\n"
            + "* **Proton Mail - Old:** older ([abc1235](https://github.com/hxreborn/morphe-patches/commit/"
            + "abc1235000000000000000000000000000000000))\n";

    private static final String CHANGELOG_WITHOUT_MATCH = "## [1.95.0-dev.18](x) (d)\n\n### Bug Fixes\n\n"
            + "* **Pepper - Menu:** other app ([abc1236](https://github.com/hxreborn/morphe-patches/commit/"
            + "abc1236000000000000000000000000000000000))\n\n## [1.95.0-dev.9](x) (d)\n";

    private static final long DRIP_INTERVAL_MS = 9_000L;

    private static final String CHANGELOG_WITHOUT_NEW_LINES = "## [1.95.0-dev.18](x) (d)\n\n"
            + "## [1.95.0-dev.9](x) (d)\n";

    private final RunningRequest<ListenerSlot<CheckResult>> sharedFlight = new RunningRequest<>();

    private final FakeTransport transport = new FakeTransport();

    private final FakeClock clock = new FakeClock();

    private final List<CheckResult> results = new ArrayList<>();

    private final Deque<Runnable> queued = new ArrayDeque<>();

    private Application application;

    private RepositoryCache cache;

    @Before
    public void setUp() {
        this.application = RuntimeEnvironment.getApplication();
        Shadows.shadowOf(this.application).grantPermissions(INTERNET);
        this.cache = RepositoryCache.of(this.application);
        ShadowLog.clear();
    }

    @Test
    public void cachedStateIsNoneBeforeAnyCheck() {
        Assert.assertEquals(UpdateStatus.NONE, immediateCheck(DEV_INSTALLED).cached().status);
    }

    @Test
    public void newerLiveVersionWithMatchingLinesIsAvailable() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        CheckResult result = lastResult();
        Assert.assertEquals(UpdateStatus.AVAILABLE, result.status);
        Assert.assertEquals(LIVE, result.liveVersion);
        Assert.assertTrue(result.checkedNow);
        Assert.assertEquals(1, result.changes.size());
        Assert.assertEquals(ChangeType.FIX, result.changes.get(0).type);
        Assert.assertEquals("Floating navigation bar", result.changes.get(0).scope);
        Assert.assertEquals("Keep labels", result.changes.get(0).text);
        Assert.assertEquals(Arrays.asList(UpdateStatus.CHECKING, UpdateStatus.AVAILABLE), statuses());
        assertLogged(
                "Update check finished: status AVAILABLE, channel dev, installed 1.95.0-dev.10, live 1.95.0-dev.18, changes 1, not modified false");
        Assert.assertEquals(1, logged("Update check finished"));
    }

    @Test
    public void newerLiveVersionWithoutMatchingLinesIsNothingNew() {
        scriptLive(LIVE, CHANGELOG_WITHOUT_MATCH);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.NOTHING_NEW, lastResult().status);
        Assert.assertEquals(LIVE, lastResult().liveVersion);
    }

    @Test
    public void newerLiveVersionWithoutAnyNewLineHasNoNewChanges() {
        scriptLive(LIVE, CHANGELOG_WITHOUT_NEW_LINES);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.NO_NEW_CHANGES, lastResult().status);
        Assert.assertEquals(LIVE, lastResult().liveVersion);
    }

    @Test
    public void liveVersionNotNewerIsUpToDateWithoutAChangelogRequest() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.UP_TO_DATE, lastResult().status);
        Assert.assertTrue(lastResult().checkedNow);
        Assert.assertEquals(1, this.transport.requests.size());
    }

    @Test
    public void installedVersionNewerThanLiveReadsUpToDate() {
        this.transport.enqueue(FakeTransport.MAIN_BUNDLE, FakeTransport.bundle(LIVE, ETAG));
        UpdateCheck check = immediateCheck("1.95.0");

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.UP_TO_DATE, lastResult().status);
        Assert.assertEquals(1, this.transport.requests.size());
    }

    @Test
    public void cachedReadAfterACheckIsNotMarkedAsChecked() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);

        CheckResult cached = immediateCheck(DEV_INSTALLED).cached();

        Assert.assertEquals(UpdateStatus.AVAILABLE, cached.status);
        Assert.assertEquals(1, cached.changes.size());
        Assert.assertFalse(cached.checkedNow);
    }

    @Test
    public void offlineGivesFailedStateAndKeepsTheCachedResult() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.AUTOMATIC_INTERVAL_MS);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, new IOException("offline"));

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        Assert.assertFalse(lastResult().checkedNow);
        Assert.assertEquals(UpdateStatus.AVAILABLE, check.cached().status);
        assertLogged("Bundle failure stored: failures 1, blocked for 15 minutes");
        assertLogged(
                "Update check finished: status FAILED, channel dev, installed 1.95.0-dev.10, live none, changes 0, not modified false");
    }

    @Test
    public void refusalIsLoggedOncePerReason() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(500));
        check.request(CheckTrigger.AUTOMATIC);

        check.request(CheckTrigger.AUTOMATIC);
        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(1, logged("Bundle request refused: BACKED_OFF"));
    }

    @Test
    public void slowBodyFailsAtTheRequestDeadline() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(LIVE, ETAG));
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG,
                FakeTransport.withBody(200, FakeTransport.PLAIN, new DrippingStream(this.clock, DRIP_INTERVAL_MS)));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        assertLogged("Changelog read failed");
    }

    @Test
    public void crashedCheckStillReleasesTheRunningCheck() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        try {
            check.request(CheckTrigger.AUTOMATIC);
            Assert.fail("expected the unscripted request to throw");
        } catch (AssertionError ex) {
            Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        }

        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));
        check.request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(UpdateStatus.UP_TO_DATE, lastResult().status);
    }

    @Test
    public void serverErrorFailsOnceWithoutRetryInsideTheCheck() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(503));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        Assert.assertEquals(1, this.transport.requests.size());
    }

    @Test
    public void backoffStartsAtFifteenMinutesAndDoublesAfterEachFailure() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(500));
        check.request(CheckTrigger.AUTOMATIC);

        this.clock.advance(CheckPolicy.BASE_BACKOFF_MS - 1);
        check.request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        assertLogged("Bundle request refused: BACKED_OFF, trigger AUTOMATIC, 1 minutes left");

        this.clock.advance(1);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(500));
        check.request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(2, this.transport.requests.size());
        assertLogged("Bundle failure stored: failures 2, blocked for 30 minutes");

        this.clock.advance(2 * CheckPolicy.BASE_BACKOFF_MS - 1);
        check.request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(2, this.transport.requests.size());

        this.clock.advance(1);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));
        check.request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(3, this.transport.requests.size());
        Assert.assertEquals(UpdateStatus.UP_TO_DATE, lastResult().status);
    }

    @Test
    public void manualTapAfterAFailureChecksAgainOnceTheFloorPassed() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(500));
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.MANUAL_INTERVAL_MS + 1_000L);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));

        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(2, this.transport.requests.size());
        Assert.assertEquals(UpdateStatus.UP_TO_DATE, lastResult().status);
    }

    @Test
    public void manualTapInsideTheFloorAfterAFailureShowsTheFailure() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(500));
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.MANUAL_INTERVAL_MS - 1);

        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        assertLogged("Bundle request refused: THROTTLED, trigger MANUAL, 1 minutes left");
    }

    @Test
    public void manualTapDuringARetryAfterBlockIsRefused() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(429, 2 * 60 * 60));
        check.request(CheckTrigger.MANUAL);
        this.clock.advance(CheckPolicy.HOUR_MS);

        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        assertLogged("Bundle request refused: BACKED_OFF, trigger MANUAL, 60 minutes left");
    }

    @Test
    public void automaticCheckAfterAFailureIsBackedOff() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(500));
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.MANUAL_INTERVAL_MS + 1_000L);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
    }

    @Test
    public void storedValueOfTheWrongTypeStillLetsEveryRequestFinish() {
        this.application.getSharedPreferences("hx_patches_about", Context.MODE_PRIVATE)
            .edit()
            .putString("bundle.key", "dev|" + DEV_INSTALLED)
            .putString("bundle.failures", "corrupt")
            .commit();
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(Arrays.asList(UpdateStatus.CHECKING, UpdateStatus.UP_TO_DATE), statuses());
        assertLogged("Bundle cache holds a value of the wrong type");
        this.clock.advance(CheckPolicy.MANUAL_INTERVAL_MS);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(304));
        check.request(CheckTrigger.MANUAL);
        Assert.assertEquals(UpdateStatus.UP_TO_DATE, lastResult().status);
        Assert.assertEquals(2, this.transport.requests.size());
    }

    @Test
    public void notModifiedReusesTheCachedResultAndSendsTheStoredEtag() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.AUTOMATIC_INTERVAL_MS);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(304));

        check.request(CheckTrigger.AUTOMATIC);

        CheckResult result = lastResult();
        Assert.assertEquals(UpdateStatus.AVAILABLE, result.status);
        Assert.assertEquals(1, result.changes.size());
        Assert.assertTrue(result.checkedNow);
        Assert.assertEquals(3, this.transport.requests.size());
        Assert.assertEquals(FakeTransport.DEV_BUNDLE + " " + ETAG, this.transport.requests.get(2));
        Assert.assertEquals(FakeTransport.DEV_BUNDLE + " null", this.transport.requests.get(0));
        assertLogged(
                "Update check finished: status AVAILABLE, channel dev, installed 1.95.0-dev.10, live 1.95.0-dev.18, changes 1, not modified true");
    }

    @Test
    public void notModifiedRestartsTheThrottleWindow() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.AUTOMATIC_INTERVAL_MS);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(304));
        check.request(CheckTrigger.AUTOMATIC);
        int before = this.transport.requests.size();

        this.clock.advance(CheckPolicy.MANUAL_INTERVAL_MS - 1);
        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(before, this.transport.requests.size());
    }

    @Test
    public void tooManyRequestsHonoursRetryAfterForManualTapsToo() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(429, 2 * 60 * 60));
        check.request(CheckTrigger.MANUAL);
        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        assertLogged("Bundle request answered with status 429");
        assertLogged("Bundle failure stored: failures 1, blocked for 120 minutes");

        this.clock.advance(2 * CheckPolicy.HOUR_MS - 1);
        check.request(CheckTrigger.MANUAL);
        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);

        this.clock.advance(1);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));
        check.request(CheckTrigger.MANUAL);
        Assert.assertEquals(2, this.transport.requests.size());
    }

    @Test
    public void forbiddenAlsoHonoursRetryAfter() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(403, 3 * 60 * 60));
        check.request(CheckTrigger.AUTOMATIC);

        this.clock.advance(3 * CheckPolicy.HOUR_MS - 1);
        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(1, this.transport.requests.size());
    }

    @Test
    public void retryAfterIsCappedAtOneDay() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(429, 10L * 24 * 60 * 60));
        check.request(CheckTrigger.MANUAL);

        this.clock.advance(CheckPolicy.DAY_MS);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));
        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(2, this.transport.requests.size());
    }

    @Test
    public void htmlContentTypeIsRejectedAndNothingIsCached() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE,
                FakeTransport.typed(200, "text/html; charset=utf-8", ETAG, "{\"version\":\"" + LIVE + "\"}"));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        Assert.assertEquals(UpdateStatus.NONE, check.cached().status);
        assertLogged("Bundle answer has an unexpected content type, status 200, content type text/html; charset=utf-8");
    }

    @Test
    public void rejectedAnswerLogsNoBodyText() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE,
                FakeTransport.typed(200, "text/html", ETAG, "<html>private-marker</html>"));
        this.transport.enqueue(FakeTransport.DEV_BUNDLE,
                FakeTransport.typed(200, FakeTransport.PLAIN, ETAG, "{private-marker"));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.DAY_MS);
        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(2, logged("Update check finished: status FAILED"));
        for (String line : logLines()) {
            Assert.assertFalse(line, line.contains("private-marker"));
        }
        for (ShadowLog.LogItem item : ShadowLog.getLogsForTag(LOG_TAG)) {
            Assert.assertNull(item.throwable);
        }
    }

    @Test
    public void missingContentTypeIsRejected() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE,
                FakeTransport.typed(200, null, ETAG, "{\"version\":\"" + LIVE + "\"}"));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
    }

    @Test
    public void jsonWithoutASemverVersionIsRejected() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle("latest", ETAG));
        check.request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);

        this.clock.advance(CheckPolicy.DAY_MS);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE,
                FakeTransport.typed(200, FakeTransport.PLAIN, ETAG, "{\"description\":\"none\"}"));
        check.request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        Assert.assertEquals(UpdateStatus.NONE, check.cached().status);
    }

    @Test
    public void changelogWhoseFirstLineIsNotAVersionHeadingIsRejected() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(LIVE, ETAG));
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.markdown("<!DOCTYPE html>\n<html>"));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        Assert.assertEquals(UpdateStatus.NONE, check.cached().status);
    }

    @Test
    public void changelogServedAsHtmlIsRejected() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(LIVE, ETAG));
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.typed(200, "text/html", null, CHANGELOG));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        assertLogged("Changelog answer has an unexpected content type, status 200, content type text/html");
    }

    @Test
    public void changelogStatusRejectionLogsTheStatusOnly() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(LIVE, ETAG));
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.status(500));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        assertLogged("Changelog request answered with status 500");
        Assert.assertEquals(0, logged("Changelog answer has an unexpected content type"));
    }

    @Test
    public void truncatedJsonFailsAndCachesNothing() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE,
                FakeTransport.typed(200, FakeTransport.PLAIN, ETAG, "{\"version\":\"1.95.0-dev"));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        Assert.assertEquals(UpdateStatus.NONE, check.cached().status);
    }

    @Test
    public void truncatedChangelogFailsAndNextCheckSendsNoEtag() {
        InputStream cutOff = new InputStream() {
            private final InputStream head = FakeTransport.stream("## [1.95.0-dev.18](x) (d)\n\n### Bug Fixes\n\n");

            @Override
            public int read() throws IOException {
                int value = this.head.read();
                if (value < 0) {
                    throw new IOException("unexpected end of stream");
                }
                return value;
            }
        };
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(LIVE, ETAG));
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.withBody(200, FakeTransport.PLAIN, cutOff));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        Assert.assertEquals(UpdateStatus.NONE, check.cached().status);

        this.clock.advance(CheckPolicy.BASE_BACKOFF_MS);
        scriptLive(LIVE, CHANGELOG);
        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(FakeTransport.DEV_BUNDLE + " null", this.transport.requests.get(2));
        Assert.assertEquals(UpdateStatus.AVAILABLE, lastResult().status);
    }

    @Test
    public void oversizedJsonBodyFails() {
        StringBuilder body = new StringBuilder("{\"version\":\"" + LIVE + "\",\"description\":\"");
        for (int index = 0; index < 70 * 1024; index++) {
            body.append('a');
        }
        body.append("\"}");
        this.transport.enqueue(FakeTransport.DEV_BUNDLE,
                FakeTransport.typed(200, FakeTransport.PLAIN, ETAG, body.toString()));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
    }

    @Test
    public void changelogRequestFailureLeavesNothingCached() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(LIVE, ETAG));
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, new IOException("timeout"));
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.FAILED, lastResult().status);
        Assert.assertEquals(UpdateStatus.NONE, check.cached().status);
    }

    @Test
    public void stableInstallReadsTheMainBranchAndDevInstallTheDevBranch() {
        this.transport.enqueue(FakeTransport.MAIN_BUNDLE, FakeTransport.bundle("1.95.0", ETAG));
        immediateCheck("1.95.0").request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(FakeTransport.MAIN_BUNDLE + " null", this.transport.requests.get(0));

        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));
        immediateCheck(DEV_INSTALLED).request(CheckTrigger.AUTOMATIC);
        Assert.assertEquals(FakeTransport.DEV_BUNDLE + " null", this.transport.requests.get(1));
    }

    @Test
    public void channelSwitchDoesNotReuseTheOtherChannelsCache() {
        scriptLive(LIVE, CHANGELOG);
        immediateCheck(DEV_INSTALLED).request(CheckTrigger.AUTOMATIC);

        UpdateCheck stable = immediateCheck("1.95.0");

        Assert.assertEquals(UpdateStatus.NONE, stable.cached().status);
        Assert.assertEquals(UpdateStatus.AVAILABLE, immediateCheck(DEV_INSTALLED).cached().status);
    }

    @Test
    public void channelSwitchChecksAtOnceInsideTheOtherChannelsWindow() {
        scriptLive(LIVE, CHANGELOG);
        immediateCheck(DEV_INSTALLED).request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.BURST_FLOOR_MS);
        this.transport.enqueue(FakeTransport.MAIN_BUNDLE, FakeTransport.bundle("1.95.0", ETAG));

        immediateCheck("1.95.0").request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.UP_TO_DATE, lastResult().status);
    }

    @Test
    public void newInstalledVersionDoesNotReuseTheOldVersionsResult() {
        scriptLive(LIVE, CHANGELOG);
        immediateCheck(DEV_INSTALLED).request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.NONE, immediateCheck("1.95.0-dev.11").cached().status);
    }

    @Test
    public void hostWithoutInternetPermissionIsDisabledWithoutARequest() {
        Shadows.shadowOf(this.application).denyPermissions(INTERNET);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);

        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(UpdateStatus.DISABLED, lastResult().status);
        Assert.assertEquals(UpdateStatus.DISABLED, check.cached().status);
        Assert.assertTrue(this.transport.requests.isEmpty());
        assertLogged("Update check disabled: INTERNET permission missing");
    }

    @Test
    public void disabledReasonIsLoggedOncePerInstanceFromRequestOnly() {
        Shadows.shadowOf(this.application).denyPermissions(INTERNET);
        UpdateCheck first = immediateCheck(DEV_INSTALLED);
        UpdateCheck second = immediateCheck(DEV_INSTALLED);

        first.cached();
        first.cached();
        Assert.assertEquals(0, logged("Update check disabled"));
        first.request(CheckTrigger.AUTOMATIC);
        first.request(CheckTrigger.MANUAL);
        first.cached();
        Assert.assertEquals(1, logged("Update check disabled"));
        second.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(2, logged("Update check disabled"));
    }

    @Test
    public void refusedByThrottleLogsTheWholeMinutesLeft() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);

        this.clock.advance(CheckPolicy.MANUAL_INTERVAL_MS / 2);
        check.request(CheckTrigger.MANUAL);
        assertLogged("Bundle request refused: THROTTLED, trigger MANUAL, 1 minutes left");

        this.clock.advance(2 * CheckPolicy.HOUR_MS);
        immediateCheck(DEV_INSTALLED).request(CheckTrigger.AUTOMATIC);
        assertLogged("Bundle request refused: THROTTLED, trigger AUTOMATIC, 1320 minutes left");
    }

    @Test
    public void disabledQueryIsDisabledWithoutARequest() {
        UpdateCheck check = immediateCheck(DEV_INSTALLED, false);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.DISABLED, lastResult().status);
        Assert.assertTrue(this.transport.requests.isEmpty());
        assertLogged("Update check disabled: update check flag off");
    }

    @Test
    public void unreadableInstalledVersionIsDisabledWithoutARequest() {
        UpdateCheck check = immediateCheck("unknown");

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(UpdateStatus.DISABLED, lastResult().status);
        Assert.assertTrue(this.transport.requests.isEmpty());
        assertLogged("Update check disabled: installed version not parseable");
    }

    @Test
    public void leavingThePageMidRequestStillCachesTheResult() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = queuedCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        check.setListener(null);

        runQueued();

        Assert.assertEquals(Collections.singletonList(UpdateStatus.CHECKING), statuses());
        Assert.assertEquals(UpdateStatus.AVAILABLE, queuedCheck(DEV_INSTALLED).cached().status);
    }

    @Test
    public void processDeathMidRequestPersistsNothing() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = queuedCheck(DEV_INSTALLED);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(1, this.queued.size());
        Assert.assertEquals(UpdateStatus.NONE, queuedCheck(DEV_INSTALLED).cached().status);
        Assert.assertTrue(this.transport.requests.isEmpty());
    }

    @Test
    public void secondRequestWhileOneRunsIsIgnoredAndGetsTheCheckingState() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = queuedCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(1, this.queued.size());
        Assert.assertEquals(Arrays.asList(UpdateStatus.CHECKING, UpdateStatus.CHECKING), statuses());

        runQueued();

        Assert.assertEquals(UpdateStatus.AVAILABLE, lastResult().status);
        Assert.assertEquals(2, this.transport.requests.size());
    }

    @Test
    public void otherPageInstanceJoiningARunningCheckReceivesTheResult() {
        scriptLive(LIVE, CHANGELOG);
        CheckCollaborators collaborators = collaborators(queuedExecutor(), new RunningRequest<>());
        UpdateCheck first = new UpdateCheck(this.application, checkScope(DEV_INSTALLED, true), collaborators);
        UpdateCheck second = new UpdateCheck(this.application, checkScope(DEV_INSTALLED, true), collaborators);
        List<CheckResult> secondStates = new ArrayList<>();
        second.setListener(secondStates::add);

        first.request(CheckTrigger.AUTOMATIC);
        second.request(CheckTrigger.AUTOMATIC);
        runQueued();

        Assert.assertEquals(UpdateStatus.CHECKING, secondStates.get(0).status);
        Assert.assertEquals(UpdateStatus.AVAILABLE, secondStates.get(secondStates.size() - 1).status);
    }

    @Test
    public void manualTapInsideTheFloorReturnsTheCachedStateWithoutARequest() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.MANUAL_INTERVAL_MS - 1);

        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(2, this.transport.requests.size());
        Assert.assertEquals(UpdateStatus.AVAILABLE, lastResult().status);
        Assert.assertFalse(lastResult().checkedNow);
    }

    @Test
    public void manualTapAfterTheFloorChecksAgain() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.MANUAL_INTERVAL_MS);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(304));

        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(3, this.transport.requests.size());
        Assert.assertTrue(lastResult().checkedNow);
    }

    @Test
    public void automaticCheckInsideADayReturnsTheCachedState() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.AUTOMATIC_INTERVAL_MS - 1);

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(2, this.transport.requests.size());
        Assert.assertEquals(UpdateStatus.AVAILABLE, lastResult().status);
        Assert.assertFalse(lastResult().checkedNow);
    }

    @Test
    public void storedTimeInTheFutureCountsAsStale() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.advance(CheckPolicy.BURST_FLOOR_MS);
        this.clock.moveWallClock(-30 * CheckPolicy.DAY_MS);
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.status(304));

        check.request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(3, this.transport.requests.size());
    }

    @Test
    public void elapsedFloorStopsABurstWhenTheWallClockMovedBack() {
        scriptLive(LIVE, CHANGELOG);
        UpdateCheck check = immediateCheck(DEV_INSTALLED);
        check.request(CheckTrigger.AUTOMATIC);
        this.clock.moveWallClock(-30 * CheckPolicy.DAY_MS);

        check.request(CheckTrigger.MANUAL);

        Assert.assertEquals(2, this.transport.requests.size());
    }

    @Test
    public void listenerIsDeliveredOnTheMainThread() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));
        CheckCollaborators collaborators = new CheckCollaborators(this.cache, this.transport, this.clock, Runnable::run,
                new MainThreadExecutor(), new RunningRequest<>(), new RunningRequest<>());
        UpdateCheck check = new UpdateCheck(this.application, checkScope(DEV_INSTALLED, true), collaborators);
        check.setListener(this.results::add);

        check.request(CheckTrigger.AUTOMATIC);
        Assert.assertTrue(this.results.isEmpty());
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Assert.assertEquals(Arrays.asList(UpdateStatus.CHECKING, UpdateStatus.UP_TO_DATE), statuses());
    }

    @Test
    public void requestsCarryNoIdentifyingState() {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(DEV_INSTALLED, ETAG));

        immediateCheck(DEV_INSTALLED).request(CheckTrigger.AUTOMATIC);

        Assert.assertEquals(FakeTransport.DEV_BUNDLE + " null", this.transport.requests.get(0));
    }

    private void scriptLive(String live, String changelog) {
        this.transport.enqueue(FakeTransport.DEV_BUNDLE, FakeTransport.bundle(live, ETAG));
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.markdown(changelog));
    }

    private UpdateCheck immediateCheck(String installed) {
        return immediateCheck(installed, true);
    }

    private UpdateCheck immediateCheck(String installed, boolean enabled) {
        UpdateCheck check = new UpdateCheck(this.application, checkScope(installed, enabled),
                collaborators(Runnable::run, new RunningRequest<>()));
        check.setListener(this.results::add);
        return check;
    }

    private UpdateCheck queuedCheck(String installed) {
        UpdateCheck check = new UpdateCheck(this.application, checkScope(installed, true),
                collaborators(queuedExecutor(), this.sharedFlight));
        check.setListener(this.results::add);
        return check;
    }

    private Executor queuedExecutor() {
        return this.queued::add;
    }

    private CheckCollaborators collaborators(Executor background,
            RunningRequest<ListenerSlot<CheckResult>> runningBundle) {
        return new CheckCollaborators(this.cache, this.transport, this.clock, background, Runnable::run, runningBundle,
                new RunningRequest<>());
    }

    private void runQueued() {
        while (!this.queued.isEmpty()) {
            this.queued.poll().run();
        }
    }

    private static CheckScope checkScope(String installed, boolean enabled) {
        return new CheckScope(installed, Collections.singletonList("Proton Mail"), Arrays.asList("Shared", "Proton"),
                Collections.singleton("Floating navigation bar"), enabled);
    }

    private List<String> logLines() {
        List<String> lines = new ArrayList<>();
        for (ShadowLog.LogItem item : ShadowLog.getLogsForTag(LOG_TAG)) {
            lines.add(item.msg);
        }
        return lines;
    }

    private void assertLogged(String line) {
        Assert.assertTrue(line + " missing from " + logLines(), logLines().contains(line));
    }

    private int logged(String prefix) {
        int count = 0;
        for (String line : logLines()) {
            if (line.startsWith(prefix)) {
                count++;
            }
        }
        return count;
    }

    private CheckResult lastResult() {
        Assert.assertFalse(this.results.isEmpty());
        return this.results.get(this.results.size() - 1);
    }

    private List<UpdateStatus> statuses() {
        List<UpdateStatus> statuses = new ArrayList<>();
        for (CheckResult result : this.results) {
            statuses.add(result.status);
        }
        return statuses;
    }

}
