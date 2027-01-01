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
package app.hxreborn.extension.tradingview.upselling;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

import app.hxreborn.extension.tradingview.PatchSettings;
import app.hxreborn.extension.tradingview.settings.PatchSwitch;

@SuppressWarnings("unused")
public final class PlanLimitNotice {

    static final int REPEAT_AFTER_MS = 5000;

    private static final String SCRIPT_TIME_LIMIT_PAYWALL = "scriptCalculationTime";

    private static String lastNotice;

    private static long lastShownAt;

    private PlanLimitNotice() {
    }

    public static void show(String notice) {
        Context context = PatchSettings.application();
        if (context != null) {
            new Handler(Looper.getMainLooper()).post(() -> showUnlessRepeated(context, notice));
        }
    }

    public static List<String> withScriptTimeLimitPaywall(List<String> features) {
        if (!PatchSwitch.isOn(PatchSettings.HIDE_UPGRADE_PROMOTIONS)) {
            return features;
        }
        List<String> extended = new ArrayList<>(features);
        extended.add(SCRIPT_TIME_LIMIT_PAYWALL);
        return extended;
    }

    static void showUnlessRepeated(Context context, String notice) {
        long now = SystemClock.elapsedRealtime();
        if (notice.equals(lastNotice) && now - lastShownAt < REPEAT_AFTER_MS) {
            return;
        }
        lastNotice = notice;
        lastShownAt = now;
        Toast.makeText(context, notice, Toast.LENGTH_LONG).show();
    }

}
