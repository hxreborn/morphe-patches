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
import android.widget.LinearLayout;
import android.widget.TextView;
import hx.util.Logs;

final class SubtitleFileEntry {

    private static final String LABEL = "Open .srt file";

    private static final int HEIGHT_DP = 40;

    private static final int GAP_DP = 8;

    private final Activity activity;

    private final View panel;

    private final SubtitleFileConfig config;

    private TextView listEntry;

    private TextView emptyListEntry;

    SubtitleFileEntry(Activity activity, View panel, SubtitleFileConfig config) {
        this.activity = activity;
        this.panel = panel;
        this.config = config;
    }

    void place() {
        placeBelowList();
        placeBelowEmptyList();
    }

    private void placeBelowList() {
        View label = this.panel.findViewById(this.config.listFooterId);
        if (!(label instanceof TextView) || !(label.getParent() instanceof View)) {
            return;
        }
        View footer = (View) label.getParent();
        if (!(footer.getParent() instanceof LinearLayout)) {
            return;
        }
        LinearLayout footers = (LinearLayout) footer.getParent();
        if (this.listEntry == null || this.listEntry.getParent() != footers) {
            this.listEntry = newEntry((TextView) label);
            this.listEntry.setGravity(Gravity.CENTER_VERTICAL);
            ViewGroup.MarginLayoutParams rowParams = (ViewGroup.MarginLayoutParams) label.getLayoutParams();
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(HEIGHT_DP));
            params.topMargin = -rowParams.bottomMargin;
            params.bottomMargin = rowParams.bottomMargin;
            this.listEntry.setPaddingRelative(rowParams.getMarginStart(), 0, 0, 0);
            footers.addView(this.listEntry, footers.indexOfChild(footer) + 1, params);
        }
        this.listEntry.setTextColor(((TextView) label).getTextColors());
    }

    private void placeBelowEmptyList() {
        View container = this.panel.findViewById(this.config.emptyListContainerId);
        View button = (container != null) ? container.findViewById(this.config.emptyListButtonId) : null;
        if (!(button instanceof TextView) || button.getHeight() == 0) {
            return;
        }
        ViewGroup page = (ViewGroup) button.getParent();
        if (this.emptyListEntry == null || this.emptyListEntry.getParent() != page) {
            this.emptyListEntry = newEntry((TextView) button);
            this.emptyListEntry.setGravity(Gravity.CENTER);
            page.addView(this.emptyListEntry, ViewGroup.LayoutParams.MATCH_PARENT, dp(HEIGHT_DP));
        }
        View option = page.findViewById(this.config.emptyListOptionId);
        boolean optionShown = option != null && option.getVisibility() == View.VISIBLE;
        this.emptyListEntry.setTranslationY(optionShown ? option.getBottom() : button.getBottom() + dp(GAP_DP));
    }

    private TextView newEntry(TextView template) {
        TextView entry = new TextView(this.activity);
        entry.setText(LABEL);
        entry.setTextSize(TypedValue.COMPLEX_UNIT_PX, template.getTextSize());
        entry.setTypeface(template.getTypeface());
        entry.setTextColor(template.getTextColors());
        entry.setOnClickListener((view) -> pickFile());
        return entry;
    }

    private void pickFile() {
        try {
            SubtitleFilePicker.open(this.activity,
                    PlayedVideo.ofPanel(this.panel.findViewById(this.config.panelId), this.config.fragmentTagId));
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "subtitle file picker not opened", ex);
        }
    }

    private int dp(int value) {
        return Math.round(value * this.activity.getResources().getDisplayMetrics().density);
    }

}
