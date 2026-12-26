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
package app.hxreborn.extension.terabox.navigation;

import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.settings.AppliedPatches;

@SuppressWarnings("unused")
public enum StartPage {

    HOME("Home", "TAB_HOME_CARD"),

    FILES("Files", "TAB_FILE");

    public static final String KEY = "start_page";

    public final String label;

    final String tabTag;

    StartPage(String label, String tabTag) {
        this.label = label;
        this.tabTag = tabTag;
    }

    public static StartPage saved() {
        String saved = PatchSettings.getString(KEY, defaultStartPage());
        for (StartPage page : values()) {
            if (page.name().equals(saved)) {
                return page;
            }
        }
        return HOME;
    }

    public static void save(StartPage page) {
        PatchSettings.setString(KEY, page.name());
    }

    public static String startTab(String defaultTab) {
        return (AppliedPatches.isApplied("startPage") && saved() == FILES) ? FILES.tabTag : defaultTab;
    }

    static String defaultStartPage() {
        return HOME.name();
    }

}
