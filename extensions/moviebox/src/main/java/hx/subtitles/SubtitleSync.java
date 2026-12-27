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
package hx.subtitles;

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
import hx.util.Logs;

public final class SubtitleSync implements Application.ActivityLifecycleCallbacks {

    private final SubtitleSyncConfig config;

    private final Map<Activity, PanelFinder> finders = new HashMap<>();

    private SubtitleSync(SubtitleSyncConfig config) {
        this.config = config;
    }

    public static void installIfEnabled(Context context) {
        SubtitleSyncConfig config;
        try (InputStream asset = context.getAssets().open(SubtitleSyncConfig.ASSET)) {
            config = SubtitleSyncConfig.parse(asset);
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot read " + SubtitleSyncConfig.ASSET, ex);
            return;
        }
        ((Application) context.getApplicationContext()).registerActivityLifecycleCallbacks(new SubtitleSync(config));
        Log.i(Logs.TAG, "subtitle sync activity callbacks registered");
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (this.finders.containsKey(activity)) {
            return;
        }
        PanelFinder finder = new PanelFinder(activity, this.config);
        activity.getWindow().getDecorView().getViewTreeObserver().addOnWindowFocusChangeListener(finder);
        this.finders.put(activity, finder);
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        PanelFinder finder = this.finders.remove(activity);
        if (finder != null) {
            activity.getWindow().getDecorView().getViewTreeObserver().removeOnWindowFocusChangeListener(finder);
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
