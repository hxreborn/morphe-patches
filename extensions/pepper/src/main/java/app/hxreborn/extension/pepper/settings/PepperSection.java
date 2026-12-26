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
package app.hxreborn.extension.pepper.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum PepperSection implements SettingsSection {

    APPEARANCE("Appearance", "Accent, deal cards and Material 3", "hx_pepper_ic_accent"),
    FEED("Feed", "Hiding deals by your rules", "hx_pepper_ic_category"),
    ALERTS("Alerts", "Marking opened alerts as read", "hx_pepper_ic_done_all"),
    INTERFACE("Interface", "Floating navigation bar and style", "hx_pepper_ic_bottom_navigation");

    private final SectionInfo info;

    PepperSection(String title, String summary, String iconName) {
        this.info = new SectionInfo(title, summary, iconName);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
