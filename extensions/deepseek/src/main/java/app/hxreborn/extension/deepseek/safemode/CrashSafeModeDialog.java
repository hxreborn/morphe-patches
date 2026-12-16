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
package app.hxreborn.extension.deepseek.safemode;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.res.Configuration;

import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class CrashSafeModeDialog extends ActivityCallbacksAdapter {

    private final Application application;

    private AlertDialog dialog;

    private CrashSafeModeDialog(Application application) {
        this.application = application;
    }

    static void register(Application application) {
        application.registerActivityLifecycleCallbacks(new CrashSafeModeDialog(application));
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (activity.isFinishing() || (this.dialog != null && this.dialog.isShowing())) {
            return;
        }
        this.dialog = new AlertDialog.Builder(activity, dialogTheme(activity))
            .setTitle(MenuStrings.text(activity, "hx_deepseek_safe_mode_title", "Patches paused"))
            .setMessage(MenuStrings.text(activity, "hx_deepseek_safe_mode_message",
                    "DeepSeek closed unexpectedly a moment ago, so the hxreborn patch switches are paused "
                            + "for this launch. Restart DeepSeek to turn them back on"))
            .setCancelable(false)
            .setPositiveButton(MenuStrings.text(activity, "hx_deepseek_safe_mode_button", "OK"),
                    (shown, which) -> this.application.unregisterActivityLifecycleCallbacks(this))
            .show();
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (this.dialog != null && this.dialog.isShowing()) {
            this.dialog.dismiss();
        }
        this.dialog = null;
    }

    private static int dialogTheme(Activity activity) {
        int night = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return (night == Configuration.UI_MODE_NIGHT_YES) ? AlertDialog.THEME_DEVICE_DEFAULT_DARK
                : AlertDialog.THEME_DEVICE_DEFAULT_LIGHT;
    }

}
