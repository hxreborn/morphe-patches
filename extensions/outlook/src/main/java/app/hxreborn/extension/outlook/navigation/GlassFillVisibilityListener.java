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
package app.hxreborn.extension.outlook.navigation;

import android.app.Activity;

import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;

final class GlassFillVisibilityListener extends ActivityCallbacksAdapter {

    @Override
    public void onActivityStarted(Activity activity) {
        if (hostsDynamicBar(activity)) {
            ComposeButtonGlass.setHostVisible(true);
        }
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (hostsDynamicBar(activity)) {
            ComposeButtonGlass.setHostVisible(false);
        }
    }

    private static boolean hostsDynamicBar(Activity activity) {
        return activity.findViewById(FloatingNavigationBar.dynamicBarId()) != null;
    }

}
