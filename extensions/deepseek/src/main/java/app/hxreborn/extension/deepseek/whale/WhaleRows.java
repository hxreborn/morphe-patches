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
package app.hxreborn.extension.deepseek.whale;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.deepseek.settings.SpeedChoiceDialog;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

@SuppressWarnings("unused")
public final class WhaleRows {

    private static final String SPIN_ICON = "hx_deepseek_ic_whale_spin";

    private static final String SPEED_ICON = "hx_deepseek_ic_speed";

    private WhaleRows() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.name(AppliedPatches.SPIN_HOME_WHALE);
        String key = PatchSettings.SPIN_HOME_WHALE;
        View spin = menu.rows()
            .savedPatchSwitchRow(card, SPIN_ICON, name,
                    MenuStrings.patchDescription(activity, name,
                            AppliedPatches.description(AppliedPatches.SPIN_HOME_WHALE)),
                    PatchSettings.isEnabled(key),
                    menu.setting(key, RestartPolicy.REQUIRED, () -> PatchSettings.isEnabled(key)),
                    (enabled) -> PatchSettings.setEnabled(key, enabled));
        SpeedChoiceDialog dialog = new SpeedChoiceDialog(activity, menu.style());
        WhaleSpeed[] speeds = WhaleSpeed.values();
        String[] labels = new String[speeds.length];
        for (int index = 0; index < speeds.length; index++) {
            labels[index] = label(activity, speeds[index]);
        }
        String title = MenuStrings.text(activity, "hx_deepseek_whale_speed_title", "Whale spin speed");
        RestartSetting speed = menu.setting(PatchSettings.WHALE_SPIN_SPEED, RestartPolicy.REQUIRED,
                () -> WhaleSpeed.saved().key());
        TextView value = menu.rows()
            .choiceRow(card, SPEED_ICON, title,
                    MenuStrings.text(activity, "hx_deepseek_whale_speed_description", "Time for one full turn"),
                    label(activity, WhaleSpeed.saved()), speed, (setting) -> dialog.show(title, labels,
                            WhaleSpeed.saved().ordinal(), (index) -> WhaleSpeed.save(speeds[index]), () -> {
                                refresh.run();
                                setting.changed();
                            }));
        menu.rows().showAsDefault(value, WhaleSpeed.saved() == WhaleSpeed.DEFAULT);
        menu.rows().requires(SettingsRows.lastRow(card), spin);
    }

    private static String label(Activity activity, WhaleSpeed speed) {
        return MenuStrings.text(activity, "hx_deepseek_whale_speed_" + speed.key(), speed.label());
    }

}
