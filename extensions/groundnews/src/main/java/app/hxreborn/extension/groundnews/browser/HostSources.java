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
package app.hxreborn.extension.groundnews.browser;

import java.io.Serializable;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;

final class HostSources {

    private HostSources() {
    }

    static Object currentScreen(Object navController) {
        return null;
    }

    static void navigateInApp(Object navController, int action, Bundle arguments) {
    }

    static boolean opensOutsideStory(Activity activity) {
        return false;
    }

    static Object createViewModelFactory(Context application) {
        return null;
    }

    static Object createSourceFinder(Object viewModelFactory) {
        return null;
    }

    static Object createOpenTracker(Object viewModelFactory) {
        return null;
    }

    static void observeSelectedSource(Object sourceFinder, Object observer) {
    }

    static void stopObservingSelectedSource(Object sourceFinder, Object observer) {
    }

    static void findSource(Object sourceFinder, String storyId, String sourceId, Serializable sortOrder,
            List<?> filters, String coverage) {
    }

    static String articleUrl(Object source) {
        return null;
    }

    static void trackArticleOpened(Object openTracker, Object source) {
    }

    static void trackStoryOpened(Object sourceFinder, String storyId) {
    }

}
