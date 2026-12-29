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
package app.hxreborn.extension.botim.logging;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

public final class LoggingServices {

    private static final String CLASS_NAME_SEPARATOR = ",";

    private LoggingServices() {
    }

    private static String classNames() {
        return "";
    }

    public static boolean areDisabled(Context context) {
        PackageManager packages = context.getPackageManager();
        for (ComponentName service : services(context)) {
            if (packages.getComponentEnabledSetting(service) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return false;
            }
        }
        return true;
    }

    public static boolean setDisabled(Context context, boolean disabled) {
        int state = disabled ? PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                : PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        PackageManager packages = context.getPackageManager();
        for (ComponentName service : services(context)) {
            packages.setComponentEnabledSetting(service, state, PackageManager.DONT_KILL_APP);
        }
        return areDisabled(context) == disabled;
    }

    private static ComponentName[] services(Context context) {
        String classNames = classNames();
        if (classNames.isEmpty()) {
            return new ComponentName[0];
        }
        String[] names = classNames.split(CLASS_NAME_SEPARATOR);
        ComponentName[] services = new ComponentName[names.length];
        for (int index = 0; index < names.length; index++) {
            services[index] = new ComponentName(context, names[index]);
        }
        return services;
    }

}
