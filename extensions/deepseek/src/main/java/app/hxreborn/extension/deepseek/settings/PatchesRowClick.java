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
package app.hxreborn.extension.deepseek.settings;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;

@SuppressWarnings("unused")
public final class PatchesRowClick {

    public static final PatchesRowClick INSTANCE = new PatchesRowClick();

    private static final long CLICK_GUARD_MS = 500;

    private static long lastOpenMs;

    private PatchesRowClick() {
    }

    public static Object open() {
        return start(false);
    }

    static void openAccounts() {
        start(true);
    }

    private static Object start(boolean accounts) {
        Context context = PatchSettings.applicationContext();
        long now = SystemClock.uptimeMillis();
        if (context == null || now - lastOpenMs < CLICK_GUARD_MS) {
            return null;
        }
        lastOpenMs = now;
        HostedComponents.startActivity(context,
                new Intent(context, PatchesSettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra(PatchesSettingsActivity.OPEN_ACCOUNTS, accounts));
        return null;
    }

}
