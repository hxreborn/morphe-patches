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

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;

import app.hxreborn.extension.pepper.PatchSettings;

@SuppressWarnings("unused")
public final class DealFilter {

    private static final String HIDDEN_THREADS_PREFERENCES = "hx_pepper_filter_hidden";

    private static final long DISCUSSION_TYPE = 3;

    private static final long NO_THREAD = 0;

    private static final SharedPreferences.OnSharedPreferenceChangeListener RULES_RELOADER = DealFilter::reloadRules;

    private static volatile FilterRules rules = FilterRules.NONE;

    private static volatile HiddenThreads hiddenThreads;

    private static int rebindRequestedPosition = -1;

    private DealFilter() {
    }

    public static void initialize(Application application) {
        SharedPreferences preferences = PatchSettings.preferences(application);
        hiddenThreads = new HiddenThreads(
                application.getSharedPreferences(HIDDEN_THREADS_PREFERENCES, Context.MODE_PRIVATE));
        rules = FilterRules.read(preferences);
        if (rules.isEmpty()) {
            hiddenThreads.clear();
        }
        preferences.registerOnSharedPreferenceChangeListener(RULES_RELOADER);
    }

    public static boolean isActive() {
        return !rules.isEmpty() && hiddenThreads != null;
    }

    public static void classifyThread(long threadId, String title, String store, String poster, String category,
            Double price, Integer temperature, Boolean expired, Boolean local, long threadType) {
        hiddenThreads.set(threadId,
                hides(title, store, poster, category, price, temperature, expired, local, threadType));
    }

    public static void saveHiddenThreads() {
        hiddenThreads.save();
    }

    public static void showThreadRow(View row, long threadId) {
        HiddenThreads hidden = hiddenThreads;
        boolean hide = threadId != NO_THREAD && hidden != null && hidden.contains(threadId);
        Object saved = row.getTag(rowSizeTagKey());
        ViewGroup.LayoutParams params = row.getLayoutParams();
        if (params == null || hide == (saved != null)) {
            return;
        }
        if (hide) {
            row.setTag(rowSizeTagKey(), RowSize.of(params));
            RowSize.collapse(params);
        } else {
            ((RowSize) saved).restore(params);
            row.setTag(rowSizeTagKey(), null);
        }
        row.setLayoutParams(params);
        row.setVisibility(hide ? View.GONE : View.VISIBLE);
    }

    public static void rebindLastRowWhenReady(View lastRow, Object adapter, int position) {
        if (!isActive() || position == rebindRequestedPosition) {
            return;
        }
        rebindRequestedPosition = position;
        lastRow.post(() -> rebindLastRow(adapter));
    }

    static boolean hides(String title, String store, String poster, String category, Double price, Integer temperature,
            Boolean expired, Boolean local, long threadType) {
        return rules.hides(new ListedThread(title, store, poster, category, price, temperature,
                Boolean.TRUE.equals(expired), Boolean.TRUE.equals(local), threadType == DISCUSSION_TYPE));
    }

    private static void rebindLastRow(Object adapter) {
    }

    private static int rowSizeTagKey() {
        return 0;
    }

    private static void reloadRules(SharedPreferences preferences, String key) {
        if (key != null && !key.startsWith(FilterRules.KEY_PREFIX)) {
            return;
        }
        rules = FilterRules.read(preferences);
        HiddenThreads hidden = hiddenThreads;
        if (hidden != null) {
            hidden.clear();
        }
    }

}
