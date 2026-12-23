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
package app.hxreborn.extension.viber.chatbackup;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

public enum BackupInterval {

    OFF(0, "hx_viber_auto_backup_off", "Off"),

    HOUR(1, "hx_viber_auto_backup_every_hour", "1 hour"),

    SIX_HOURS(6, "hx_viber_auto_backup_every_six_hours", "6 hours"),

    TWELVE_HOURS(12, "hx_viber_auto_backup_every_twelve_hours", "12 hours"),

    DAY(24, "hx_viber_auto_backup_every_day", "24 hours");

    private final int hours;

    private final String resourceName;

    private final String english;

    BackupInterval(int hours, String resourceName, String english) {
        this.hours = hours;
        this.resourceName = resourceName;
        this.english = english;
    }

    public int hours() {
        return this.hours;
    }

    public String label(Context context) {
        return MenuStrings.text(context, this.resourceName, this.english);
    }

    public static BackupInterval of(int hours) {
        for (BackupInterval interval : values()) {
            if (interval.hours == hours) {
                return interval;
            }
        }
        return OFF;
    }

}
