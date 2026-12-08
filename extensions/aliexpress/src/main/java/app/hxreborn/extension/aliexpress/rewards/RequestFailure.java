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
package app.hxreborn.extension.aliexpress.rewards;

public enum RequestFailure {

    SIGN_IN_NEEDED("Failed: not signed in", false), CONNECTION("Failed: connection or server error", false),
    SCENE_NOT_FOUND("Failed: task scene not found", false),
    IN_BACKGROUND("Stopped: the app stayed in the background", true),
    TURNED_OFF("Stopped: turned off in the Patches menu", true),
    PAUSED("Paused: the app left the screen", true);

    public final String summary;

    public final boolean stopped;

    RequestFailure(String summary, boolean stopped) {
        this.summary = summary;
        this.stopped = stopped;
    }

    public static boolean isStop(String summary) {
        for (RequestFailure failure : values()) {
            if (failure.stopped && failure.summary.equals(summary)) {
                return true;
            }
        }
        return false;
    }

}
