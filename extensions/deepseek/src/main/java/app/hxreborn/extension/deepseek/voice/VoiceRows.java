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
package app.hxreborn.extension.deepseek.voice;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class VoiceRows {

    private final PatchesMenuScreen menu;

    private final Activity activity;

    private final Runnable refresh;

    private VoiceRows(PatchesMenuScreen menu, Runnable refresh) {
        this.menu = menu;
        this.activity = menu.activity();
        this.refresh = refresh;
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        new VoiceRows(menu, refresh).addTo(card);
    }

    private void addTo(LinearLayout card) {
        boolean anyChosen = false;
        for (VoiceSetting setting : VoiceSetting.values()) {
            anyChosen |= setting.isOverridden();
            addRow(card, setting);
        }
        this.menu.rows().patchStates().report(AppliedPatches.name(AppliedPatches.VOICE_RECORDING_TIMING), anyChosen);
    }

    private void addRow(LinearLayout card, VoiceSetting setting) {
        RestartSetting restart = this.menu.setting(setting.preferenceKey, setting.policy, setting::saved);
        String title = MenuStrings.text(this.activity, setting.title.resource, setting.title.english);
        TextView value = this.menu.rows()
            .choiceRow(card, setting.iconName, title,
                    MenuStrings.text(this.activity, setting.description.resource, setting.description.english),
                    label(setting, setting.saved()), restart, (change) -> show(setting, title, change));
        this.menu.rows().showAsDefault(value, !setting.isOverridden());
    }

    private void show(VoiceSetting setting, String title, RestartSetting change) {
        int[] presets = setting.presets();
        String[] labels = new String[presets.length + 1];
        labels[0] = label(setting, VoiceSetting.APP_DEFAULT);
        int checked = 0;
        for (int index = 0; index < presets.length; index++) {
            labels[index + 1] = label(setting, presets[index]);
            if (presets[index] == setting.saved()) {
                checked = index + 1;
            }
        }
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.menu.style().dialogTheme()).setTitle(title)
            .setSingleChoiceItems(labels, checked, (shown, which) -> {
                shown.dismiss();
                choose(setting, (which == 0) ? VoiceSetting.APP_DEFAULT : presets[which - 1], change);
            })
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.menu.style());
    }

    private void choose(VoiceSetting setting, int value, RestartSetting change) {
        if (value == setting.saved()) {
            return;
        }
        int previous = setting.saved();
        if (!setting.save(value)) {
            setting.save(previous);
            Toast
                .makeText(this.activity,
                        MenuStrings.text(this.activity, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                        Toast.LENGTH_SHORT)
                .show();
            return;
        }
        this.refresh.run();
        change.changed();
    }

    private String label(VoiceSetting setting, int value) {
        if (value < 0) {
            return MenuStrings.text(this.activity, "hx_deepseek_voice_default", "App default");
        }
        if (setting.isOff(value)) {
            return MenuStrings.text(this.activity, "hx_deepseek_voice_off", "Off");
        }
        VoiceUnit unit = setting.unitFor(value);
        return MenuStrings.text(this.activity, unit.text.resource, unit.text.english, unit.amount(value));
    }

}
