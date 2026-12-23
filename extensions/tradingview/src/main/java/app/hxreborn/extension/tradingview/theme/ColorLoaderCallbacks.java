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
package app.hxreborn.extension.tradingview.theme;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.res.loader.ResourcesLoader;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;
import app.hxreborn.extension.tradingview.PatchSettings;

@TargetApi(Build.VERSION_CODES.S)
final class ColorLoaderCallbacks extends ActivityCallbacksAdapter {

    private final ResourcesLoader loader;

    private boolean failureLogged;

    ColorLoaderCallbacks(ResourcesLoader loader) {
        this.loader = loader;
    }

    @Override
    public void onActivityPreCreated(Activity activity, Bundle state) {
        try {
            activity.getResources().addLoaders(this.loader);
        } catch (RuntimeException ex) {
            if (!this.failureLogged) {
                this.failureLogged = true;
                Log.w(PatchSettings.LOG_TAG, "Cannot load Material You colors in the activity", ex);
            }
        }
    }

}
