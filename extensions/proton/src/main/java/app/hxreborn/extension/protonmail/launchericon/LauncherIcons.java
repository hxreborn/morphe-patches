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
package app.hxreborn.extension.protonmail.launchericon;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.util.Log;

@SuppressWarnings("unused")
public final class LauncherIcons {

    static final String SETTING_KEY = "launcher_icon";

    static final String HOST_ENTRY = "ch.protonmail.android.RoutingActivity";

    private static final String LOG_TAG = "hxProton";

    private LauncherIcons() {
    }

    public static void setHostIcon(PackageManager packageManager, ComponentName component, int state, int flags) {
        packageManager.setComponentEnabledSetting(component, state, flags);
        if (HOST_ENTRY.equals(component.getClassName())) {
            followHostEntry(packageManager, component.getPackageName());
        }
    }

    public static void followHostEntry(Context context) {
        followHostEntry(context.getPackageManager(), context.getPackageName());
    }

    public static boolean restoreDefault(Context context) {
        return isDiscreetIconOn(context) || select(context, LauncherIcon.DEFAULT);
    }

    static boolean isDiscreetIconOn(Context context) {
        return isDiscreetIconOn(context.getPackageManager(), context.getPackageName());
    }

    static LauncherIcon current(Context context) {
        return current(context.getPackageManager(), context.getPackageName());
    }

    static boolean select(Context context, LauncherIcon icon) {
        if (isDiscreetIconOn(context)) {
            return false;
        }
        return showOnly(context.getPackageManager(), context.getPackageName(), icon);
    }

    static Drawable preview(Context context, LauncherIcon icon) {
        PackageManager packageManager = context.getPackageManager();
        try {
            return packageManager
                .getActivityInfo(new ComponentName(context.getPackageName(), icon.component),
                        PackageManager.MATCH_DISABLED_COMPONENTS)
                .loadIcon(packageManager);
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(LOG_TAG, "Launcher icon preview lookup failed for " + icon.component, ex);
            return null;
        }
    }

    private static void followHostEntry(PackageManager packageManager, String packageName) {
        if (isDiscreetIconOn(packageManager, packageName)) {
            showOnly(packageManager, packageName, null);
        } else if (current(packageManager, packageName) == null) {
            showOnly(packageManager, packageName, LauncherIcon.DEFAULT);
        }
    }

    private static boolean isDiscreetIconOn(PackageManager packageManager, String packageName) {
        return packageManager.getComponentEnabledSetting(
                new ComponentName(packageName, HOST_ENTRY)) == PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
    }

    private static LauncherIcon current(PackageManager packageManager, String packageName) {
        for (LauncherIcon icon : LauncherIcon.values()) {
            if (isShown(packageManager, packageName, icon)) {
                return icon;
            }
        }
        return null;
    }

    private static boolean isShown(PackageManager packageManager, String packageName, LauncherIcon icon) {
        int state = packageManager.getComponentEnabledSetting(new ComponentName(packageName, icon.component));
        return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && icon == LauncherIcon.DEFAULT);
    }

    private static boolean showOnly(PackageManager packageManager, String packageName, LauncherIcon shown) {
        boolean switched = shown == null || setShown(packageManager, packageName, shown, true);
        for (LauncherIcon icon : LauncherIcon.values()) {
            if (icon != shown) {
                switched &= setShown(packageManager, packageName, icon, false);
            }
        }
        return switched;
    }

    private static boolean setShown(PackageManager packageManager, String packageName, LauncherIcon icon,
            boolean shown) {
        try {
            if (isShown(packageManager, packageName, icon) != shown) {
                packageManager.setComponentEnabledSetting(new ComponentName(packageName, icon.component),
                        (shown) ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                                : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP);
            }
            return true;
        } catch (SecurityException | IllegalArgumentException ex) {
            Log.w(LOG_TAG, "Launcher icon switch failed for " + icon.component, ex);
            return false;
        }
    }

}
