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
package app.hxreborn.extension.proton.floatingbar;

import java.util.List;

import android.view.View;

import app.hxreborn.extension.proton.settings.AppliedPatches;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.PatchesSettingsActivity;
import app.hxreborn.extension.shared.glass.FloatingBarSetting;
import app.hxreborn.extension.shared.glass.GlassSetting;
import app.hxreborn.extension.shared.glass.NavigationBarPage;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class NavigationBarRows {

    private NavigationBarRows() {
    }

    public static void add(PatchesSettingsActivity activity, List<View> rows) {
        final View switchRow = activity.patchSwitchRow(PatchesIcons.BOTTOM_NAVIGATION,
                AppliedPatches.name(AppliedPatches.FLOATING_NAVIGATION_BAR),
                FloatingBarSetting.STYLED_SWITCH_DESCRIPTION, FloatingNavigationBar.isEnabledInSettings(activity),
                activity.setting(FloatingNavigationBar.ENABLED_KEY, RestartPolicy.REQUIRED,
                        () -> FloatingNavigationBar.isEnabledInSettings(activity)),
                (checked) -> FloatingNavigationBar.setEnabledInSettings(activity, checked));
        NavigationBarPage.register(activity, activity, List.of(GlassSetting.values()));
        final View pageRow = activity.pageRow(NavigationBarPage.PAGE_KEY, PatchesIcons.BLUR_ON, NavigationBarPage.TITLE,
                NavigationBarPage.summary(activity),
                () -> new NavigationBarPage.Builder(activity).style(activity.style())
                    .rows(activity.rows())
                    .preview(NavigationOverlay.preview(activity))
                    .glassSettings(List.of(GlassSetting.values()))
                    .open());
        rows.add(switchRow);
        rows.add(pageRow);
        activity.requireSwitch(pageRow, switchRow);
    }

}
