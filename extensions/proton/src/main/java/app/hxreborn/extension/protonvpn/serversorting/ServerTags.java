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

import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class ServerTags {

    static final int STREAMING = 8;

    static final int IPV6 = 16;

    private static final int ACCENT_DARK = 0xFFB8A8FF;

    private static final int ACCENT_LIGHT = 0xFF6D4AFF;

    private static final int ACCENT_FILL_DARK = 0xFF352B5E;

    private static final int ACCENT_FILL_LIGHT = 0xFFE9E4FF;

    private static final int TEXT_DARK = 0xFFA7A4B5;

    private static final int TEXT_LIGHT = 0xFF5C5958;

    private static final int FILL_DARK = 0xFF2D2B38;

    private static final int FILL_LIGHT = 0xFFEAE7E4;

    private static final float GAP_DP = 4f;

    private static final float NAME_GAP_DP = 3f;

    private static final float PADDING_DP = 5f;

    private final Object composer;

    private final boolean dark;

    private float startDp;

    private ServerTags(Object composer) {
        this.composer = composer;
        this.dark = HostUi.isDark(composer);
    }

    static void show(Object server, boolean bestScored, Object composer) {
        final ServerTags tags = new ServerTags(composer);
        final int features = HostServers.features(server);
        if (bestScored) {
            tags.show("hx_protonvpn_tag_best_scored", "Proton's pick", accentColor(composer),
                    accent(tags.dark ? ACCENT_FILL_DARK : ACCENT_FILL_LIGHT));
        }
        if ((features & STREAMING) != 0) {
            tags.showFeature("hx_protonvpn_tag_streaming", "Streaming");
        }
        tags.showFeature("hx_protonvpn_tag_ipv4", "IPv4");
        if ((features & IPV6) != 0) {
            tags.showFeature("hx_protonvpn_tag_ipv6", "IPv6");
        }
    }

    static long accentColor(Object composer) {
        return accent(HostUi.isDark(composer) ? ACCENT_DARK : ACCENT_LIGHT);
    }

    private static long accent(int stockArgb) {
        return HostUi.color(AccentColor.transformBrandColorArgb(stockArgb));
    }

    private void showFeature(String name, String english) {
        show(name, english, HostUi.color(this.dark ? TEXT_DARK : TEXT_LIGHT),
                HostUi.color(this.dark ? FILL_DARK : FILL_LIGHT));
    }

    private void show(String name, String english, long color, long fill) {
        final Object outer = HostUi.padding(HostUi.modifier(), this.startDp, NAME_GAP_DP, 0f, 0f);
        this.startDp = GAP_DP;
        final Object filled = HostUi.background(outer, fill);
        HostUi.text(MenuStrings.text(Utils.getContext(), name, english),
                HostUi.padding(filled, PADDING_DP, 0f, PADDING_DP, 0f), color, true, this.composer);
    }

}
