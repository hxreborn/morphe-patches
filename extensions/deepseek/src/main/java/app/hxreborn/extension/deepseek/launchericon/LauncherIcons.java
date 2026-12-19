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
package app.hxreborn.extension.deepseek.launchericon;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class LauncherIcons {

    static final String SETTING_KEY = "launcher_icon";

    private LauncherIcons() {
    }

    public static boolean restoreDefault(Context context) {
        return select(context, LauncherIcon.DEFAULT);
    }

    static LauncherIcon current(Context context) {
        PackageManager packageManager = context.getPackageManager();
        LauncherIcon[] icons = LauncherIcon.values();
        int[] states = new int[icons.length];
        for (int index = 0; index < icons.length; index++) {
            states[index] = packageManager.getComponentEnabledSetting(component(context, icons[index]));
        }
        return selectedFrom(states);
    }

    static Drawable preview(Context context, LauncherIcon icon) {
        PackageManager packageManager = context.getPackageManager();
        try {
            return packageManager.getActivityInfo(component(context, icon), PackageManager.MATCH_DISABLED_COMPONENTS)
                .loadIcon(packageManager);
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "Launcher icon preview lookup failed for " + icon.component, ex);
            return null;
        }
    }

    static boolean select(Context context, LauncherIcon target) {
        PackageManager packageManager = context.getPackageManager();
        boolean switched = true;
        for (LauncherIcon icon : applyOrder(target)) {
            int state = (icon == target) ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
            try {
                packageManager.setComponentEnabledSetting(component(context, icon), state,
                        PackageManager.DONT_KILL_APP);
            } catch (SecurityException | IllegalArgumentException ex) {
                Log.w(PatchSettings.LOG_TAG, "Launcher icon switch failed for " + icon.component, ex);
                switched = false;
            }
        }
        return switched;
    }

    static LauncherIcon selectedFrom(int[] states) {
        LauncherIcon[] icons = LauncherIcon.values();
        for (int index = 0; index < icons.length && index < states.length; index++) {
            if (isEnabled(icons[index], states[index])) {
                return icons[index];
            }
        }
        return LauncherIcon.DEFAULT;
    }

    static boolean isEnabled(LauncherIcon icon, int state) {
        return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && icon == LauncherIcon.DEFAULT);
    }

    static LauncherIcon[] applyOrder(LauncherIcon target) {
        LauncherIcon[] icons = LauncherIcon.values();
        LauncherIcon[] ordered = new LauncherIcon[icons.length];
        ordered[0] = target;
        int next = 1;
        for (LauncherIcon icon : icons) {
            if (icon != target) {
                ordered[next++] = icon;
            }
        }
        return ordered;
    }

    private static ComponentName component(Context context, LauncherIcon icon) {
        return new ComponentName(context.getPackageName(), icon.component);
    }

}
