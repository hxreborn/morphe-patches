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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Executor;

import android.app.Application;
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
public class ChangelogLoaderTest {

    private static final String INTERNET = "android.permission.INTERNET";

    private static final String INSTALLED = "1.95.0-dev.10";

    private static final String CACHE_KEY = "dev|" + INSTALLED;

    private static final String NEWER_INSTALLED = "1.95.0-dev.11";

    private static final long SECONDS_INSIDE_MANUAL_FLOOR = 29L;

    private static final long SECONDS_PAST_MANUAL_FLOOR = 31L;

    private static final long RETRY_AFTER_SECONDS = 3600L;

    private static final String ETAG = "\"changelog-etag-1\"";

    private static final String RESOURCE = "changelog-1.95.0.txt";

    private static final String REPOSITORY = "https://github.com/hxreborn/morphe-patches";

    private static final String OTHER_SHA = "abc1234000000000000000000000000000000000";

    private static final String OTHER_APP_CHANGELOG = "## [1.95.0-dev.18](x) (2026-12-02)\n\n### Bug Fixes\n\n"
            + "* **Other - Menu:** not ours ([abc1234](" + REPOSITORY + "/commit/" + OTHER_SHA + "))\n";

    private static final long DRIP_INTERVAL_MS = 9_000L;

    private static final long MINUTES_TO_ADVANCE_PAST_BACKOFF = 16L;

    private final RunningRequest<ChangelogLoader> sharedFlight = new RunningRequest<>();

    private final FakeTransport transport = new FakeTransport();

    private final FakeClock clock = new FakeClock();

    private final List<ChangelogResult> results = new ArrayList<>();

    private final Deque<Runnable> queued = new ArrayDeque<>();

    private Application application;

    private ChangelogHistoryCache cache;

    @Before
    public void setUp() {
        this.application = RuntimeEnvironment.getApplication();
        Shadows.shadowOf(this.application).grantPermissions(INTERNET);
        this.cache = ChangelogHistoryCache.of(this.application);
        ShadowLog.clear();
    }

    @Test
    public void firstRequestLoadsGroupedReleases() throws IOException {
        scriptChangelog(ETAG, resourceText());
        ChangelogLoader loader = immediateLoader(INSTALLED);

        loader.request();

        Assert.assertEquals(Arrays.asList(ChangelogStatus.LOADING, ChangelogStatus.LOADED), statuses());
        ChangelogResult result = lastResult();
        Assert.assertEquals(2, result.releases.size());
        Assert.assertEquals("1.95.0", result.releases.get(0).baseVersion);
        Assert.assertFalse(result.releases.get(0).installed);
        Assert.assertFalse(result.releases.get(1).installed);
        Assert.assertEquals(Collections.singletonList(FakeTransport.DEV_CHANGELOG + " null"), this.transport.requests);
        Assert.assertTrue(logLines().toString(), logLines().isEmpty());
    }

    @Test
    public void cachedReadReturnsTheStoredReleasesOnly() throws IOException {
        Assert.assertNull(immediateLoader(INSTALLED).cached());
        scriptChangelog(ETAG, resourceText());
        immediateLoader(INSTALLED).request();

        ChangelogResult cached = immediateLoader(INSTALLED).cached();

        Assert.assertEquals(ChangelogStatus.LOADED, cached.status);
        Assert.assertEquals(2, cached.releases.size());
        Assert.assertFalse(cached.releases.get(0).installed);
    }

    @Test
    public void resultYoungerThanFiveMinutesIsShownWithoutARequest() throws IOException {
        scriptChangelog(ETAG, resourceText());
        ChangelogLoader loader = immediateLoader(INSTALLED);
        loader.request();
        this.results.clear();
        this.clock.advance(ChangelogLoader.FRESH_MS - 1);

        loader.request();

        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(Collections.singletonList(ChangelogStatus.LOADED), statuses());
        Assert.assertEquals(2, lastResult().releases.size());
    }

    @Test
    public void olderResultSendsOneConditionalRequestAndReusesTheParseOn304() throws IOException {
        scriptChangelog(ETAG, resourceText());
        ChangelogLoader loader = immediateLoader(INSTALLED);
        loader.request();
        this.clock.advance(ChangelogLoader.FRESH_MS);
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.status(304));
        this.results.clear();

        loader.request();

        Assert.assertEquals(2, this.transport.requests.size());
        Assert.assertEquals(FakeTransport.DEV_CHANGELOG + " " + ETAG, this.transport.requests.get(1));
        Assert.assertEquals(Arrays.asList(ChangelogStatus.LOADING, ChangelogStatus.LOADED), statuses());
        Assert.assertEquals(2, lastResult().releases.size());
        this.clock.advance(ChangelogLoader.FRESH_MS - 1);
        loader.request();
        Assert.assertEquals(2, this.transport.requests.size());
    }

    @Test
    public void olderResultIsReplacedByAChangedFile() throws IOException {
        scriptChangelog(ETAG, resourceText());
        ChangelogLoader loader = immediateLoader(INSTALLED);
        loader.request();
        this.clock.advance(ChangelogLoader.FRESH_MS);
        scriptChangelog("\"changelog-etag-2\"", OTHER_APP_CHANGELOG);

        loader.request();

        Assert.assertTrue(lastResult().releases.isEmpty());
        Assert.assertEquals(ChangelogStatus.LOADED, lastResult().status);
        Assert.assertEquals("\"changelog-etag-2\"", this.cache.read(CACHE_KEY).etag);
    }

    @Test
    public void fileWithoutChangesForTheAppLoadsAnEmptyList() {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.markdown(OTHER_APP_CHANGELOG));
        ChangelogLoader loader = immediateLoader(INSTALLED);

        loader.request();

        Assert.assertEquals(ChangelogStatus.LOADED, lastResult().status);
        Assert.assertTrue(lastResult().releases.isEmpty());
        Assert.assertNotNull(loader.cached());
    }

    @Test
    public void offlineFailsAndBacksOffTheNextRequests() {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, new IOException("offline"));
        ChangelogLoader loader = immediateLoader(INSTALLED);

        loader.request();
        loader.request();

        Assert.assertEquals(ChangelogStatus.FAILED, lastResult().status);
        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(Arrays.asList(ChangelogStatus.LOADING, ChangelogStatus.FAILED, ChangelogStatus.FAILED),
                statuses());
        Assert.assertEquals(1, logged("Changelog request refused: backed off"));
    }

    @Test
    public void installedVersionChangeSendsAFullRequestInsteadOfAConditionalOne() throws IOException {
        scriptChangelog(ETAG, resourceText());
        immediateLoader(INSTALLED).request();
        this.clock.advance(ChangelogLoader.FRESH_MS);
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.markdown(OTHER_APP_CHANGELOG));
        this.results.clear();

        immediateLoader(NEWER_INSTALLED).request();

        Assert.assertEquals(FakeTransport.DEV_CHANGELOG + " null", this.transport.requests.get(1));
        Assert.assertEquals(ChangelogStatus.LOADED, lastResult().status);
        Assert.assertTrue(lastResult().releases.isEmpty());
        Assert.assertNull(immediateLoader(INSTALLED).cached());
    }

    @Test
    public void manualRequestSkipsTheFailureBackoffOutsideTheFloor() throws IOException {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.status(500));
        ChangelogLoader loader = immediateLoader(INSTALLED);
        loader.request();
        this.clock.advance(SECONDS_PAST_MANUAL_FLOOR * CheckPolicy.MILLIS_PER_SECOND);
        scriptChangelog(ETAG, resourceText());

        loader.requestManual();

        Assert.assertEquals(2, this.transport.requests.size());
        Assert.assertEquals(ChangelogStatus.LOADED, lastResult().status);
    }

    @Test
    public void manualRequestInsideTheFloorReturnsTheStoredFailure() {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.status(500));
        ChangelogLoader loader = immediateLoader(INSTALLED);
        loader.request();
        this.clock.advance(SECONDS_INSIDE_MANUAL_FLOOR * CheckPolicy.MILLIS_PER_SECOND);

        loader.requestManual();

        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(ChangelogStatus.FAILED, lastResult().status);
    }

    @Test
    public void manualRequestHonoursARetryAfterBlock() throws IOException {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.status(429, RETRY_AFTER_SECONDS));
        ChangelogLoader loader = immediateLoader(INSTALLED);
        loader.request();
        this.clock.advance(SECONDS_PAST_MANUAL_FLOOR * CheckPolicy.MILLIS_PER_SECOND);

        loader.requestManual();

        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(ChangelogStatus.FAILED, lastResult().status);
        this.clock.advance(RETRY_AFTER_SECONDS * CheckPolicy.MILLIS_PER_SECOND);
        scriptChangelog(ETAG, resourceText());

        loader.requestManual();

        Assert.assertEquals(2, this.transport.requests.size());
        Assert.assertEquals(ChangelogStatus.LOADED, lastResult().status);
    }

    @Test
    public void requestIsAllowedAgainWhenTheBackoffEnds() throws IOException {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.status(500));
        ChangelogLoader loader = immediateLoader(INSTALLED);
        loader.request();
        this.clock.advance(MINUTES_TO_ADVANCE_PAST_BACKOFF * CheckPolicy.MINUTE_MS);
        scriptChangelog(ETAG, resourceText());

        loader.request();

        Assert.assertEquals(ChangelogStatus.LOADED, lastResult().status);
        Assert.assertEquals(2, this.transport.requests.size());
    }

    @Test
    public void failureKeepsTheCachedReleases() throws IOException {
        scriptChangelog(ETAG, resourceText());
        ChangelogLoader loader = immediateLoader(INSTALLED);
        loader.request();
        this.clock.advance(ChangelogLoader.FRESH_MS);
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, new IOException("offline"));

        loader.request();

        Assert.assertEquals(ChangelogStatus.FAILED, lastResult().status);
        Assert.assertEquals(2, loader.cached().releases.size());
        Assert.assertEquals(ETAG, this.cache.read(CACHE_KEY).etag);
    }

    @Test
    public void unexpectedStatusOrContentTypeFails() {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.status(404));
        ChangelogLoader loader = immediateLoader(INSTALLED);
        loader.request();
        Assert.assertEquals(ChangelogStatus.FAILED, lastResult().status);
        assertLogged("Changelog request answered with status 404");

        this.clock.advance(MINUTES_TO_ADVANCE_PAST_BACKOFF * CheckPolicy.MINUTE_MS);
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG,
                FakeTransport.typed(200, "text/html", null, OTHER_APP_CHANGELOG));
        loader.request();

        Assert.assertEquals(ChangelogStatus.FAILED, lastResult().status);
        assertLogged("Changelog answer has an unexpected content type");
    }

    @Test
    public void bodyWithoutAVersionHeadingFailsWithoutLoggingTheBody() {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.markdown("secret-marker not a changelog\n"));
        ChangelogLoader loader = immediateLoader(INSTALLED);

        loader.request();

        Assert.assertEquals(ChangelogStatus.FAILED, lastResult().status);
        assertLogged("Changelog does not start with a version heading");
        for (String line : logLines()) {
            Assert.assertFalse(line, line.contains("secret-marker"));
        }
    }

    @Test
    public void slowBodyFailsAtTheRequestDeadline() {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG,
                FakeTransport.withBody(200, FakeTransport.PLAIN, new DrippingStream(this.clock, DRIP_INTERVAL_MS)));
        ChangelogLoader loader = immediateLoader(INSTALLED);

        loader.request();

        Assert.assertEquals(ChangelogStatus.FAILED, lastResult().status);
        assertLogged("Changelog read failed");
    }

    @Test
    public void stableBundleReadsTheMainChannelWithItsOwnCache() throws IOException {
        scriptChangelog(ETAG, resourceText());
        immediateLoader(INSTALLED).request();
        this.transport.enqueue(FakeTransport.MAIN_CHANGELOG, FakeTransport.markdown(resourceText()));

        immediateLoader("1.95.0").request();

        Assert.assertEquals(FakeTransport.MAIN_CHANGELOG + " null", this.transport.requests.get(1));
        Assert.assertEquals(ChangelogStatus.LOADED, lastResult().status);
        Assert.assertTrue(lastResult().releases.get(0).installed);
    }

    @Test
    public void disabledCheckOrMissingPermissionNeverRequests() {
        ChangelogLoader disabled = immediateLoader(INSTALLED, false);
        Assert.assertFalse(disabled.available());
        disabled.request();
        Assert.assertEquals(ChangelogStatus.FAILED, lastResult().status);
        Assert.assertTrue(this.transport.requests.isEmpty());

        Shadows.shadowOf(this.application).denyPermissions(INTERNET);
        Assert.assertFalse(immediateLoader(INSTALLED).available());
        Assert.assertFalse(immediateLoader("not a version").available());
    }

    @Test
    public void onlyOneRequestIsInFlightAndEveryWaitingLoaderGetsTheResult() throws IOException {
        scriptChangelog(ETAG, resourceText());
        List<ChangelogResult> otherResults = new ArrayList<>();
        ChangelogLoader first = queuedLoader(INSTALLED);
        ChangelogLoader second = queuedLoader(INSTALLED);
        second.setListener(otherResults::add);

        first.request();
        second.request();

        Assert.assertEquals(1, this.queued.size());
        runQueued();
        Assert.assertEquals(1, this.transport.requests.size());
        Assert.assertEquals(ChangelogStatus.LOADED, lastResult().status);
        Assert.assertEquals(ChangelogStatus.LOADED, otherResults.get(otherResults.size() - 1).status);
    }

    @Test
    public void updateCheckKeysSurviveAChangelogWrite() throws IOException {
        CheckCache updateCache = CheckCache.of(this.application);
        updateCache.writeSuccess("dev|" + INSTALLED, ETAG,
                new CheckResult(UpdateStatus.UP_TO_DATE, INSTALLED, Collections.<ChangeEntry>emptyList(), false),
                this.clock.wallMs(), this.clock.elapsedMs());
        scriptChangelog(ETAG, resourceText());

        immediateLoader(INSTALLED).request();

        Assert.assertEquals(UpdateStatus.UP_TO_DATE, updateCache.read("dev|" + INSTALLED).result.status);
    }

    private void scriptChangelog(String etag, String body) {
        this.transport.enqueue(FakeTransport.DEV_CHANGELOG, FakeTransport.typed(200, FakeTransport.PLAIN, etag, body));
    }

    private ChangelogLoader immediateLoader(String installed) {
        return immediateLoader(installed, true);
    }

    private ChangelogLoader immediateLoader(String installed, boolean enabled) {
        ChangelogLoader loader = new ChangelogLoader(this.application, checkScope(installed, enabled),
                collaborators(Runnable::run, new RunningRequest<>()));
        loader.setListener(this.results::add);
        return loader;
    }

    private ChangelogLoader queuedLoader(String installed) {
        ChangelogLoader loader = new ChangelogLoader(this.application, checkScope(installed, true),
                collaborators(this.queued::add, this.sharedFlight));
        loader.setListener(this.results::add);
        return loader;
    }

    private ChangelogCollaborators collaborators(Executor background,
            RunningRequest<ChangelogLoader> runningChangelog) {
        return new ChangelogCollaborators(this.cache, this.transport, this.clock, background, Runnable::run,
                runningChangelog);
    }

    private void runQueued() {
        while (!this.queued.isEmpty()) {
            this.queued.poll().run();
        }
    }

    private static CheckScope checkScope(String installed, boolean enabled) {
        return new CheckScope(installed, Collections.singletonList("Proton"), Collections.<String>emptyList(),
                new HashSet<String>(), enabled);
    }

    private static String resourceText() throws IOException {
        try (InputStream stream = ChangelogLoaderTest.class.getResourceAsStream(RESOURCE)) {
            Assert.assertNotNull(stream);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = stream.read(buffer)) >= 0) {
                bytes.write(buffer, 0, read);
            }
            return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private List<String> logLines() {
        List<String> lines = new ArrayList<>();
        for (ShadowLog.LogItem item : ShadowLog.getLogsForTag(SettingsRows.LOG_TAG)) {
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

    private ChangelogResult lastResult() {
        Assert.assertFalse(this.results.isEmpty());
        return this.results.get(this.results.size() - 1);
    }

    private List<ChangelogStatus> statuses() {
        List<ChangelogStatus> statuses = new ArrayList<>();
        for (ChangelogResult result : this.results) {
            statuses.add(result.status);
        }
        return statuses;
    }

}
