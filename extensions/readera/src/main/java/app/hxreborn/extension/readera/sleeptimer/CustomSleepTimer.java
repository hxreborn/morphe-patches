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
package app.hxreborn.extension.readera.sleeptimer;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;
import android.view.View;
import android.widget.NumberPicker;

import app.hxreborn.extension.readera.PatchSettings;

@SuppressWarnings("unused")
public final class CustomSleepTimer {

    static final int MIN_MINUTES = 1;

    static final int MAX_MINUTES = 60;

    static final int DEFAULT_MINUTES = 20;

    private CustomSleepTimer() {
    }

    public static String customChoiceLabel(View row) {
        return row.getContext().getString(customChoiceLabelId());
    }

    public static void showMinutesPicker(View row) {
        Activity activity = activityOf(row.getContext());
        if (activity == null) {
            Log.w(PatchSettings.LOG_TAG, "Sleep timer row has no activity context");
            return;
        }
        NumberPicker picker = new NumberPicker(activity);
        picker.setMinValue(MIN_MINUTES);
        picker.setMaxValue(MAX_MINUTES);
        picker.setValue(initialMinutes(timerMinutes()));
        new AlertDialog.Builder(activity).setTitle(minutesPickerTitleId())
            .setView(picker)
            .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                picker.clearFocus();
                setTimerMinutes(picker.getValue());
                activity.onBackPressed();
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    static int initialMinutes(int savedMinutes) {
        return (savedMinutes >= MIN_MINUTES && savedMinutes <= MAX_MINUTES) ? savedMinutes : DEFAULT_MINUTES;
    }

    private static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    static int customChoiceLabelId() {
        return 0;
    }

    static int minutesPickerTitleId() {
        return 0;
    }

    static int timerMinutes() {
        return 0;
    }

    static void setTimerMinutes(int minutes) {
    }

}
