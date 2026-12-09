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
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.RadioButton;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class FollowSystemTheme {

    private static final String PREFERENCES_NAME = "PREF";

    private static final String FOLLOW_SYSTEM_KEY = "hx_follow_system_theme";

    private static final int MODE_NIGHT_FOLLOW_SYSTEM = -1;

    private static boolean followSystemPending;

    private FollowSystemTheme() {

    }

    public static int startupNightMode(Context context, int storedMode) {
        return (isFollowingSystem(context)) ? MODE_NIGHT_FOLLOW_SYSTEM : storedMode;
    }

    public static int chosenNightMode(Context context, int chosenMode) {
        final boolean followSystem = followSystemPending;

        followSystemPending = false;
        preferences(context).edit().putBoolean(FOLLOW_SYSTEM_KEY, followSystem).apply();

        return (followSystem) ? MODE_NIGHT_FOLLOW_SYSTEM : chosenMode;
    }

    public static void showAutoOption(Dialog dialog, int autoId, int lightId, int darkId) {
        final RadioButton auto = (RadioButton) dialog.findViewById(autoId);
        final RadioButton light = (RadioButton) dialog.findViewById(lightId);
        final RadioButton dark = (RadioButton) dialog.findViewById(darkId);

        if (auto == null || light == null || dark == null) {
            return;
        }

        if (isFollowingSystem(dialog.getContext())) {
            light.setChecked(false);
            dark.setChecked(false);
            auto.setChecked(true);
        }

        auto.setOnClickListener((View view) -> {
            followSystemPending = true;
            light.performClick();
        });
    }

    public static void showAutoSummary(Activity activity, int summaryId, int autoLabelId) {
        final TextView summary = (TextView) activity.findViewById(summaryId);

        if (summary != null && isFollowingSystem(activity)) {
            summary.setText(autoLabelId);
        }
    }

    private static boolean isFollowingSystem(Context context) {
        return preferences(context).getBoolean(FOLLOW_SYSTEM_KEY, false);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

}
