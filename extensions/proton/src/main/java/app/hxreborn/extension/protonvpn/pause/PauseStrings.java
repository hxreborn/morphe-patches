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
package app.hxreborn.extension.protonvpn.pause;

import android.content.Context;
import android.text.format.DateUtils;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class PauseStrings {

    private static final int MINUTES_PER_HOUR = 60;

    private final Context context;

    PauseStrings(Context context) {
        this.context = context;
    }

    String button() {
        return text("hx_protonvpn_pause_button", "Pause");
    }

    String title() {
        return text("hx_protonvpn_pause_title", "Pause VPN");
    }

    String hint() {
        return text("hx_protonvpn_pause_hint", "Tap a time to disconnect now. The VPN reconnects when it runs out.");
    }

    String defaultTitle() {
        return text("hx_protonvpn_pause_default_title", "Default pause");
    }

    String defaultHint() {
        return text("hx_protonvpn_pause_default_hint",
                "A tap on Pause disconnects for this time. Hold Pause to pick another.");
    }

    String defaultBadge() {
        return text("hx_protonvpn_pause_default", "Default");
    }

    String makeDefault() {
        return text("hx_protonvpn_pause_make_default", "Make it the default");
    }

    String set() {
        return text("hx_protonvpn_pause_set", "Set");
    }

    String custom() {
        return text("hx_protonvpn_pause_custom", "Custom");
    }

    String customHint() {
        return text("hx_protonvpn_pause_custom_hint", "Minutes");
    }

    String cancel() {
        return text("hx_menu_cancel", "Cancel");
    }

    String duration(int minutes) {
        if (minutes % MINUTES_PER_HOUR == 0) {
            final int hours = minutes / MINUTES_PER_HOUR;
            return (hours == 1) ? text("hx_protonvpn_pause_hour", "%1$d hour", hours)
                    : text("hx_protonvpn_pause_hours", "%1$d hours", hours);
        }
        return (minutes == 1) ? text("hx_protonvpn_pause_minute", "%1$d minute", minutes)
                : text("hx_protonvpn_pause_minutes", "%1$d minutes", minutes);
    }

    String pausedFor(int minutes) {
        return text("hx_protonvpn_pause_paused_for", "VPN paused for %1$s", duration(minutes));
    }

    String resumeCountdown(long millisLeft) {
        return text("hx_protonvpn_pause_resume_countdown", "Resume (%1$s left)",
                DateUtils.formatElapsedTime(PauseCountdown.secondsLeft(millisLeft)));
    }

    String notificationTitle() {
        return text("hx_protonvpn_pause_notification_title", "VPN paused");
    }

    String notificationText() {
        return text("hx_protonvpn_pause_notification_text", "Reconnects when the timer runs out.");
    }

    String resume() {
        return text("hx_protonvpn_pause_resume", "Resume");
    }

    private String text(String name, String english, Object... arguments) {
        return MenuStrings.text(this.context, name, english, arguments);
    }

}
