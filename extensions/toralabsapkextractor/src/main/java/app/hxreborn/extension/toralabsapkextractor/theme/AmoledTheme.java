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
package app.hxreborn.extension.toralabsapkextractor.theme;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.Log;
import android.widget.CompoundButton;

@SuppressWarnings("unused")
public final class AmoledTheme {

    private static final String PREFERENCES_NAME = "PREF";

    private static final String AMOLED_KEY = "hx_amoled";

    private static final String LOG_TAG = "hxApkExtractor";

    private AmoledTheme() {

    }

    @SuppressWarnings("deprecation")
    public static void selectBlackResources(Activity activity) {
        final Resources resources = activity.getResources();
        final Configuration configuration = new Configuration(resources.getConfiguration());
        final int type = configuration.uiMode & Configuration.UI_MODE_TYPE_MASK;
        final int selectedType = selectedType(activity, type);

        if (selectedType == type) {
            return;
        }

        configuration.uiMode = (configuration.uiMode & ~Configuration.UI_MODE_TYPE_MASK) | selectedType;
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        reapplyTheme(activity);
    }

    private static void reapplyTheme(Activity activity) {
        final int theme;
        try {
            theme = activity.getPackageManager().getActivityInfo(activity.getComponentName(), 0).getThemeResource();
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(LOG_TAG, "Activity theme lookup failed", ex);
            return;
        }
        if (theme != 0) {
            activity.getTheme().applyStyle(theme, true);
        }
    }

    public static void showAmoledRow(Activity activity, int switchId) {
        final CompoundButton amoledSwitch = (CompoundButton) activity.findViewById(switchId);

        if (amoledSwitch == null) {
            return;
        }

        amoledSwitch.setChecked(isEnabled(activity));
        amoledSwitch.setOnCheckedChangeListener((CompoundButton button, boolean checked) -> {
            preferences(activity).edit().putBoolean(AMOLED_KEY, checked).apply();
            activity.recreate();
        });
    }

    private static int selectedType(Context context, int currentType) {
        if (isEnabled(context)) {
            return Configuration.UI_MODE_TYPE_DESK;
        }

        return (currentType == Configuration.UI_MODE_TYPE_DESK) ? Configuration.UI_MODE_TYPE_NORMAL : currentType;
    }

    private static boolean isEnabled(Context context) {
        return preferences(context).getBoolean(AMOLED_KEY, false);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

}
