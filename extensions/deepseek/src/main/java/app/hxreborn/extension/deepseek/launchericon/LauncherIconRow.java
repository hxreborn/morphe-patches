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
package app.hxreborn.extension.deepseek.launchericon;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class LauncherIconRow {

    private static final String ICON = "hx_deepseek_ic_apps";

    private LauncherIconRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.chooseLauncherIconName();
        LauncherIcon current = LauncherIcons.current(activity);
        menu.rows().patchStates().report(name, current != LauncherIcon.DEFAULT);
        RestartSetting setting = menu.setting(LauncherIcons.SETTING_KEY, RestartPolicy.LIVE,
                () -> LauncherIcons.current(activity).name());
        String title = MenuStrings.patchName(activity, name);
        menu.rows()
            .choiceRow(card, ICON, title,
                    MenuStrings.patchDescription(activity, name, AppliedPatches.chooseLauncherIconDescription()),
                    label(activity, current), setting, (change) -> choose(menu, title, () -> {
                        refresh.run();
                        change.changed();
                    }));
    }

    private static void choose(PatchesMenuScreen menu, String title, Runnable onSelected) {
        Activity activity = menu.activity();
        LauncherIcon[] icons = LauncherIcon.values();
        LauncherIcon current = LauncherIcons.current(activity);
        String[] labels = new String[icons.length];
        for (int index = 0; index < icons.length; index++) {
            labels[index] = label(activity, icons[index]);
        }
        AlertDialog dialog = new AlertDialog.Builder(activity, menu.style().dialogTheme()).setTitle(title)
            .setSingleChoiceItems(labels, current.ordinal(), (shown, which) -> {
                shown.dismiss();
                apply(activity, icons[which], current, onSelected);
            })
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, menu.style());
    }

    private static void apply(Activity activity, LauncherIcon chosen, LauncherIcon current, Runnable onSelected) {
        if (chosen == current) {
            return;
        }
        if (!LauncherIcons.select(activity, chosen)) {
            Toast
                .makeText(activity,
                        MenuStrings.text(activity, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                        Toast.LENGTH_SHORT)
                .show();
        }
        onSelected.run();
    }

    private static String label(Activity activity, LauncherIcon icon) {
        return MenuStrings.text(activity, icon.labelKey, icon.fallbackLabel);
    }

}
