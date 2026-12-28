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
package app.hxreborn.extension.outlook.actionbar;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.hxreborn.extension.outlook.settings.PatchSettings;

@SuppressWarnings("unused")
public final class TopActionBar {

    private TopActionBar() {
    }

    public static View moveToTop(View bottomBar) {
        if (!PatchSettings.moveActionButtonsToTop() || !(bottomBar.getParent() instanceof ViewGroup content)
                || !(content.getParent() instanceof LinearLayout column)) {
            return bottomBar;
        }
        View topBar = newActionBar(bottomBar.getContext());
        topBar.setId(topBarId());
        addAbove(column, content, topBar);
        followVisibility(content, bottomBar, topBar);
        return topBar;
    }

    static void addAbove(LinearLayout column, View content, View topBar) {
        column.addView(topBar, column.indexOfChild(content), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    static void followVisibility(View content, View bottomBar, View topBar) {
        content.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (topBar.getVisibility() != bottomBar.getVisibility()) {
                topBar.post(() -> topBar.setVisibility(bottomBar.getVisibility()));
            }
        });
    }

    private static View newActionBar(Context context) {
        return null;
    }

    private static int topBarId() {
        return 0;
    }

}
