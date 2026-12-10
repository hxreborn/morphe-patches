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
package app.hxreborn.extension.pepper.filter;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Log;

import app.hxreborn.extension.pepper.PatchSettings;

final class HiddenThreads {

    private static final String IDS_KEY = "ids";

    private static final String ID_SEPARATOR = ",";

    private static final int MAX_STORED_IDS = 2000;

    private final SharedPreferences store;

    private final Set<Long> ids = new LinkedHashSet<>();

    private boolean changed;

    HiddenThreads(SharedPreferences store) {
        this.store = store;
        for (String id : TextUtils.split(store.getString(IDS_KEY, ""), ID_SEPARATOR)) {
            try {
                this.ids.add(Long.valueOf(id));
            } catch (NumberFormatException ex) {
                Log.w(PatchSettings.LOG_TAG, "Dropping a malformed hidden thread id", ex);
                this.changed = true;
            }
        }
    }

    synchronized boolean contains(long id) {
        return this.ids.contains(id);
    }

    synchronized void set(long id, boolean hidden) {
        this.changed |= hidden ? this.ids.add(id) : this.ids.remove(id);
    }

    synchronized void clear() {
        this.changed |= !this.ids.isEmpty();
        this.ids.clear();
        save();
    }

    synchronized void save() {
        if (!this.changed) {
            return;
        }
        Iterator<Long> oldest = this.ids.iterator();
        while (this.ids.size() > MAX_STORED_IDS) {
            oldest.next();
            oldest.remove();
        }
        this.store.edit().putString(IDS_KEY, TextUtils.join(ID_SEPARATOR, this.ids)).apply();
        this.changed = false;
    }

}
