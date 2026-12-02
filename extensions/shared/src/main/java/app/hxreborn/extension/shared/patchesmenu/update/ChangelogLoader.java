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
import java.net.HttpURLConnection;
import java.util.List;

import android.content.Context;
import android.util.Log;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

public final class ChangelogLoader {

    static final long FRESH_MS = 5L * CheckPolicy.MINUTE_MS;

    private static final String KEY_SEPARATOR = "|";

    private static final RunningRequest<ChangelogLoader> RUNNING_CHANGELOG = new RunningRequest<>();

    private final Context context;

    private final CheckScope checkScope;

    private final ChangelogCollaborators collaborators;

    private volatile ChangelogListener listener;

    private volatile boolean refusalLogged;

    ChangelogLoader(Context context, CheckScope checkScope, ChangelogCollaborators collaborators) {
        this.context = context;
        this.checkScope = checkScope;
        this.collaborators = collaborators;
    }

    public static ChangelogLoader of(Context context, CheckScope checkScope) {
        Context application = context.getApplicationContext();
        ChangelogCollaborators collaborators = new ChangelogCollaborators(ChangelogHistoryCache.of(application),
                RepositoryFiles.TRANSPORT, RepositoryFiles.CLOCK, RepositoryFiles.BACKGROUND, new MainThreadExecutor(),
                RUNNING_CHANGELOG);
        return new ChangelogLoader(application, checkScope, collaborators);
    }

    public boolean available() {
        return isAvailable(BundleVersion.parse(this.checkScope.installedVersion));
    }

    public ChangelogResult cached() {
        BundleVersion installed = BundleVersion.parse(this.checkScope.installedVersion);
        if (!isAvailable(installed)) {
            return null;
        }
        StoredChangelog stored = this.collaborators.cache.read(cacheKey(installed));
        return (stored.releases != null) ? ChangelogResult.loaded(stored.releases, installed) : null;
    }

    public void request() {
        start(false);
    }

    public void requestManual() {
        start(true);
    }

    private void start(boolean manual) {
        BundleVersion installed = BundleVersion.parse(this.checkScope.installedVersion);
        if (!isAvailable(installed)) {
            deliver(this, ChangelogResult.failed());
            return;
        }
        String key = cacheKey(installed);
        StoredChangelog stored = this.collaborators.cache.read(key);
        long nowWallMs = this.collaborators.clock.wallMs();
        long nowElapsedMs = this.collaborators.clock.elapsedMs();
        if (isFresh(stored, nowWallMs)) {
            deliver(this, ChangelogResult.loaded(stored.releases, installed));
            return;
        }
        if (this.collaborators.runningChangelog.joinRunning(this)) {
            deliver(this, ChangelogResult.loading());
            return;
        }
        boolean refused = manual ? isRefusedManually(stored, nowWallMs, nowElapsedMs) : isBackedOff(stored, nowWallMs);
        if (refused) {
            logRefusalOnce();
            deliverToWaiting(ChangelogResult.failed());
            return;
        }
        deliver(this, ChangelogResult.loading());
        this.collaborators.background.execute(() -> loadOnWorker(installed, key, stored));
    }

    public void setListener(ChangelogListener listener) {
        this.listener = listener;
    }

    public void clearListener(ChangelogListener owner) {
        if (this.listener == owner) {
            this.listener = null;
        }
    }

    private boolean isAvailable(BundleVersion installed) {
        return this.checkScope.enabled && installed != null && RepositoryFiles.hasInternetPermission(this.context);
    }

    private static String cacheKey(BundleVersion installed) {
        return installed.channel() + KEY_SEPARATOR + installed;
    }

    private static boolean isRefusedManually(StoredChangelog stored, long nowWallMs, long nowElapsedMs) {
        long untilServerAllows = stored.serverBlockedUntilWallMs - nowWallMs;
        if (untilServerAllows > 0 && untilServerAllows <= CheckPolicy.MAX_BACKOFF_MS) {
            return true;
        }
        long sinceAttempt = nowElapsedMs - stored.record.attemptElapsedMs;
        return stored.record.attemptElapsedMs >= 0 && sinceAttempt >= 0
                && sinceAttempt < CheckPolicy.MANUAL_INTERVAL_MS;
    }

    private static boolean isFresh(StoredChangelog stored, long nowWallMs) {
        long sinceCheck = nowWallMs - stored.record.checkedWallMs;
        return stored.releases != null && stored.record.checkedWallMs >= 0 && sinceCheck >= 0 && sinceCheck < FRESH_MS;
    }

    private static boolean isBackedOff(StoredChangelog stored, long nowWallMs) {
        long untilBlocked = stored.record.blockedUntilWallMs - nowWallMs;
        return untilBlocked > 0 && untilBlocked <= CheckPolicy.MAX_BACKOFF_MS;
    }

    private void logRefusalOnce() {
        if (this.refusalLogged) {
            return;
        }
        this.refusalLogged = true;
        Log.i(SettingsRows.LOG_TAG, "Changelog request refused: backed off");
    }

    private void loadOnWorker(BundleVersion installed, String key, StoredChangelog stored) {
        ChangelogResult result = ChangelogResult.failed();
        try {
            result = load(installed, key, stored);
        } catch (RuntimeException ex) {
            Log.e(SettingsRows.LOG_TAG, "Changelog load crashed", ex);
        } finally {
            deliverToWaiting(result);
        }
    }

    private void deliverToWaiting(ChangelogResult result) {
        for (ChangelogLoader recipient : this.collaborators.runningChangelog.complete()) {
            deliver(recipient, result);
        }
    }

    private void deliver(ChangelogLoader recipient, ChangelogResult result) {
        this.collaborators.delivery.execute(() -> {
            ChangelogListener current = recipient.listener;
            if (current != null) {
                current.onChangelogResult(result);
            }
        });
    }

    private ChangelogResult load(BundleVersion installed, String key, StoredChangelog stored) {
        String etag = (stored.releases != null) ? stored.etag : null;
        long deadlineMs = this.collaborators.clock.elapsedMs() + RepositoryFiles.REQUEST_DEADLINE_MS;
        TransportResponse response;
        try {
            response = this.collaborators.transport
                .get(RepositoryFiles.url(installed.channel(), RepositoryFiles.CHANGELOG_PATH), etag);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Changelog request failed", ex);
            return storeFailure(key, stored, TransportResponse.NO_RETRY_AFTER);
        }
        try {
            return read(installed, key, stored, response, deadlineMs);
        } finally {
            response.close();
        }
    }

    private ChangelogResult read(BundleVersion installed, String key, StoredChangelog stored,
            TransportResponse response, long deadlineMs) {
        if (response.status == HttpURLConnection.HTTP_NOT_MODIFIED && stored.releases != null) {
            return storeSuccess(installed, key, stored.etag, stored.releases);
        }
        if (response.status != HttpURLConnection.HTTP_OK) {
            Log.w(SettingsRows.LOG_TAG, "Changelog request answered with status " + response.status);
            return storeFailure(key, stored, RepositoryFiles.retryAfter(response));
        }
        if (!RepositoryFiles.hasContentType(response, RepositoryFiles.CHANGELOG_CONTENT_TYPES)) {
            Log.w(SettingsRows.LOG_TAG, "Changelog answer has an unexpected content type");
            return storeFailure(key, stored, TransportResponse.NO_RETRY_AFTER);
        }
        try {
            List<ChangelogRelease> releases = ChangelogHistoryReader.read(new CappedInputStream(response.body,
                    RepositoryFiles.CHANGELOG_LIMIT_BYTES, this.collaborators.clock, deadlineMs), this.checkScope);
            if (releases == null) {
                Log.w(SettingsRows.LOG_TAG, "Changelog does not start with a version heading");
                return storeFailure(key, stored, TransportResponse.NO_RETRY_AFTER);
            }
            return storeSuccess(installed, key, response.etag, releases);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Changelog read failed", ex);
            return storeFailure(key, stored, TransportResponse.NO_RETRY_AFTER);
        }
    }

    private ChangelogResult storeSuccess(BundleVersion installed, String key, String etag,
            List<ChangelogRelease> releases) {
        boolean written = this.collaborators.cache.writeSuccess(key, etag, releases, this.collaborators.clock.wallMs(),
                this.collaborators.clock.elapsedMs());
        if (!written) {
            Log.w(SettingsRows.LOG_TAG, "Changelog could not be stored");
        }
        return ChangelogResult.loaded(releases, installed);
    }

    private ChangelogResult storeFailure(String key, StoredChangelog stored, long retryAfterSeconds) {
        int failures = stored.record.failures + 1;
        long blockedUntil = CheckPolicy.blockedUntil(this.collaborators.clock.wallMs(), failures, retryAfterSeconds);
        long serverBlockedUntil = CheckPolicy.retryAfterUntil(this.collaborators.clock.wallMs(), retryAfterSeconds);
        boolean written = this.collaborators.cache.writeFailure(key, failures, blockedUntil, serverBlockedUntil,
                this.collaborators.clock.elapsedMs());
        if (!written) {
            Log.w(SettingsRows.LOG_TAG, "Changelog failure could not be stored");
        }
        return ChangelogResult.failed();
    }

}
