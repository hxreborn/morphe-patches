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
package app.hxreborn.extension.aliexpress.navigation;

import android.app.Activity;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class BackNavigation {

    static final int MIN_PAGES_PER_TYPE = 5;

    static final int MIN_PAGES_IN_TOTAL = 8;

    private BackNavigation() {
    }

    public static int pagesPerType(int hostLimit) {
        return raise(hostLimit, MIN_PAGES_PER_TYPE);
    }

    public static int pagesInTotal(int hostLimit) {
        return raise(hostLimit, MIN_PAGES_IN_TOTAL);
    }

    private static int raise(int hostLimit, int minimum) {
        return PatchSettings.fixBackNavigation() ? Math.max(hostLimit, minimum) : hostLimit;
    }

    public static int serverPagesPerType(int serverLimit, String activityName) {
        return hasRaisedLimit(activityName) ? pagesPerType(serverLimit) : serverLimit;
    }

    private static boolean hasRaisedLimit(String activityName) {
        return false;
    }

    public static int reachablePages(int livePages, Activity activity) {
        boolean hasStoppedPageBelow = livePages == 1 && PatchSettings.fixBackNavigation() && !activity.isTaskRoot();
        return hasStoppedPageBelow ? livePages + 1 : livePages;
    }

}
