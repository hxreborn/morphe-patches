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
package app.hxreborn.extension.aliexpress.navigation;

import java.util.List;

import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.glass.GlassSetting;
import app.hxreborn.extension.shared.glass.NavigationBarPage;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;

@SuppressWarnings("unused")
public final class NavigationBarMenu {

    private static final String PAGE_ICON = "hx_aliexpress_ic_tune";

    private NavigationBarMenu() {
    }

    public static void addRow(PatchesMenuScreen menu, LinearLayout card, View floatingBarSwitch) {
        NavigationBarPage.addRow(menu, card, floatingBarSwitch, PAGE_ICON, List.of(GlassSetting.values()),
                () -> open(menu));
    }

    private static void open(PatchesMenuScreen menu) {
        new NavigationBarPage.Builder(menu).style(menu.style())
            .rows(menu.rows())
            .preview(NavigationBarPreview.create(menu.activity()))
            .glassSettings(List.of(GlassSetting.values()))
            .open();
    }

}
