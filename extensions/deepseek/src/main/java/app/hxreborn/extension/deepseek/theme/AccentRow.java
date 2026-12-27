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

import android.app.Activity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.deepseek.settings.ChoicePreview;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class AccentRow {

    private static final String ICON = "hx_deepseek_ic_palette";

    private AccentRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.name(AppliedPatches.CUSTOM_ACCENT_COLOR);
        AccentPreset saved = AccentPreset.saved();
        menu.rows().patchStates().report(name, !saved.isStock());
        RestartSetting setting = menu.setting(PatchSettings.ACCENT_COLOR, RestartPolicy.REQUIRED,
                () -> AccentPreset.saved().id());
        String title = MenuStrings.patchName(activity, name);
        ImageView swatch = ChoicePreview.create(activity, menu.style(), AccentSwatch.create(menu.style(), saved),
                AccentSwatch.ROW_DP);
        TextView value = menu.rows()
            .valueActionRow(card, ICON, title,
                    MenuStrings.patchDescription(activity, name,
                            AppliedPatches.description(AppliedPatches.CUSTOM_ACCENT_COLOR)),
                    swatch, () -> new AccentDialog(activity, menu.style()).show(title, () -> {
                        refresh.run();
                        setting.changed();
                    }));
        value.setText(label(activity, saved));
        value.setMinWidth(0);
        menu.rows().showAsDefault(value, saved.isStock());
    }

    static String label(Activity activity, AccentPreset preset) {
        return MenuStrings.text(activity, preset.labelResource(), preset.label());
    }

}
