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
package app.hxreborn.extension.deepseek.localapi.settings;

import android.app.Activity;
import android.widget.LinearLayout;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PageRoutes;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;

@SuppressWarnings("unused")
public final class LocalApiRow {

    static final String ICON = "hx_deepseek_ic_local_api";

    static final String ROUTE = "local_api";

    private LocalApiRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu) {
        Activity activity = menu.activity();
        SettingValue switchedOn = new LocalApiSettings()::isSwitchedOn;
        String name = AppliedPatches.name(AppliedPatches.LOCAL_API);
        menu.rows()
            .patchStates()
            .trackSwitch(name, menu.setting(PatchSettings.LOCAL_API, RestartPolicy.LIVE, switchedOn));
        LinearLayout row = menu.rows()
            .patchPageRow(card, PatchSettings.LOCAL_API, ICON, name, MenuStrings.patchName(activity, name),
                    MenuStrings.patchDescription(activity, name, AppliedPatches.description(AppliedPatches.LOCAL_API)),
                    () -> openPage(menu));
        PageRoutes.opener(row, ROUTE);
    }

    public static void openPage(PatchesMenuScreen menu) {
        new LocalApiPage(menu, new LocalApiSettings()).open();
    }

    public static void applySettings() {
        LocalApiControls.get().apply();
    }

}
