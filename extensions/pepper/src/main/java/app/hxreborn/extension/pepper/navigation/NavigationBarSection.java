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
package app.hxreborn.extension.pepper.navigation;

import java.util.List;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.hxreborn.extension.pepper.settings.PatchesSettingsRows;
import app.hxreborn.extension.pepper.settings.PatchesSettingsStyle;
import app.hxreborn.extension.shared.glass.NavigationBarPage;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class NavigationBarSection {

    private static final String SECTION_TITLE = "Interface";

    private static final String SWITCH_ICON = "hx_pepper_ic_bottom_navigation";

    private static final String PAGE_ICON = "hx_pepper_ic_tune";

    private static final String SWITCH_TITLE = "Floating navigation bar";

    private static final String SWITCH_DESCRIPTION = "Shows the bottom tabs in a floating glass bar over the page. "
            + "Uses translucency on Android 13 and earlier.";

    private final Activity activity;

    private final PatchesSettingsDialogBase menu;

    private final PatchesSettingsStyle style;

    private final PatchesSettingsRows rows;

    private NavigationBarSection(Activity activity, PatchesSettingsDialogBase menu) {
        this.activity = activity;
        this.menu = menu;
        this.style = new PatchesSettingsStyle(activity);
        this.rows = new PatchesSettingsRows(activity, this.style);
    }

    public static void addTo(ViewGroup column, PatchesSettingsDialogBase menu) {
        if (column.getContext() instanceof Activity activity) {
            column.addView(new NavigationBarSection(activity, menu).create());
        }
    }

    View create() {
        LinearLayout section = new LinearLayout(this.activity);
        section.setOrientation(LinearLayout.VERTICAL);
        section.addView(this.rows.sectionHeader(SECTION_TITLE));
        LinearLayout card = this.rows.card();
        addRows(card);
        section.addView(card);
        return section;
    }

    private void addRows(LinearLayout card) {
        boolean enabled = FloatingNavigationBar.isEnabledInSettings(this.activity);
        this.rows.switchRow(card, SWITCH_ICON, SWITCH_TITLE, SWITCH_DESCRIPTION, enabled,
                this.menu.setting(FloatingNavigationBar.ENABLED_KEY, RestartPolicy.ON_LEAVE,
                        () -> FloatingNavigationBar.isEnabledInSettings(this.activity)),
                (checked) -> {
                    FloatingNavigationBar.setEnabledInSettings(this.activity, checked);
                    card.removeAllViews();
                    addRows(card);
                });
        if (enabled) {
            this.rows.pageRow(card, PAGE_ICON, NavigationBarPage.TITLE, NavigationBarPage.SUMMARY,
                    this::openNavigationBar);
        }
    }

    private void openNavigationBar() {
        new NavigationBarPage.Builder(this.menu).style(this.style)
            .preview(NavigationBarPreview.create(this.activity))
            .glassSettings(List.of(NavigationBarSetting.values()))
            .open();
    }

}
