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
package hx.menu;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewTreeObserver;
import hx.util.Logs;

@SuppressWarnings("unused")
public final class SettingsEntry implements Application.ActivityLifecycleCallbacks {

    public static final String ROW_TITLE = "hxreborn patches";

    private final SettingsMenuConfig config;

    private final Map<Activity, ViewTreeObserver.OnGlobalLayoutListener> listeners = new HashMap<>();

    private SettingsEntry(SettingsMenuConfig config) {
        this.config = config;
    }

    public static void installIfEnabled(Context context) {
        SettingsMenuConfig config;
        try (InputStream asset = context.getAssets().open(SettingsMenuConfig.ASSET)) {
            config = SettingsMenuConfig.parse(asset);
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot read " + SettingsMenuConfig.ASSET, ex);
            return;
        }
        ((Application) context.getApplicationContext()).registerActivityLifecycleCallbacks(new SettingsEntry(config));
        Log.i(Logs.TAG, "settings menu activity callbacks registered");
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (!activity.getClass().getName().equals(this.config.settingsActivity)
                || this.listeners.containsKey(activity)) {
            return;
        }
        ViewTreeObserver.OnGlobalLayoutListener listener = new SettingsRowGraft(activity, this.config)::place;
        activity.getWindow().getDecorView().getViewTreeObserver().addOnGlobalLayoutListener(listener);
        this.listeners.put(activity, listener);
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        ViewTreeObserver.OnGlobalLayoutListener listener = this.listeners.remove(activity);
        if (listener != null) {
            activity.getWindow().getDecorView().getViewTreeObserver().removeOnGlobalLayoutListener(listener);
        }
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityPaused(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

}
