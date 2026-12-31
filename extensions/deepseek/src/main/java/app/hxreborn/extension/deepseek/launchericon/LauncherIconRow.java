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
package app.hxreborn.extension.deepseek.launchericon;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.deepseek.settings.ChoiceListAdapter;
import app.hxreborn.extension.deepseek.settings.ChoiceOption;
import app.hxreborn.extension.deepseek.settings.ChoicePreview;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class LauncherIconRow {

    private static final String ICON = "hx_deepseek_ic_apps";

    private static final int ROW_PREVIEW_DP = 28;

    private static final int CHOICE_PREVIEW_DP = 40;

    private LauncherIconRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.name(AppliedPatches.CHOOSE_LAUNCHER_ICON);
        LauncherIcon current = LauncherIcons.current(activity);
        menu.rows().patchStates().report(name, current != LauncherIcon.DEFAULT);
        RestartSetting setting = menu.setting(LauncherIcons.SETTING_KEY, RestartPolicy.LIVE,
                () -> LauncherIcons.current(activity).name());
        String title = MenuStrings.patchName(activity, name);
        ImageView preview = ChoicePreview.create(activity, menu.style(), LauncherIcons.preview(activity, current),
                ROW_PREVIEW_DP);
        TextView value = menu.rows()
            .valueActionRow(card, setting.key(), ICON, title,
                    MenuStrings.patchDescription(activity, name,
                            AppliedPatches.description(AppliedPatches.CHOOSE_LAUNCHER_ICON)),
                    preview, () -> choose(menu, title, () -> {
                        refresh.run();
                        setting.changed();
                    }));
        value.setText(label(activity, current));
        menu.rows().showAsDefault(value, current == LauncherIcon.DEFAULT);
    }

    private static void choose(PatchesMenuScreen menu, String title, Runnable onSelected) {
        Activity activity = menu.activity();
        LauncherIcon[] icons = LauncherIcon.values();
        LauncherIcon current = LauncherIcons.current(activity);
        AlertDialog dialog = new AlertDialog.Builder(activity, menu.style().dialogTheme()).setTitle(title)
            .setAdapter(
                    new ChoiceListAdapter(activity, menu.style(), options(activity, icons, current), CHOICE_PREVIEW_DP),
                    (shown, which) -> {
                        shown.dismiss();
                        apply(activity, icons[which], current, onSelected);
                    })
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, menu.style());
    }

    private static List<ChoiceOption> options(Activity activity, LauncherIcon[] icons, LauncherIcon current) {
        List<ChoiceOption> options = new ArrayList<>();
        for (LauncherIcon icon : icons) {
            options
                .add(new ChoiceOption(label(activity, icon), LauncherIcons.preview(activity, icon), icon == current));
        }
        return options;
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

    static String label(Activity activity, LauncherIcon icon) {
        return MenuStrings.text(activity, icon.labelKey, icon.fallbackLabel);
    }

}
