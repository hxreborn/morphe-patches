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
package app.hxreborn.extension.tradingview.navigation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.content.Context;

import app.hxreborn.extension.tradingview.PatchSettings;
import app.hxreborn.extension.tradingview.settings.AppliedPatches;

@SuppressWarnings("unused")
public enum StartTab {

    WATCHLIST("Watchlist"),

    CHART("Chart"),

    MARKETS("Explore"),

    COMMUNITY("Community"),

    MENU("Menu");

    private final String label;

    StartTab(String label) {
        this.label = label;
    }

    public String label() {
        return this.label;
    }

    public static StartTab fromName(String name) {
        for (StartTab tab : values()) {
            if (tab.name().equals(name)) {
                return tab;
            }
        }
        return WATCHLIST;
    }

    public static List<StartTab> shownTabs(Context context) {
        List<StartTab> tabs = new ArrayList<>(Arrays.asList(values()));
        if (AppliedPatches.isApplied(AppliedPatches.HIDE_COMMUNITY_TAB)
                && PatchSettings.isEnabled(context, PatchSettings.HIDE_COMMUNITY_TAB)) {
            tabs.remove(COMMUNITY);
        }
        return tabs;
    }

    public static StartTab selected(Context context) {
        StartTab saved = PatchSettings.startTab(context);
        return shownTabs(context).contains(saved) ? saved : WATCHLIST;
    }

    public static String selectedName() {
        Context context = PatchSettings.application();
        return ((context != null) ? selected(context) : WATCHLIST).name();
    }

}
