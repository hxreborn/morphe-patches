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
package app.hxreborn.extension.bereal.fof;

import java.util.List;

import app.hxreborn.extension.bereal.PatchSettings;

@SuppressWarnings("unused")
public final class FriendsOfFriendsTab {

    private FriendsOfFriendsTab() {
    }

    public static boolean isPatchIncluded() {
        return false;
    }

    public static boolean addTab(List<Object> tabs, Object tab) {
        return addUnlessRemoved(tabs, tab, PatchSettings.REMOVE_FRIENDS_OF_FRIENDS_TAB.get());
    }

    static boolean addUnlessRemoved(List<Object> tabs, Object tab, boolean removed) {
        return !removed && tabs.add(tab);
    }

    public static String patchName() {
        return null;
    }

    public static String patchDescription() {
        return null;
    }

}
