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
package app.hxreborn.extension.tradingview.settings;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;

import app.hxreborn.extension.tradingview.PatchSettings;

@SuppressWarnings("unused")
public final class PatchesMenu {

    static final String SETTINGS_ROW_TITLE = "hxreborn patches";

    private static WeakReference<Context> settingsHost = new WeakReference<>(null);

    private PatchesMenu() {
    }

    static int settingsItemId() {
        return 0;
    }

    public static void rememberSettingsHost(LayoutInflater inflater) {
        settingsHost = new WeakReference<>(inflater.getContext());
    }

    public static boolean openIfSelected(MenuItem item, Context context) {
        if (item.getItemId() != settingsItemId()) {
            return false;
        }
        show(context);
        return true;
    }

    public static boolean openIfSelected(int rowTitle) {
        if (rowTitle != settingsItemId()) {
            return false;
        }
        show(settingsHost.get());
        return true;
    }

    private static void show(Context context) {
        Context host = context;
        while (host instanceof ContextWrapper && !(host instanceof Activity)) {
            host = ((ContextWrapper) host).getBaseContext();
        }
        if (!(host instanceof Activity)) {
            Log.w(PatchSettings.LOG_TAG, "Settings row is not attached to an activity");
            return;
        }
        new PatchesSettingsDialog((Activity) host).show();
    }

}
