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
package app.hxreborn.extension.deepseek.bubble;

import android.app.Activity;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class BubbleColorRow {

    private static final String ICON = "hx_deepseek_ic_bubble_color";

    private BubbleColorRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.customUserMessageColorName();
        String light = UserBubbleColor.savedLight();
        String dark = UserBubbleColor.savedDark();
        menu.rows().patchStates().report(name, !light.isEmpty() || !dark.isEmpty());
        RestartSetting setting = menu.setting(PatchSettings.USER_BUBBLE_COLOR_LIGHT, RestartPolicy.REQUIRED,
                () -> UserBubbleColor.savedLight() + "," + UserBubbleColor.savedDark());
        String title = MenuStrings.patchName(activity, name);
        TextView value = menu.rows()
            .valueActionRow(card, ICON, title,
                    MenuStrings.patchDescription(activity, name, AppliedPatches.customUserMessageColorDescription()),
                    () -> new BubbleColorDialog(activity, menu.style()).show(title, () -> {
                        refresh.run();
                        setting.changed();
                    }));
        String summary = UserBubbleColor.summary(light, dark,
                MenuStrings.text(activity, "hx_deepseek_bubble_light", "Light"),
                MenuStrings.text(activity, "hx_deepseek_bubble_dark", "Dark"));
        String unset = MenuStrings.text(activity, "hx_deepseek_bubble_default", "Default");
        value.setText(summary.isEmpty() ? unset : summary);
        value.setSingleLine(true);
        value.setEllipsize(TextUtils.TruncateAt.END);
    }

}
