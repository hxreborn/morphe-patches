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
package app.hxreborn.extension.shared.patchesmenu;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import android.content.Context;

final class RunningValues {

    private static final Map<Context, RunningValues> APPLICATIONS = new WeakHashMap<>();

    private final Map<String, Serializable> running = new HashMap<>();

    private final Map<String, Serializable> acknowledged = new HashMap<>();

    static RunningValues of(Context context) {
        final Context application = context.getApplicationContext();
        RunningValues values = APPLICATIONS.get(application);
        if (values == null) {
            values = new RunningValues();
            APPLICATIONS.put(application, values);
        }
        return values;
    }

    Serializable running(String key, Serializable current) {
        if (!this.running.containsKey(key)) {
            this.running.put(key, current);
        }
        return this.running.get(key);
    }

    void acknowledge(String key, Serializable value) {
        this.acknowledged.put(key, value);
    }

    Map<String, Serializable> acknowledged() {
        return new HashMap<>(this.acknowledged);
    }

}
