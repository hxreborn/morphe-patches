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
package app.hxreborn.extension.pepper.navigation;

import java.util.List;

import android.app.Activity;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.glass.FloatingBarSetting;
import app.hxreborn.extension.shared.glass.NavigationBarPage;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressWarnings("unused")
public final class NavigationBarSection {

    private static final String SWITCH_ICON = "hx_pepper_ic_bottom_navigation";

    private static final String PAGE_ICON = "hx_pepper_ic_tune";

    private static final String SWITCH_TITLE = "Floating navigation bar";

    private final Activity activity;

    private final PatchesSettingsDialogBase menu;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private NavigationBarSection(PatchesSettingsDialogBase menu) {
        this.activity = menu.activity();
        this.menu = menu;
        this.style = menu.style();
        this.rows = menu.rows();
    }

    public static void addTo(ViewGroup card, PatchesSettingsDialogBase menu) {
        if (card instanceof LinearLayout section) {
            new NavigationBarSection(menu).addRows(section);
        }
    }

    private void addRows(LinearLayout card) {
        LinearLayout floatingBar = this.rows.patchSwitchRow(card, SWITCH_ICON, SWITCH_TITLE,
                FloatingBarSetting.STYLED_SWITCH_DESCRIPTION, FloatingNavigationBar.isEnabledInSettings(this.activity),
                this.menu.setting(FloatingNavigationBar.ENABLED_KEY, RestartPolicy.ON_LEAVE,
                        () -> FloatingNavigationBar.isEnabledInSettings(this.activity)),
                (checked) -> FloatingNavigationBar.setEnabledInSettings(this.activity, checked));
        NavigationBarPage.addRow(this.menu, card, floatingBar, PAGE_ICON, List.of(NavigationBarSetting.values()),
                this::openNavigationBar);
    }

    private void openNavigationBar() {
        new NavigationBarPage.Builder(this.menu).style(this.style)
            .rows(this.rows)
            .preview(NavigationBarPreview.create(this.activity))
            .glassSettings(List.of(NavigationBarSetting.values()))
            .open();
    }

}
