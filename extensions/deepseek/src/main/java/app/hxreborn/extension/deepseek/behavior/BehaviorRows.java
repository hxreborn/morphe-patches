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
package app.hxreborn.extension.deepseek.behavior;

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
public final class BehaviorRows {

    private final PatchesMenuScreen menu;

    private final Activity activity;

    private final Runnable refresh;

    private BehaviorRows(PatchesMenuScreen menu, Runnable refresh) {
        this.menu = menu;
        this.activity = menu.activity();
        this.refresh = refresh;
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        new BehaviorRows(menu, refresh).addTo(card);
    }

    private void addTo(LinearLayout card) {
        boolean anyChosen = false;
        for (BehaviorSetting setting : BehaviorSetting.values()) {
            anyChosen |= setting.isOverridden();
            addRow(card, setting);
        }
        this.menu.rows().patchStates().report(AppliedPatches.name(AppliedPatches.CHAT_BEHAVIOR_OPTIONS), anyChosen);
    }

    private void addRow(LinearLayout card, BehaviorSetting setting) {
        RestartSetting restart = this.menu.setting(setting.preferenceKey, setting.policy, setting::saved);
        String title = MenuStrings.text(this.activity, setting.titleResource, setting.titleEnglish);
        TextView value = this.menu.rows()
            .choiceRow(card, setting.iconName, title,
                    MenuStrings.text(this.activity, setting.descriptionResource, setting.descriptionEnglish),
                    label(setting, setting.saved()), restart, (change) -> show(setting, title, change));
        this.menu.rows().showAsDefault(value, !setting.isOverridden());
    }

    private void show(BehaviorSetting setting, String title, RestartSetting change) {
        String[] labels = new String[setting.choiceCount() + 1];
        labels[0] = label(setting, BehaviorSetting.APP_DEFAULT);
        for (int index = 0; index < setting.choiceCount(); index++) {
            labels[index + 1] = label(setting, index);
        }
        AlertDialog dialog = new AlertDialog.Builder(this.activity, this.menu.style().dialogTheme()).setTitle(title)
            .setSingleChoiceItems(labels, setting.saved() + 1, (shown, which) -> {
                shown.dismiss();
                choose(setting, which - 1, change);
            })
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.menu.style());
    }

    private void choose(BehaviorSetting setting, int index, RestartSetting change) {
        if (index == setting.saved()) {
            return;
        }
        int previous = setting.saved();
        if (!setting.save(index)) {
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

    private String label(BehaviorSetting setting, int index) {
        if (index == BehaviorSetting.APP_DEFAULT) {
            return MenuStrings.text(this.activity, "hx_deepseek_behavior_default", "App default");
        }
        BehaviorChoice choice = setting.choiceAt(index);
        return MenuStrings.text(this.activity, choice.labelResource, choice.labelEnglish);
    }

}
