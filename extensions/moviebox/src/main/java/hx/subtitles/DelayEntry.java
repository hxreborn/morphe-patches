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
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import hx.util.Logs;

final class DelayEntry {

    private static final String LABEL = "Pick the line you hear";

    private static final int HEIGHT_DP = 48;

    private final Activity activity;

    private final View panel;

    private final SubtitleSyncConfig config;

    private final int delayId;

    private TextView entry;

    DelayEntry(Activity activity, View panel, SubtitleSyncConfig config, int delayId) {
        this.activity = activity;
        this.panel = panel;
        this.config = config;
        this.delayId = delayId;
    }

    void place(View subtitleView) {
        View delay = this.panel.findViewById(this.delayId);
        if (delay == null || !(delay.getParent() instanceof ViewGroup)) {
            return;
        }
        View input = delay.findViewById(this.config.delayInputId);
        if (!(input instanceof TextView)) {
            return;
        }
        ViewGroup column = (ViewGroup) delay.getParent();
        if (this.entry == null || this.entry.getParent() != column) {
            this.entry = newEntry((TextView) input);
            column.addView(this.entry, column.indexOfChild(delay) + 1,
                    new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(HEIGHT_DP)));
        }
        SubtitleTrack track = (delay.getVisibility() == View.VISIBLE) ? trackOf(subtitleView) : null;
        this.entry.setVisibility((track != null) ? View.VISIBLE : View.GONE);
        this.entry.setOnClickListener((view) -> pickLine(track, (TextView) input));
    }

    private TextView newEntry(TextView input) {
        TextView entry = new TextView(this.activity);
        entry.setText(LABEL);
        entry.setTextSize(TypedValue.COMPLEX_UNIT_PX, input.getTextSize());
        entry.setTypeface(input.getTypeface());
        entry.setTextColor(input.getTextColors());
        entry.setGravity(Gravity.CENTER);
        return entry;
    }

    private SubtitleTrack trackOf(View subtitleView) {
        if (subtitleView == null) {
            return null;
        }
        try {
            return SubtitleTrack.of(subtitleView, this.config);
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "subtitle lines not read", ex);
            return null;
        }
    }

    private void pickLine(SubtitleTrack track, TextView input) {
        try {
            new LinePicker(this.activity, track, input).show();
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "subtitle lines not shown", ex);
        }
    }

    private int dp(int value) {
        return Math.round(value * this.activity.getResources().getDisplayMetrics().density);
    }

}
