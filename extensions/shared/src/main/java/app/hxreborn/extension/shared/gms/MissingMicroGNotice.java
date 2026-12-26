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
package app.hxreborn.extension.shared.gms;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;

final class MissingMicroGNotice extends ActivityCallbacksAdapter {

    private static final String TAG = "hxMicroG";

    private AlertDialog dialog;

    private boolean answered;

    @Override
    public void onActivityResumed(Activity activity) {
        if (this.answered || activity.isFinishing() || !MicroG.isOnlyOtherInstalled(activity)) {
            return;
        }
        MicroGDialogStyle style = new MicroGDialogStyle(activity);
        AlertDialog shown = new AlertDialog.Builder(activity, style.theme())
            .setTitle("This app needs " + MicroG.label().replace(' ', '\u00A0'))
            .setMessage(MicroG.missingNotice())
            .setPositiveButton("Download", (clicked, button) -> {
                this.answered = true;
                openDownloadPage(activity);
            })
            .setNegativeButton("Not now", (clicked, button) -> this.answered = true)
            .setOnCancelListener((cancelled) -> this.answered = true)
            .create();
        shown.setOwnerActivity(activity);
        shown.show();
        style.apply(shown);
        this.dialog = shown;
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (this.dialog != null && this.dialog.getOwnerActivity() == activity) {
            this.dialog.dismiss();
            this.dialog = null;
        }
    }

    private static void openDownloadPage(Activity activity) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(MicroG.downloadUrl())));
        } catch (ActivityNotFoundException ex) {
            Log.w(TAG, "No app can open the MicroG download page", ex);
        }
    }

}
