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
package app.hxreborn.extension.aliexpress.rewards;

import java.util.HashMap;
import java.util.Map;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import app.hxreborn.extension.aliexpress.PatchSettings;

public final class RewardToast {

    private static final Map<String, String> lastMessages = new HashMap<>();

    private RewardToast() {
    }

    public static void showIfChanged(String key, String text) {
        synchronized (lastMessages) {
            if (text.equals(lastMessages.put(key, text))) {
                return;
            }
        }
        show(text);
    }

    public static void clear(String key) {
        synchronized (lastMessages) {
            lastMessages.remove(key);
        }
    }

    public static void show(String text) {
        Context context = PatchSettings.applicationContext();
        if (context == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, text, Toast.LENGTH_LONG).show());
    }

}
