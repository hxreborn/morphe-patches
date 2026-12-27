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
package app.hxreborn.extension.duolingo.navigation;

import android.content.Context;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

public enum NavigationTab implements PatchSwitch {

    QUESTS("Quests", PatchSettings.HIDE_QUESTS_KEY, "hx_duolingo_ic_quests"),

    LEAGUES("Leagues", PatchSettings.HIDE_LEAGUES_KEY, "hx_duolingo_ic_leagues"),

    FEED("Feed", PatchSettings.HIDE_FEED_KEY, "hx_duolingo_ic_feed"),

    SHOP("Shop", PatchSettings.HIDE_SHOP_KEY, "hx_duolingo_ic_shop"),

    SUPER("Super", PatchSettings.HIDE_SUPER_KEY, "hx_duolingo_ic_super");

    private final String label;

    private final String key;

    private final String iconName;

    NavigationTab(String label, String key, String iconName) {
        this.label = label;
        this.key = key;
        this.iconName = iconName;
    }

    boolean isHidden() {
        return isApplied() && isSwitchedOn();
    }

    private boolean isSwitchedOn() {
        return PatchSettings.isEnabled(this.key, PatchSettings.defaultEnabled(this.key));
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied("hideNavigationButtons");
    }

    @Override
    public String patchName() {
        return "Hide " + this.label;
    }

    @Override
    public String description(Context context) {
        return "Removes " + this.label + " from the bottom bar";
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return RestartPolicy.LIVE;
    }

    @Override
    public boolean isEnabled(Context context) {
        return isSwitchedOn();
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(this.key, enabled);
    }

}
