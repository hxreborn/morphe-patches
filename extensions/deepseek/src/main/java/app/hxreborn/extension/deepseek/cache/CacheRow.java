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
package app.hxreborn.extension.deepseek.cache;

import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class CacheRow {

    private static final String ICON = "hx_deepseek_ic_storage";

    private CacheRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.clearOldCachedImagesName();
        int days = CacheAge.saved();
        menu.rows().patchStates().report(name, days != CacheAge.OFF);
        RestartSetting setting = menu.setting(PatchSettings.CACHE_CLEANUP_DAYS, RestartPolicy.REQUIRED,
                CacheAge::saved);
        String title = MenuStrings.patchName(activity, name);
        menu.rows()
            .choiceRow(card, ICON, title,
                    MenuStrings.patchDescription(activity, name, AppliedPatches.clearOldCachedImagesDescription()),
                    label(activity, days), setting, (change) -> choose(menu, title, change, refresh));
    }

    private static void choose(PatchesMenuScreen menu, String title, RestartSetting setting, Runnable refresh) {
        Activity activity = menu.activity();
        List<Integer> choices = CacheAge.CHOICES;
        String[] labels = new String[choices.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = label(activity, choices.get(index));
        }
        AlertDialog dialog = new AlertDialog.Builder(activity, menu.style().dialogTheme()).setTitle(title)
            .setSingleChoiceItems(labels, choices.indexOf(CacheAge.saved()), (picker, which) -> {
                picker.dismiss();
                save(activity, choices.get(which), setting, refresh);
            })
            .setNegativeButton(MenuStrings.text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, menu.style());
    }

    private static void save(Activity activity, int days, RestartSetting setting, Runnable refresh) {
        if (!CacheAge.save(days)) {
            Toast
                .makeText(activity,
                        MenuStrings.text(activity, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                        Toast.LENGTH_SHORT)
                .show();
            return;
        }
        refresh.run();
        setting.changed();
    }

    private static String label(Activity activity, int days) {
        if (days == CacheAge.OFF) {
            return MenuStrings.text(activity, "hx_deepseek_cache_off", "Off");
        }
        return MenuStrings.text(activity, "hx_deepseek_cache_days", "%1$d days", days);
    }

}
