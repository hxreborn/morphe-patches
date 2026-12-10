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
package app.hxreborn.extension.localsend.receive;

import android.app.Activity;
import android.os.Bundle;

import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;

final class HostPresenceWatcher extends ActivityCallbacksAdapter {

    private final String hostActivityName;

    HostPresenceWatcher(String hostActivityName) {
        this.hostActivityName = hostActivityName;
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        if (activity.getClass().getName().equals(this.hostActivityName)) {
            HostPresence.created();
        }
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (activity.getClass().getName().equals(this.hostActivityName)) {
            HostPresence.destroyed();
        }
    }

}
