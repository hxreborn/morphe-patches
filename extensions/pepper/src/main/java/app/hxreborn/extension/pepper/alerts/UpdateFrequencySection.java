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
package app.hxreborn.extension.pepper.alerts;

import java.util.Arrays;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

final class UpdateFrequencySection {

    private static final List<Integer> INTERVAL_HOURS = Arrays.asList(1, 3, 6, 12, 24);

    private static final String ROW_TITLE = "Check for new deals";

    private static final String DIALOG_TITLE = "Update frequency";

    private static final String CANCEL = "Cancel";

    private static final String ON_APP_LAUNCH = "on app launch";

    private static final String EVERY_HOUR = "every hour";

    private static final String EVERY_PREFIX = "every ";

    private static final String HOURS_SUFFIX = " hours";

    private static final String FOOTER_PREFIX = "Checks for new deals ";

    private final Activity activity;

    private final AlertsScreenStyle style;

    private final LocalAlertStore store;

    private final Runnable onFrequencyChanged;

    private TextView summary;

    UpdateFrequencySection(Activity activity, AlertsScreenStyle style, LocalAlertStore store,
            Runnable onFrequencyChanged) {
        this.activity = activity;
        this.style = style;
        this.store = store;
        this.onFrequencyChanged = onFrequencyChanged;
    }

    LinearLayout createRow() {
        this.summary = this.style.detail("");
        return this.style.selectRow(ROW_TITLE, this.summary, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showChoices();
            }
        });
    }

    void showSavedFrequency() {
        this.summary.setText(sentenceCase(savedFrequency()));
    }

    String footer() {
        return FOOTER_PREFIX + savedFrequency() + ".";
    }

    private void showChoices() {
        String[] labels = new String[INTERVAL_HOURS.size() + 1];
        labels[0] = sentenceCase(ON_APP_LAUNCH);
        for (int index = 0; index < INTERVAL_HOURS.size(); index++) {
            labels[index + 1] = sentenceCase(intervalLabel(INTERVAL_HOURS.get(index)));
        }
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(DIALOG_TITLE)
            .setSingleChoiceItems(labels, savedChoiceIndex(), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface choices, int which) {
                    saveChoice(which);
                    choices.dismiss();
                }
            })
            .setNegativeButton(CANCEL, null)
            .show();
        this.style.applyDialogStyle(dialog);
    }

    private void saveChoice(int index) {
        if (index == 0) {
            this.store.saveCheckOnAppLaunch();
        } else {
            this.store.saveCheckIntervalHours(INTERVAL_HOURS.get(index - 1));
        }
        AlertScheduler.ensureScheduled(this.activity);
        showSavedFrequency();
        this.onFrequencyChanged.run();
    }

    private int savedChoiceIndex() {
        if (this.store.checksOnAppLaunch()) {
            return 0;
        }
        int index = INTERVAL_HOURS.indexOf(this.store.checkIntervalHours());
        return (index < 0) ? -1 : index + 1;
    }

    private String savedFrequency() {
        return this.store.checksOnAppLaunch() ? ON_APP_LAUNCH : intervalLabel(this.store.checkIntervalHours());
    }

    private static String intervalLabel(int hours) {
        return (hours == 1) ? EVERY_HOUR : EVERY_PREFIX + hours + HOURS_SUFFIX;
    }

    private static String sentenceCase(String text) {
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

}
