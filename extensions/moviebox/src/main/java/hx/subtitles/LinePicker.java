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
import android.app.AlertDialog;
import android.util.Log;
import android.widget.TextView;
import hx.util.Logs;

final class LinePicker {

    private static final String TITLE = "Tap the line you hear now";

    private static final int LINES_ABOVE = 2;

    private final Activity activity;

    private final SubtitleTrack track;

    private final TextView delayInput;

    LinePicker(Activity activity, SubtitleTrack track, TextView delayInput) {
        this.activity = activity;
        this.track = track;
        this.delayInput = delayInput;
    }

    void show() throws ReflectiveOperationException {
        SubtitleLines lines = this.track.lines();
        int current = lines.indexAt(this.track.positionMs() + this.track.delayMs());
        AlertDialog dialog = new AlertDialog.Builder(this.activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle(TITLE)
            .setItems(lines.labels(), (picker, index) -> showNow(lines, index))
            .create();
        dialog.show();
        dialog.getListView().setSelection(Math.max(0, current - LINES_ABOVE));
    }

    private void showNow(SubtitleLines lines, int index) {
        try {
            long position = this.track.positionMs();
            long delay = lines.delayFor(index, position);
            this.delayInput.setText(SubtitleLines.delayText(delay));
            Log.i(Logs.TAG, "subtitle delay set to " + delay + " ms at " + position + " ms");
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "subtitle delay not set", ex);
        }
    }

}
