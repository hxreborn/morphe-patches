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
package app.hxreborn.extension.ultimea.theme;

import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.ultimea.settings.PatchesSettingsActivity;

final class ThemeChoice {

    private static final int DARK = 1;

    private static final int AMOLED = 2;

    private static final CharSequence[] CHOICES = { "Dark", "AMOLED" };

    private final PatchesSettingsActivity activity;

    ThemeChoice(PatchesSettingsActivity activity) {
        this.activity = activity;
    }

    void addTo(LinearLayout card) {
        int mode = ThemeSettings.getMode(this.activity);
        this.activity.rows()
            .choiceRow(card, "hx_ultimea_ic_theme", "Theme", null, (mode == AMOLED) ? "AMOLED" : "Dark", this.activity
                .setting(ThemeSettings.MODE, RestartPolicy.REQUIRED, () -> ThemeSettings.getMode(this.activity)),
                    this::show);
    }

    private void show(RestartSetting change) {
        this.activity
            .showMenuDialog(new AlertDialog.Builder(this.activity, this.activity.dialogTheme()).setTitle("Theme")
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
                .setNegativeButton("Cancel", null));
    }

}
