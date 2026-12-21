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
package app.hxreborn.extension.localsend.receive;

import java.util.Date;
import java.util.Locale;

import android.content.Context;
import android.text.format.DateFormat;

import app.hxreborn.extension.localsend.strings.LocalsendStrings;

final class ReceiveStrings {

    private final Context context;

    ReceiveStrings(Context context) {
        this.context = context;
    }

    String tileLabel() {
        return text("hx_localsend_receive_tile", "Receive files");
    }

    String tileIdle(int minutes) {
        return String.format(Locale.ROOT, text("hx_localsend_receive_tile_idle", "Tap for %1$d min"), minutes);
    }

    String tileRunning(String until) {
        return String.format(Locale.ROOT, text("hx_localsend_receive_tile_running", "Until %1$s"), until);
    }

    String tileOff() {
        return text("hx_localsend_receive_tile_off", "Turned off");
    }

    String channelName() {
        return text("hx_localsend_receive_channel", "Receiving files");
    }

    String notificationTitle() {
        return text("hx_localsend_receive_title", "Receiving files");
    }

    String notificationText(String until) {
        return String.format(Locale.ROOT, text("hx_localsend_receive_text", "Stops at %1$s"), until);
    }

    String notificationDetails(String until) {
        return String.format(Locale.ROOT, text("hx_localsend_receive_details",
                "Stops at %1$s. Accepts files from favorites or from anyone when Quick Save is on."), until);
    }

    String address(String addresses) {
        return String.format(Locale.ROOT, text("hx_localsend_receive_address", "Address: %1$s"), addresses);
    }

    String stop() {
        return text("hx_localsend_receive_stop", "Stop now");
    }

    String extend(int minutes) {
        return String.format(Locale.ROOT, text("hx_localsend_receive_extend", "Add %1$d min"), minutes);
    }

    String started(int minutes) {
        return String.format(Locale.ROOT, text("hx_localsend_receive_started",
                "Receiving files for %1$d min. Stop it from the notification."), minutes);
    }

    String clock(long wallMs) {
        return DateFormat.getTimeFormat(this.context).format(new Date(wallMs));
    }

    private String text(String name, String english) {
        return LocalsendStrings.text(this.context, name, english);
    }

}
