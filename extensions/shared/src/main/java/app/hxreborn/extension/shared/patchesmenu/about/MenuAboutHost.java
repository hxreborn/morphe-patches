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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.SearchEntry;
import app.hxreborn.extension.shared.patchesmenu.SettingsMenu;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressWarnings("unused")
public final class MenuAboutHost implements AboutHost {

    private final PatchesMenuScreen menu;

    MenuAboutHost(PatchesMenuScreen menu) {
        this.menu = menu;
    }

    public static void add(PatchesMenuScreen menu, List<View> rows) {
        rows.add(AboutMenuRow.row(new MenuAboutHost(menu)));
    }

    public static void addPatchStatusRow(PatchesMenuScreen menu, List<View> rows) {
        rows.add(AboutPage.patchStatusRow(AboutContent.of(new MenuAboutHost(menu))));
    }

    public static void addNotApplied(PatchesMenuScreen menu, List<SearchEntry> entries) {
        AboutContent content = AboutContent.of(new MenuAboutHost(menu));
        for (CatalogEntry entry : content.catalog.notApplied()) {
            entries.add(new SearchEntry(content.patchName(entry), content.patchDescription(entry), ""));
        }
    }

    @Override
    public Activity activity() {
        return this.menu.activity();
    }

    @Override
    public SettingsMenu menu() {
        return this.menu;
    }

    @Override
    public SettingsStyle style() {
        return this.menu.style();
    }

    @Override
    public SettingsRows rows() {
        return this.menu.rows();
    }

    @Override
    public String bundleVersion() {
        return AboutInfo.bundleVersion();
    }

    @Override
    public Set<String> appliedPatchNames() {
        return this.menu.appliedPatchNames();
    }

    @Override
    public SwitchState switchState(String patchName) {
        return SwitchState.of(this.menu.rows().patchStates().state(patchName));
    }

    @Override
    public boolean usesLargeTopAppBar() {
        return this.menu.usesLargeTopAppBar();
    }

}
