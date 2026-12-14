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
package app.hxreborn.extension.deepseek.textwave;

import android.app.Activity;
import android.widget.LinearLayout;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.SpeedChoiceDialog;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class WaveRows {

    private static final String ICON = "hx_deepseek_ic_speed";

    private static final String TITLE = "Wave speed";

    private static final String DESCRIPTION = "Sets how fast the band moves";

    private WaveRows() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        RestartSetting setting = menu.setting(PatchSettings.TEXT_WAVE_SPEED, RestartPolicy.LIVE,
                () -> WaveSpeed.saved().key());
        String title = MenuStrings.text(activity, "hx_deepseek_wave_speed", TITLE);
        menu.rows()
            .choiceRow(card, ICON, title, MenuStrings.text(activity, "hx_deepseek_wave_speed_description", DESCRIPTION),
                    WaveSpeed.saved().label(activity), setting,
                    (change) -> chooseSpeed(activity, menu, title, () -> {
                        refresh.run();
                        change.changed();
                    }));
    }

    private static void chooseSpeed(Activity activity, PatchesMenuScreen menu, String title, Runnable onSaved) {
        WaveSpeed[] speeds = WaveSpeed.values();
        String[] labels = new String[speeds.length];
        for (int index = 0; index < speeds.length; index++) {
            labels[index] = speeds[index].label(activity);
        }
        new SpeedChoiceDialog(activity, menu.style()).show(title, labels, WaveSpeed.saved().ordinal(),
                (index) -> speeds[index].save(), onSaved);
    }

}
