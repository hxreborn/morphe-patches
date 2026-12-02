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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.SettingsMenu;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressWarnings("unused")
public final class MenuAboutHost implements AboutHost {

    private final PatchesSettingsActivityBase activity;

    MenuAboutHost(PatchesSettingsActivityBase activity) {
        this.activity = activity;
    }

    public static void add(PatchesSettingsActivityBase activity, List<View> rows) {
        rows.add(AboutMenuRow.row(new MenuAboutHost(activity)));
    }

    @Override
    public Activity activity() {
        return this.activity;
    }

    @Override
    public SettingsMenu menu() {
        return this.activity;
    }

    @Override
    public SettingsStyle style() {
        return this.activity.style();
    }

    @Override
    public SettingsRows rows() {
        return this.activity.rows();
    }

    @Override
    public String bundleVersion() {
        return AboutInfo.bundleVersion();
    }

    @Override
    public Set<String> appliedPatchNames() {
        return this.activity.appliedPatchNames();
    }

    @Override
    public SwitchState switchState(String patchName) {
        return SwitchState.of(this.activity.rows().patchStates().state(patchName));
    }

    @Override
    public boolean usesLargeTopAppBar() {
        return this.activity.usesLargeTopAppBar();
    }

}
