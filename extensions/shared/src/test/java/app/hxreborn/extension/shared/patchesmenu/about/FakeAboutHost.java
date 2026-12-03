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

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import android.app.Activity;

import app.hxreborn.extension.shared.patchesmenu.SettingsMenu;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class FakeAboutHost implements AboutHost {

    final RecordingMenu menu = new RecordingMenu();

    final Map<String, SwitchState> states = new java.util.HashMap<>();

    boolean usesLargeTopAppBar;

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Set<String> applied;

    private final String bundleVersion;

    FakeAboutHost(Activity activity, SettingsStyle style, Set<String> applied, String bundleVersion) {
        this.activity = activity;
        this.style = style;
        this.rows = new SettingsRows(activity, style) {
        };
        this.applied = applied;
        this.bundleVersion = bundleVersion;
    }

    @Override
    public Activity activity() {
        return this.activity;
    }

    @Override
    public SettingsMenu menu() {
        return this.menu;
    }

    @Override
    public SettingsStyle style() {
        return this.style;
    }

    @Override
    public SettingsRows rows() {
        return this.rows;
    }

    @Override
    public String bundleVersion() {
        return this.bundleVersion;
    }

    @Override
    public Set<String> appliedPatchNames() {
        return this.applied;
    }

    @Override
    public boolean usesLargeTopAppBar() {
        return this.usesLargeTopAppBar;
    }

    @Override
    public SwitchState switchState(String patchName) {
        SwitchState state = this.states.get(patchName);
        return (state != null) ? state : SwitchState.NONE;
    }

}
