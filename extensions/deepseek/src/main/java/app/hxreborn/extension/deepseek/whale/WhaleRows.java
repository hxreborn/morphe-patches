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
package app.hxreborn.extension.deepseek.whale;

import android.app.Activity;
import android.widget.LinearLayout;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.deepseek.settings.SpeedChoiceDialog;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class WhaleRows {

    private static final String SPIN_ICON = "hx_deepseek_ic_whale_spin";

    private static final String SPEED_ICON = "hx_deepseek_ic_speed";

    private WhaleRows() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.spinHomeWhaleName();
        String key = PatchSettings.SPIN_HOME_WHALE;
        menu.rows()
            .savedPatchSwitchRow(card, SPIN_ICON, name,
                    MenuStrings.patchDescription(activity, name, AppliedPatches.spinHomeWhaleDescription()),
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
        menu.rows()
            .choiceRow(card, SPEED_ICON, title,
                    MenuStrings.text(activity, "hx_deepseek_whale_speed_description", "Time for one full turn"),
                    label(activity, WhaleSpeed.saved()), speed,
                    (setting) -> dialog.show(title, labels, WhaleSpeed.saved().ordinal(),
                            (index) -> WhaleSpeed.save(speeds[index]), () -> {
                                refresh.run();
                                setting.changed();
                            }));
    }

    private static String label(Activity activity, WhaleSpeed speed) {
        return MenuStrings.text(activity, "hx_deepseek_whale_speed_" + speed.key(), speed.label());
    }

}
