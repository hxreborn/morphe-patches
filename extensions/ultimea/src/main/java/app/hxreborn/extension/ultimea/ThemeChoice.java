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
package app.hxreborn.extension.ultimea;

import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

final class ThemeChoice {

    private static final int DARK = 1;

    private static final int AMOLED = 2;

    private static final CharSequence[] CHOICES = { "Dark", "AMOLED" };

    private final PatchesSettingsActivity activity;

    private final SettingsRows rows;

    ThemeChoice(PatchesSettingsActivity activity) {
        this.activity = activity;
        this.rows = new SettingsRows(activity, new SettingsStyle(activity));
    }

    void addTo(LinearLayout card) {
        int mode = ThemeSettings.getMode(this.activity);
        this.rows.choiceRow(
                card, "hx_ultimea_ic_patches", "Theme", (mode == AMOLED) ? "AMOLED" : "Dark", this.activity
                    .setting(ThemeSettings.MODE, RestartPolicy.REQUIRED, () -> ThemeSettings.getMode(this.activity)),
                this::show);
    }

    private void show(RestartSetting change) {
        new AlertDialog.Builder(this.activity, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle("Theme")
            .setSingleChoiceItems(CHOICES, ThemeSettings.getMode(this.activity) - DARK, (dialog, which) -> {
                int mode = which + DARK;
                dialog.dismiss();
                if (mode == ThemeSettings.getMode(this.activity)) {
                    return;
                }
                if (ThemeSettings.setMode(this.activity, mode)) {
                    this.activity.refreshSettings();
                    change.changed();
                } else {
                    Toast.makeText(this.activity, "Could not save theme", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

}
