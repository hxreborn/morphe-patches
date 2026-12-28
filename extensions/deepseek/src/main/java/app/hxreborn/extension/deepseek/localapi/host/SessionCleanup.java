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
package app.hxreborn.extension.deepseek.localapi.host;

final class SessionCleanup {

    private final OwnedSessions sessions;

    private final RequestTimer timer;

    private final HostLog log;

    SessionCleanup(OwnedSessions sessions, RequestTimer timer, HostLog log) {
        this.sessions = sessions;
        this.timer = timer;
        this.log = log;
    }

    void startUse(String accountId, String sessionId) {
        if (!this.sessions.add(accountId, sessionId)) {
            this.log.warn("Local API could not store the id of its chat");
        }
    }

    void endUse(DeepSeekApi api, String sessionId) {
        try {
            delete(api, sessionId);
        } catch (Exception ex) {
            this.log.warn("Local API could not delete its chat and will try again later");
        } finally {
            this.sessions.release(sessionId);
        }
    }

    void keepForLater(String sessionId) {
        this.log.warn("Local API may not use the network now and will delete its chat later");
        this.sessions.release(sessionId);
    }

    void stopReply(DeepSeekApi api, String json) {
        try {
            if (!this.timer.runWithin(this.timer.cleanupStepMs, () -> api.stop(json))) {
                this.log.warn("DeepSeek refused to stop a Local API reply");
            }
        } catch (Exception ex) {
            this.log.warn("Local API could not stop its reply");
        }
    }

    void deleteLeftovers(HostAccess host) {
        if (!this.sessions.hasLeftovers() || !host.mayUseNetwork()) {
            return;
        }
        try {
            HostSession session = host.session();
            if (session == null) {
                return;
            }
            DeepSeekApi api = new DeepSeekApi(session);
            for (String sessionId : this.sessions.leftoversOf(session.accountId())) {
                if (!host.mayUseNetwork()) {
                    return;
                }
                delete(api, sessionId);
            }
        } catch (Exception | LinkageError ex) {
            this.log.warn("Local API could not delete an earlier chat and will try again later");
        }
    }

    private void delete(DeepSeekApi api, String sessionId) throws Exception {
        if (!this.timer.runWithin(this.timer.cleanupStepMs, () -> api.deleteSession(sessionId))) {
            this.log.warn("DeepSeek refused to delete a Local API chat");
        } else if (!this.sessions.forget(sessionId)) {
            this.log.warn("Local API could not forget the id of a deleted chat");
        }
    }

}
