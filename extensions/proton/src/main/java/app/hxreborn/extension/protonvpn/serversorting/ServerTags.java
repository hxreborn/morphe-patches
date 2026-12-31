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
package app.hxreborn.extension.protonvpn.serversorting;

import app.hxreborn.extension.proton.accent.AccentColor;

final class ServerTags {

    private static final int ACCENT_DARK = 0xFFB8A8FF;

    private static final int ACCENT_LIGHT = 0xFF6D4AFF;

    private ServerTags() {

    }

    static long accentColor(Object composer) {
        return accent(HostUi.isDark(composer) ? ACCENT_DARK : ACCENT_LIGHT);
    }

    private static long accent(int stockArgb) {
        return HostUi.color(AccentColor.transformBrandColorArgb(stockArgb));
    }

}
