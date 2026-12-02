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
import java.util.EnumSet;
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

    private static final RunningRequest<UpdateCheck> RUNNING_CHECK = new RunningRequest<>();

    private final Context context;

    private final CheckScope checkScope;

    private final CheckCollaborators collaborators;

    private volatile CheckListener listener;

    private volatile boolean disabledLogged;

    private final Set<CheckDecision> loggedRefusals = EnumSet.noneOf(CheckDecision.class);

    UpdateCheck(Context context, CheckScope checkScope, CheckCollaborators collaborators) {
        this.context = context;
        this.checkScope = checkScope;
        this.collaborators = collaborators;
    }

    public static UpdateCheck of(Context context, CheckScope checkScope) {
        Context application = context.getApplicationContext();
        CheckCollaborators collaborators = new CheckCollaborators(CheckCache.of(application), RepositoryFiles.TRANSPORT,
                RepositoryFiles.CLOCK, RepositoryFiles.BACKGROUND, new MainThreadExecutor(), RUNNING_CHECK);
        return new UpdateCheck(application, checkScope, collaborators);
    }

    public CheckResult cached() {
        BundleVersion installed = BundleVersion.parse(this.checkScope.installedVersion);
        if (disabledReason(installed) != null) {
            return statusOnly(UpdateStatus.DISABLED);
        }
        CachedCheck stored = this.collaborators.cache.read(cacheKey(installed));
        return (stored.result != null) ? stored.result : statusOnly(UpdateStatus.NONE);
    }

    public void request(CheckTrigger trigger) {
        BundleVersion installed = BundleVersion.parse(this.checkScope.installedVersion);
        String disabledReason = disabledReason(installed);
        if (disabledReason != null) {
            logDisabledOnce(disabledReason);
            deliver(this, statusOnly(UpdateStatus.DISABLED));
            return;
        }
        if (this.collaborators.runningCheck.joinRunning(this)) {
            deliver(this, statusOnly(UpdateStatus.CHECKING));
            return;
        }
        String key = cacheKey(installed);
        CachedCheck stored = this.collaborators.cache.read(key);
        long nowWallMs = this.collaborators.clock.wallMs();
        long nowElapsedMs = this.collaborators.clock.elapsedMs();
        CheckDecision verdict = CheckPolicy.decide(trigger, stored.record, stored.serverBlockedUntilWallMs, nowWallMs,
                nowElapsedMs);
        if (verdict != CheckDecision.ALLOW) {
            logRefusalOnce(verdict, trigger, CheckPolicy.remainingMs(trigger, stored.record,
                    stored.serverBlockedUntilWallMs, nowWallMs, nowElapsedMs));
            deliverToWaitingChecks(refusedResult(verdict, stored));
            return;
        }
        deliver(this, statusOnly(UpdateStatus.CHECKING));
        this.collaborators.background.execute(() -> checkOnWorker(installed, key, stored));
    }

    public void setListener(CheckListener listener) {
        this.listener = listener;
    }

    public void clearListener(CheckListener owner) {
        if (this.listener == owner) {
            this.listener = null;
        }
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

    private void logRefusalOnce(CheckDecision verdict, CheckTrigger trigger, long remainingMs) {
        if (!this.loggedRefusals.add(verdict)) {
            return;
        }
        Log.i(SettingsRows.LOG_TAG, "Update check refused: " + verdict + ", trigger " + trigger + ", "
                + minutesRoundedUp(remainingMs) + " minutes left");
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

    private static CheckResult refusedResult(CheckDecision verdict, CachedCheck stored) {
        if (verdict == CheckDecision.BACKED_OFF && stored.record.failures > 0) {
            return statusOnly(UpdateStatus.FAILED);
        }
        return (stored.result != null) ? stored.result : statusOnly(UpdateStatus.NONE);
    }

    private void checkOnWorker(BundleVersion installed, String key, CachedCheck stored) {
        CheckResult result = statusOnly(UpdateStatus.FAILED);
        try {
            result = check(installed, key, stored);
        } catch (RuntimeException ex) {
            Log.e(SettingsRows.LOG_TAG, "Update check crashed", ex);
        } finally {
            deliverToWaitingChecks(result);
        }
    }

    private void deliverToWaitingChecks(CheckResult result) {
        for (UpdateCheck recipient : this.collaborators.runningCheck.complete()) {
            deliver(recipient, result);
        }
    }

    private void deliver(UpdateCheck recipient, CheckResult result) {
        this.collaborators.delivery.execute(() -> {
            CheckListener current = recipient.listener;
            if (current != null) {
                current.onCheckResult(result);
            }
        });
    }

    private CheckResult check(BundleVersion installed, String key, CachedCheck stored) {
        String etag = (stored.result != null) ? stored.etag : null;
        long deadlineMs = requestDeadline();
        TransportResponse response;
        try {
            response = this.collaborators.transport
                .get(RepositoryFiles.url(installed.channel(), RepositoryFiles.BUNDLE_PATH), etag);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Update request failed", ex);
            return storeFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
        }
        try {
            return checkBundle(installed, key, stored, response, deadlineMs);
        } finally {
            response.close();
        }
    }

    private CheckResult checkBundle(BundleVersion installed, String key, CachedCheck stored, TransportResponse response,
            long deadlineMs) {
        if (response.status == HttpURLConnection.HTTP_NOT_MODIFIED && stored.result != null) {
            return storeSuccess(installed, key, stored.etag, stored.result, true);
        }
        if (response.status != HttpURLConnection.HTTP_OK) {
            Log.w(SettingsRows.LOG_TAG, "Update request answered with status " + response.status);
            return storeFailure(installed, key, stored, RepositoryFiles.retryAfter(response));
        }
        BundleVersion live = readLiveVersion(response, deadlineMs);
        if (live == null) {
            return storeFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
        }
        if (live.compareTo(installed) <= 0) {
            return storeSuccess(installed, key, response.etag,
                    new CheckResult(UpdateStatus.UP_TO_DATE, live.toString(), Collections.emptyList(), false), false);
        }
        return checkChangelog(installed, live, key, stored, response.etag);
    }

    private CheckResult checkChangelog(BundleVersion installed, BundleVersion live, String key, CachedCheck stored,
            String bundleEtag) {
        long deadlineMs = requestDeadline();
        TransportResponse response;
        try {
            response = this.collaborators.transport
                .get(RepositoryFiles.url(installed.channel(), RepositoryFiles.CHANGELOG_PATH), null);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Changelog request failed", ex);
            return storeFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
        }
        try {
            if (response.status != HttpURLConnection.HTTP_OK) {
                Log.w(SettingsRows.LOG_TAG, "Changelog request was not accepted, status " + response.status);
                return storeFailure(installed, key, stored, RepositoryFiles.retryAfter(response));
            }
            if (!RepositoryFiles.hasContentType(response, RepositoryFiles.CHANGELOG_CONTENT_TYPES)) {
                Log.w(SettingsRows.LOG_TAG, "Changelog request was not accepted, status " + response.status
                        + ", content type " + response.contentType);
                return storeFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
            }
            NewChanges changes = ChangelogReader.read(
                    limited(response, RepositoryFiles.CHANGELOG_LIMIT_BYTES, deadlineMs), installed, live,
                    this.checkScope);
            if (changes == null) {
                Log.w(SettingsRows.LOG_TAG, "Changelog does not start with a version heading");
                return storeFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
            }
            return storeSuccess(installed, key, bundleEtag,
                    new CheckResult(statusOf(changes), live.toString(), changes.appChanges, false), false);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Changelog read failed", ex);
            return storeFailure(installed, key, stored, TransportResponse.NO_RETRY_AFTER);
        } finally {
            response.close();
        }
    }

    private long requestDeadline() {
        return this.collaborators.clock.elapsedMs() + RepositoryFiles.REQUEST_DEADLINE_MS;
    }

    private InputStream limited(TransportResponse response, long limitBytes, long deadlineMs) {
        return new CappedInputStream(response.body, limitBytes, this.collaborators.clock, deadlineMs);
    }

    private BundleVersion readLiveVersion(TransportResponse response, long deadlineMs) {
        if (!RepositoryFiles.hasContentType(response, RepositoryFiles.BUNDLE_CONTENT_TYPES)) {
            Log.w(SettingsRows.LOG_TAG, "Bundle answer has an unexpected content type, status " + response.status
                    + ", content type " + response.contentType);
            return null;
        }
        String body;
        try {
            body = new String(Streams.readAll(limited(response, RepositoryFiles.BUNDLE_LIMIT_BYTES, deadlineMs)),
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

    private CheckResult storeSuccess(BundleVersion installed, String key, String etag, CheckResult result,
            boolean notModified) {
        boolean written = this.collaborators.cache.writeSuccess(key, etag, result, this.collaborators.clock.wallMs(),
                this.collaborators.clock.elapsedMs());
        if (!written) {
            Log.w(SettingsRows.LOG_TAG, "Update result could not be stored");
        }
        logFinished(installed, result.status, result.liveVersion, result.changes.size(), notModified);
        return new CheckResult(result.status, result.liveVersion, result.changes, true);
    }

    private CheckResult storeFailure(BundleVersion installed, String key, CachedCheck stored, long retryAfterSeconds) {
        int failures = stored.record.failures + 1;
        long nowWallMs = this.collaborators.clock.wallMs();
        long blockedUntil = CheckPolicy.blockedUntil(nowWallMs, failures, retryAfterSeconds);
        long serverBlockedUntil = CheckPolicy.retryAfterUntil(nowWallMs, retryAfterSeconds);
        boolean written = this.collaborators.cache.writeFailure(key, failures, blockedUntil, serverBlockedUntil,
                this.collaborators.clock.elapsedMs());
        if (!written) {
            Log.w(SettingsRows.LOG_TAG, "Update failure could not be stored");
        }
        Log.w(SettingsRows.LOG_TAG, "Update failure stored: failures " + failures + ", blocked for "
                + minutesRoundedUp(blockedUntil - nowWallMs) + " minutes");
        logFinished(installed, UpdateStatus.FAILED, null, 0, false);
        return statusOnly(UpdateStatus.FAILED);
    }

    private static void logFinished(BundleVersion installed, UpdateStatus status, String liveVersion, int changeCount,
            boolean notModified) {
        Log.i(SettingsRows.LOG_TAG,
                "Update check finished: status " + status + ", channel " + installed.channel() + ", installed "
                        + installed + ", live " + ((liveVersion != null) ? liveVersion : "none") + ", changes "
                        + changeCount + ", not modified " + notModified);
    }

}
