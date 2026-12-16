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
package app.hxreborn.extension.outlook.navigation;

import java.util.List;

import android.widget.LinearLayout;

import app.hxreborn.extension.outlook.settings.AppliedPatches;
import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.shared.glass.FloatingBarSetting;
import app.hxreborn.extension.shared.glass.GlassSetting;
import app.hxreborn.extension.shared.glass.NavigationBarPage;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class FloatingBarRows {

    private static final String SWITCH_ICON = "hx_outlook_ic_navigation";

    private static final String PAGE_ICON = "hx_outlook_ic_tune";

    private FloatingBarRows() {
    }

    public static void add(PatchesMenuScreen screen, LinearLayout card, Runnable refresh) {
        screen.rows()
            .patchSwitchRow(card, SWITCH_ICON, AppliedPatches.name(AppliedPatches.FLOATING_NAVIGATION_BAR),
                    FloatingBarSetting.STYLED_SWITCH_DESCRIPTION, PatchSettings.floatingNavigationBar(),
                    screen.setting(PatchSettings.FLOATING_NAVIGATION_BAR, RestartPolicy.ON_LEAVE,
                            PatchSettings::floatingNavigationBar),
                    (enabled) -> {
                        PatchSettings.setFloatingNavigationBar(enabled);
                        refresh.run();
                    });
        if (PatchSettings.floatingNavigationBar()) {
            screen.rows()
                .pageRow(card, PAGE_ICON, NavigationBarPage.TITLE, NavigationBarPage.summary(screen.activity()),
                        () -> open(screen));
        }
    }

    private static void open(PatchesMenuScreen screen) {
        new NavigationBarPage.Builder(screen).style(screen.style())
            .rows(screen.rows())
            .preview(NavigationPreview.create(screen.activity(), screen.style()))
            .glassSettings(List.of(GlassSetting.values()))
            .open();
    }

}
