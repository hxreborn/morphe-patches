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
package app.hxreborn.extension.quitzilla.reset;

import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.preference.PreferenceManager;
import android.view.View;
import android.view.ViewGroup;

@SuppressWarnings("unused")
public final class QuickReset {

    private static final String RESET_PAYWALL_SHOWN_KEY = "lastResetPaywallShown";

    private static boolean holding;

    private static PendingReset pendingReset;

    private QuickReset() {
    }

    public static void resetOnHold(View button) {
        button.setOnLongClickListener((held) -> {
            holding = true;
            try {
                return held.performClick();
            } finally {
                holding = false;
            }
        });
    }

    public static boolean saveOnHold(Context context, DiaryEntry entry, Habit habit) {
        if (!holding) {
            return false;
        }
        final SharedPreferences preferences = preferences(context);
        pendingReset = new PendingReset(entry, habit, preferences);
        markResetPaywallShown(preferences);
        save(entry, habit);
        return true;
    }

    public static void offerUndo(View page, List<?> entries) {
        if (pendingReset == null || !page.isAttachedToWindow()) {
            return;
        }
        final DiaryEntry saved = pendingReset.findSaved(entries);
        if (saved == null) {
            return;
        }
        final PendingReset reset = pendingReset;
        pendingReset = null;
        showUndoBar(page, undoLabel(page.getResources()), (button) -> {
            delete(saved);
            reset.restoreCelebratedGoal(preferences(button.getContext()));
        });
    }

    public static void raiseAbovePageEnd(View bar, View page) {
        final View content = page.getRootView().findViewById(android.R.id.content);
        final int belowPage = bottomInWindow(content) - bottomInWindow(page);
        final int systemBar = content.getRootWindowInsets().getSystemWindowInsetBottom();
        final ViewGroup.MarginLayoutParams layout = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        layout.bottomMargin += Math.max(0, belowPage - systemBar);
        bar.setLayoutParams(layout);
    }

    private static int bottomInWindow(View view) {
        final int[] location = new int[2];
        view.getLocationInWindow(location);
        return location[1] + view.getHeight();
    }

    private static void markResetPaywallShown(SharedPreferences preferences) {
        preferences.edit().putLong(RESET_PAYWALL_SHOWN_KEY, System.currentTimeMillis()).apply();
    }

    private static CharSequence undoLabel(Resources resources) {
        final int label = resources.getIdentifier("undo", "string", "android");
        return (label != 0) ? resources.getText(label) : "Undo";
    }

    private static SharedPreferences preferences(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    private static void save(DiaryEntry entry, Habit habit) {
    }

    private static void delete(DiaryEntry entry) {
    }

    private static void showUndoBar(View page, CharSequence undoLabel, View.OnClickListener undo) {
    }

}
