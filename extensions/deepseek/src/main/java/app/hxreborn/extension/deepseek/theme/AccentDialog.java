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
package app.hxreborn.extension.deepseek.theme;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Build;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.ChoiceListAdapter;
import app.hxreborn.extension.deepseek.settings.ChoiceOption;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class AccentDialog {

    private final Activity activity;

    private final SettingsStyle style;

    AccentDialog(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.style = style;
    }

    void show(String title, Runnable onSaved) {
        List<AccentPreset> presets = AccentPreset.available(Build.VERSION.SDK_INT);
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setAdapter(new ChoiceListAdapter(this.activity, this.style, options(presets), AccentSwatch.CHOICE_DP),
                    (picker, which) -> {
                        picker.dismiss();
                        save(presets.get(which), onSaved);
                    })
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
    }

    private List<ChoiceOption> options(List<AccentPreset> presets) {
        AccentPreset saved = AccentPreset.saved();
        List<ChoiceOption> options = new ArrayList<>();
        for (AccentPreset preset : presets) {
            options.add(new ChoiceOption(AccentRow.label(this.activity, preset),
                    AccentSwatch.create(this.style, preset), preset == saved));
        }
        return options;
    }

    private void save(AccentPreset preset, Runnable onSaved) {
        String previous = PatchSettings.text(PatchSettings.ACCENT_COLOR);
        if (!PatchSettings.setText(PatchSettings.ACCENT_COLOR, preset.id())) {
            PatchSettings.setText(PatchSettings.ACCENT_COLOR, previous);
            Toast
                .makeText(this.activity,
                        MenuStrings.text(this.activity, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                        Toast.LENGTH_SHORT)
                .show();
            return;
        }
        onSaved.run();
    }

}
