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
package app.hxreborn.extension.deepseek.background;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

final class ReplyTracker {

    private final Set<Object> streams = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());

    private int startedActivities;

    synchronized boolean activityStarted() {
        this.startedActivities++;
        return this.startedActivities == 1;
    }

    synchronized boolean activityStopped(boolean changingConfigurations) {
        this.startedActivities = Math.max(0, this.startedActivities - 1);
        return this.startedActivities == 0 && !changingConfigurations;
    }

    synchronized boolean isInBackground() {
        return this.startedActivities == 0;
    }

    synchronized void streamStarted(Object stream) {
        this.streams.add(stream);
    }

    synchronized boolean streamEnded(Object stream) {
        this.streams.remove(stream);
        return this.streams.isEmpty();
    }

    synchronized boolean hasStreams() {
        return !this.streams.isEmpty();
    }

}
