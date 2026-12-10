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
package app.hxreborn.extension.localsend.hotspot;

import android.content.Context;

import app.hxreborn.extension.localsend.strings.LocalsendStrings;

final class HotspotStrings {

    private final Context context;

    HotspotStrings(Context context) {
        this.context = context;
    }

    String title() {
        return text("hx_localsend_hotspot_title", "Share over hotspot");
    }

    String idle() {
        return text("hx_localsend_hotspot_idle",
                "Starts a Wi-Fi hotspot on this phone. The other device scans the code to join. "
                        + "Then you send files in LocalSend.");
    }

    String scan() {
        return text("hx_localsend_hotspot_scan",
                "Scan this code with the other device's camera. Then open LocalSend on both devices.");
    }

    String start() {
        return text("hx_localsend_hotspot_start", "Start hotspot");
    }

    String stop() {
        return text("hx_localsend_hotspot_stop", "Stop hotspot");
    }

    String networkLabel() {
        return text("hx_localsend_hotspot_network", "Network");
    }

    String passwordLabel() {
        return text("hx_localsend_hotspot_password", "Password");
    }

    String copy() {
        return text("hx_localsend_hotspot_copy", "Copy");
    }

    String copied() {
        return text("hx_localsend_hotspot_copied", "Copied");
    }

    String failed() {
        return text("hx_localsend_hotspot_failed", "Couldn't start the hotspot. Turn on Wi-Fi and try again.");
    }

    String notAllowed() {
        return text("hx_localsend_hotspot_not_allowed",
                "Allow access to nearby devices and turn on location. Then try again.");
    }

    String note() {
        return text("hx_localsend_hotspot_note", "The hotspot stops when you press Stop or close LocalSend.");
    }

    private String text(String name, String english) {
        return LocalsendStrings.text(this.context, name, english);
    }

}
