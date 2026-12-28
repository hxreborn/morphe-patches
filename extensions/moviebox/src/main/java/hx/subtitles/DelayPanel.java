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
package hx.subtitles;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import hx.util.Logs;

final class DelayPanel {

    private final Activity activity;

    private final SubtitleSyncConfig config;

    private final View panel;

    private final DelayEntry first;

    private final DelayEntry second;

    DelayPanel(Activity activity, SubtitleSyncConfig config, View panel) {
        this.activity = activity;
        this.config = config;
        this.panel = panel;
        this.first = new DelayEntry(activity, panel, config, config.firstDelayId);
        this.second = new DelayEntry(activity, panel, config, config.secondDelayId);
    }

    void place() {
        if (this.panel.findViewById(this.config.firstDelayId) == null) {
            return;
        }
        View player = this.activity.getWindow().getDecorView();
        View firstSubtitle = shownSubtitle(player, this.config.firstSubtitleId);
        View secondSubtitle = shownSubtitle(player, this.config.secondSubtitleId);
        this.first.place((firstSubtitle != null) ? firstSubtitle : secondSubtitle);
        this.second.place(secondSubtitle);
    }

    private View shownSubtitle(View view, int id) {
        if (view.getId() == id) {
            return isTurnedOff(view) ? null : view;
        }
        if (!(view instanceof ViewGroup) || view.getVisibility() != View.VISIBLE) {
            return null;
        }
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = shownSubtitle(group.getChildAt(i), id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private boolean isTurnedOff(View subtitleView) {
        try {
            return SubtitleTrack.isTurnedOff(subtitleView, this.config);
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "subtitle state not read", ex);
            return true;
        }
    }

}
