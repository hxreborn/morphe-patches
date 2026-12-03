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
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.content.Context;
import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.streams.Streams;

public final class UpdateCheck {

    private static final String VERSION_FIELD = "version";

    private static final String KEY_SEPARATOR = "|";

    private static final RunningRequest<ListenerSlot<CheckResult>> RUNNING_BUNDLE = new RunningRequest<>();

    private static final RunningRequest<ListenerSlot<ChangelogResult>> RUNNING_CHANGELOG = new RunningRequest<>();

    private final Context context;

    private final CheckScope checkScope;

    private final CheckCollaborators collaborators;

    private final BundleVersion installedVersion;

    private final ListenerSlot<CheckResult> updateListener = new ListenerSlot<>();

    private final ListenerSlot<ChangelogResult> changelogListener = new ListenerSlot<>();

    private final Set<String> loggedRefusals = new HashSet<>();

    private volatile boolean disabledLogged;

    UpdateCheck(Context context, CheckScope checkScope, CheckCollaborators collaborators) {
        this.context = context;
        this.checkScope = checkScope;
        this.collaborators = collaborators;
        this.installedVersion = BundleVersion.parse(checkScope.installedVersion);
    }

    public static UpdateCheck of(Context context, CheckScope checkScope) {
        Context application = context.getApplicationContext();
        CheckCollaborators collaborators = new CheckCollaborators(RepositoryCache.of(application),
                RepositoryFiles.TRANSPORT, RepositoryFiles.CLOCK, RepositoryFiles.BACKGROUND, new MainThreadExecutor(),
                RUNNING_BUNDLE, RUNNING_CHANGELOG);
        return new UpdateCheck(application, checkScope, collaborators);
    }

    public boolean isEnabled() {
        return disabledReason(this.installedVersion) == null;
    }

    public CheckResult cached() {
        if (disabledReason(this.installedVersion) != null) {
            return statusOnly(UpdateStatus.DISABLED);
        }
        CheckResult stored = CacheJson.decodeResult(read(PublishedFile.BUNDLE, this.installedVersion).payload);
        return (stored != null) ? stored : statusOnly(UpdateStatus.NONE);
    }

    public ChangelogResult cachedChangelog() {
        if (disabledReason(this.installedVersion) != null) {
            return null;
        }
        List<ChangelogRelease> releases = CacheJson
            .decodeReleases(read(PublishedFile.CHANGELOG, this.installedVersion).payload);
        return (releases != null) ? ChangelogResult.loaded(releases, this.installedVersion) : null;
    }

    public void request(CheckTrigger trigger) {
        BundleVersion installed = installedVersionIfEnabled();
        if (installed == null) {
            deliver(this.updateListener, statusOnly(UpdateStatus.DISABLED));
            return;
        }
        String key = cacheKey(installed);
        CachedFile stored = this.collaborators.cache.read(PublishedFile.BUNDLE, key);
        CheckDecision verdict = decide(PublishedFile.BUNDLE, trigger, stored);
        RunningRequest<ListenerSlot<CheckResult>> running = this.collaborators.runningBundle;
        if (running.joinRunning(this.updateListener)) {
            deliver(this.updateListener, statusOnly(UpdateStatus.CHECKING));
            return;
        }
        if (verdict != CheckDecision.ALLOW) {
            deliverToWaiting(running, refusedResult(verdict, stored));
            return;
        }
        deliver(this.updateListener, statusOnly(UpdateStatus.CHECKING));
        runOnWorker(PublishedFile.BUNDLE, running, statusOnly(UpdateStatus.FAILED),
                () -> check(installed, key, stored));
    }

    public void requestChangelog(CheckTrigger trigger) {
        BundleVersion installed = installedVersionIfEnabled();
        if (installed == null) {
            deliver(this.changelogListener, ChangelogResult.failed());
            return;
        }
        String key = cacheKey(installed);
        CachedFile stored = this.collaborators.cache.read(PublishedFile.CHANGELOG, key);
        CheckDecision verdict = decide(PublishedFile.CHANGELOG, trigger, stored);
        RunningRequest<ListenerSlot<ChangelogResult>> running = this.collaborators.runningChangelog;
        if (running.joinRunning(this.changelogListener)) {
            deliver(this.changelogListener, ChangelogResult.loading());
            return;
        }
        if (verdict != CheckDecision.ALLOW) {
            deliverToWaiting(running, refusedChangelog(verdict, stored, installed));
            return;
        }
        deliver(this.changelogListener, ChangelogResult.loading());
        runOnWorker(PublishedFile.CHANGELOG, running, ChangelogResult.failed(),
                () -> loadChangelog(installed, key, stored.record.checkedWallMs));
    }

    public void setListener(CheckListener<CheckResult> listener) {
        this.updateListener.set(listener);
    }

    public void clearListener(CheckListener<CheckResult> owner) {
        this.updateListener.clear(owner);
    }

    public void setChangelogListener(CheckListener<ChangelogResult> listener) {
        this.changelogListener.set(listener);
    }

    public void clearChangelogListener(CheckListener<ChangelogResult> owner) {
        this.changelogListener.clear(owner);
    }

    private BundleVersion installedVersionIfEnabled() {
        String disabledReason = disabledReason(this.installedVersion);
        if (disabledReason == null) {
            return this.installedVersion;
        }
        logDisabledOnce(disabledReason);
        return null;
    }

    private String disabledReason(BundleVersion installed) {
        if (!this.checkScope.enabled) {
            return "update check flag off";
        }
        if (installed == null) {
            return "installed version not parseable";
        }
        if (!RepositoryFiles.hasInternetPermission(this.context)) {
            return "INTERNET permission missing";
        }
        return null;
    }

    private void logDisabledOnce(String reason) {
        if (this.disabledLogged) {
            return;
        }
        this.disabledLogged = true;
        Log.i(SettingsRows.LOG_TAG, "Update check disabled: " + reason);
    }

    private CachedFile read(PublishedFile file, BundleVersion installed) {
        return this.collaborators.cache.read(file, cacheKey(installed));
    }

    private CheckDecision decide(PublishedFile file, CheckTrigger trigger, CachedFile stored) {
        long nowWallMs = this.collaborators.clock.wallMs();
        long nowElapsedMs = this.collaborators.clock.elapsedMs();
        CheckDecision verdict = CheckPolicy.decide(file, trigger, stored.record, stored.serverBlockedUntilWallMs,
                nowWallMs, nowElapsedMs);
        if (verdict != CheckDecision.ALLOW && this.loggedRefusals.add(file.name + verdict)) {
            Log.i(SettingsRows.LOG_TAG,
                    file.name + " request refused: " + verdict + ", trigger " + trigger + ", "
                            + minutesRoundedUp(CheckPolicy.remainingMs(file, trigger, stored.record,
                                    stored.serverBlockedUntilWallMs, nowWallMs, nowElapsedMs))
                            + " minutes left");
        }
        return verdict;
    }

    private static long minutesRoundedUp(long millis) {
        return (Math.max(0, millis) + CheckPolicy.MINUTE_MS - 1) / CheckPolicy.MINUTE_MS;
    }

    private static String cacheKey(BundleVersion installed) {
        return installed.channel() + KEY_SEPARATOR + installed;
    }

    private static UpdateStatus statusOf(NewChanges changes) {
        if (!changes.appChanges.isEmpty()) {
            return UpdateStatus.AVAILABLE;
        }
        return changes.anyChange ? UpdateStatus.NOTHING_NEW : UpdateStatus.NO_NEW_CHANGES;
    }

    private static CheckResult statusOnly(UpdateStatus status) {
        return new CheckResult(status, null, Collections.emptyList(), false);
    }

    private CheckResult refusedResult(CheckDecision verdict, CachedFile stored) {
        if (isRefusedAfterFailure(verdict, stored)) {
            return statusOnly(UpdateStatus.FAILED);
        }
        CheckResult result = CacheJson.decodeResult(stored.payload);
        return (result != null) ? result : statusOnly(UpdateStatus.NONE);
    }

    private ChangelogResult refusedChangelog(CheckDecision verdict, CachedFile stored, BundleVersion installed) {
        List<ChangelogRelease> releases = CacheJson.decodeReleases(stored.payload);
        if (isRefusedAfterFailure(verdict, stored) || releases == null) {
            return ChangelogResult.failed();
        }
        return ChangelogResult.loaded(releases, installed);
    }

    private static boolean isRefusedAfterFailure(CheckDecision verdict, CachedFile stored) {
        return (verdict == CheckDecision.BACKED_OFF || verdict == CheckDecision.THROTTLED)
                && stored.record.failures > 0;
    }

    private <T> void runOnWorker(PublishedFile file, RunningRequest<ListenerSlot<T>> running, T failedResult,
            FileLoad<T> load) {
        this.collaborators.background.execute(() -> {
            T result = failedResult;
            try {
                result = load.load();
            } catch (RuntimeException ex) {
                Log.e(SettingsRows.LOG_TAG, file.name + " request crashed", ex);
            } finally {
                deliverToWaiting(running, result);
            }
        });
    }

    private <T> void deliverToWaiting(RunningRequest<ListenerSlot<T>> running, T result) {
        for (ListenerSlot<T> recipient : running.complete()) {
            deliver(recipient, result);
        }
    }

    private <T> void deliver(ListenerSlot<T> recipient, T result) {
        this.collaborators.delivery.execute(() -> recipient.deliver(result));
    }

    private CheckResult check(BundleVersion installed, String key, CachedFile stored) {
        CheckResult storedResult = CacheJson.decodeResult(stored.payload);
        long deadlineMs = requestDeadline();
        TransportResponse response = fetch(PublishedFile.BUNDLE, installed,
                (storedResult != null) ? stored.etag : null);
        if (response == null) {
            return storeUpdateFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
        }
        try {
            if (response.status == HttpURLConnection.HTTP_NOT_MODIFIED && storedResult != null) {
                return storeResult(installed, key, stored.etag, storedResult, true);
            }
            if (!isAccepted(PublishedFile.BUNDLE, response)) {
                return storeUpdateFailure(installed, key, stored, RepositoryFiles.retryAfter(response));
            }
            BundleVersion live = readLiveVersion(response, deadlineMs);
            if (live == null) {
                return storeUpdateFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
            }
            if (live.compareTo(installed) <= 0) {
                return storeResult(installed, key, response.etag,
                        new CheckResult(UpdateStatus.UP_TO_DATE, live.toString(), Collections.emptyList(), false),
                        false);
            }
            return checkChangelog(installed, live, key, stored, response.etag);
        } finally {
            response.close();
        }
    }

    private CheckResult checkChangelog(BundleVersion installed, BundleVersion live, String key, CachedFile stored,
            String bundleEtag) {
        long deadlineMs = requestDeadline();
        TransportResponse response = fetch(PublishedFile.CHANGELOG, installed, null);
        if (response == null) {
            return storeUpdateFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
        }
        try {
            if (!isAccepted(PublishedFile.CHANGELOG, response)) {
                return storeUpdateFailure(installed, key, stored, RepositoryFiles.retryAfter(response));
            }
            NewChangesCollector newChanges = new NewChangesCollector(installed, live, this.checkScope);
            ReleaseHistoryCollector history = new ReleaseHistoryCollector(this.checkScope);
            if (!parseChangelog(response, deadlineMs, newChanges, history)) {
                return storeUpdateFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
            }
            NewChanges changes = newChanges.result();
            if (changes == null) {
                Log.w(SettingsRows.LOG_TAG, "Changelog read limit reached before the installed version");
                return storeUpdateFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
            }
            storeReleases(key, response.etag, history.releases());
            return storeResult(installed, key, bundleEtag,
                    new CheckResult(statusOf(changes), live.toString(), changes.appChanges, false), false);
        } finally {
            response.close();
        }
    }

    private ChangelogResult loadChangelog(BundleVersion installed, String key, long checkedWallMsAtRequest) {
        CachedFile stored = this.collaborators.cache.read(PublishedFile.CHANGELOG, key);
        List<ChangelogRelease> storedReleases = CacheJson.decodeReleases(stored.payload);
        if (storedReleases != null && stored.record.checkedWallMs != checkedWallMsAtRequest) {
            return ChangelogResult.loaded(storedReleases, installed);
        }
        long deadlineMs = requestDeadline();
        TransportResponse response = fetch(PublishedFile.CHANGELOG, installed,
                (storedReleases != null) ? stored.etag : null);
        if (response == null) {
            return storeChangelogFailure(key, stored, TransportResponse.NO_RETRY_AFTER);
        }
        try {
            if (response.status == HttpURLConnection.HTTP_NOT_MODIFIED && storedReleases != null) {
                storeReleases(key, stored.etag, storedReleases);
                return ChangelogResult.loaded(storedReleases, installed);
            }
            if (!isAccepted(PublishedFile.CHANGELOG, response)) {
                return storeChangelogFailure(key, stored, RepositoryFiles.retryAfter(response));
            }
            ReleaseHistoryCollector history = new ReleaseHistoryCollector(this.checkScope);
            if (!parseChangelog(response, deadlineMs, history)) {
                return storeChangelogFailure(key, stored, TransportResponse.NO_RETRY_AFTER);
            }
            List<ChangelogRelease> releases = history.releases();
            storeReleases(key, response.etag, releases);
            return ChangelogResult.loaded(releases, installed);
        } finally {
            response.close();
        }
    }

    private TransportResponse fetch(PublishedFile file, BundleVersion installed, String etag) {
        try {
            return this.collaborators.transport.get(RepositoryFiles.url(installed.channel(), file.path), etag);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, file.name + " request failed", ex);
            return null;
        }
    }

    private static boolean isAccepted(PublishedFile file, TransportResponse response) {
        if (response.status != HttpURLConnection.HTTP_OK) {
            Log.w(SettingsRows.LOG_TAG, file.name + " request answered with status " + response.status);
            return false;
        }
        if (!RepositoryFiles.hasContentType(response, file.contentTypes)) {
            Log.w(SettingsRows.LOG_TAG, file.name + " answer has an unexpected content type, status " + response.status
                    + ", content type " + response.contentType);
            return false;
        }
        return true;
    }

    private boolean parseChangelog(TransportResponse response, long deadlineMs, ChangelogCollector... collectors) {
        try {
            if (ChangelogParser.parse(limited(response, PublishedFile.CHANGELOG, deadlineMs), collectors)) {
                return true;
            }
            Log.w(SettingsRows.LOG_TAG, "Changelog does not start with a version heading");
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Changelog read failed", ex);
        }
        return false;
    }

    private long requestDeadline() {
        return this.collaborators.clock.elapsedMs() + RepositoryFiles.REQUEST_DEADLINE_MS;
    }

    private InputStream limited(TransportResponse response, PublishedFile file, long deadlineMs) {
        return new CappedInputStream(response.body, file.limitBytes, this.collaborators.clock, deadlineMs);
    }

    private BundleVersion readLiveVersion(TransportResponse response, long deadlineMs) {
        String body;
        try {
            body = new String(Streams.readAll(limited(response, PublishedFile.BUNDLE, deadlineMs)),
                    StandardCharsets.UTF_8);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Bundle read failed", ex);
            return null;
        }
        try {
            BundleVersion live = BundleVersion.parse(new JSONObject(body).optString(VERSION_FIELD, null));
            if (live == null) {
                Log.w(SettingsRows.LOG_TAG, "Bundle answer has no valid version");
            }
            return live;
        } catch (JSONException ex) {
            Log.w(SettingsRows.LOG_TAG, "Bundle answer is not valid JSON");
            return null;
        }
    }

    private CheckResult storeResult(BundleVersion installed, String key, String etag, CheckResult result,
            boolean notModified) {
        storeSuccess(PublishedFile.BUNDLE, key, etag, CacheJson.encodeResult(result));
        logFinished(installed, result.status, result.liveVersion, result.changes.size(), notModified);
        return new CheckResult(result.status, result.liveVersion, result.changes, true);
    }

    private void storeReleases(String key, String etag, List<ChangelogRelease> releases) {
        storeSuccess(PublishedFile.CHANGELOG, key, etag, CacheJson.encodeReleases(releases));
    }

    private void storeSuccess(PublishedFile file, String key, String etag, String payload) {
        boolean written = payload != null && this.collaborators.cache.writeSuccess(file, key, etag, payload,
                this.collaborators.clock.wallMs(), this.collaborators.clock.elapsedMs());
        if (!written) {
            Log.w(SettingsRows.LOG_TAG, file.name + " result could not be stored");
        }
    }

    private CheckResult storeUpdateFailure(BundleVersion installed, String key, CachedFile stored,
            long retryAfterSeconds) {
        storeFailure(PublishedFile.BUNDLE, key, stored, retryAfterSeconds);
        logFinished(installed, UpdateStatus.FAILED, null, 0, false);
        return statusOnly(UpdateStatus.FAILED);
    }

    private ChangelogResult storeChangelogFailure(String key, CachedFile stored, long retryAfterSeconds) {
        storeFailure(PublishedFile.CHANGELOG, key, stored, retryAfterSeconds);
        return ChangelogResult.failed();
    }

    private void storeFailure(PublishedFile file, String key, CachedFile stored, long retryAfterSeconds) {
        int failures = stored.record.failures + 1;
        long nowWallMs = this.collaborators.clock.wallMs();
        long blockedUntil = CheckPolicy.blockedUntil(nowWallMs, failures, retryAfterSeconds);
        boolean written = this.collaborators.cache.writeFailure(file, key, failures, blockedUntil,
                CheckPolicy.retryAfterUntil(nowWallMs, retryAfterSeconds), this.collaborators.clock.elapsedMs());
        if (!written) {
            Log.w(SettingsRows.LOG_TAG, file.name + " failure could not be stored");
        }
        Log.w(SettingsRows.LOG_TAG, file.name + " failure stored: failures " + failures + ", blocked for "
                + minutesRoundedUp(blockedUntil - nowWallMs) + " minutes");
    }

    private static void logFinished(BundleVersion installed, UpdateStatus status, String liveVersion, int changeCount,
            boolean notModified) {
        Log.i(SettingsRows.LOG_TAG,
                "Update check finished: status " + status + ", channel " + installed.channel() + ", installed "
                        + installed + ", live " + ((liveVersion != null) ? liveVersion : "none") + ", changes "
                        + changeCount + ", not modified " + notModified);
    }

}
