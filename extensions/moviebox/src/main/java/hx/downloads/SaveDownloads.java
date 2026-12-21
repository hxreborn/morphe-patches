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
package hx.downloads;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.WeakHashMap;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewTreeObserver;
import hx.platform.PatchSwitches;
import hx.util.Logs;

public final class SaveDownloads implements Application.ActivityLifecycleCallbacks {

    static final String LABEL = "Save to phone";

    private final SaveDownloadsConfig config;

    private final DefaultDownloadKey defaultKey;

    private final Map<Activity, ViewTreeObserver.OnGlobalLayoutListener> listeners = new WeakHashMap<>();

    private SaveDownloads(SaveDownloadsConfig config) {
        this.config = config;
        this.defaultKey = new DefaultDownloadKey(config.defaultKey());
    }

    public static void installIfEnabled(Context context) {
        SaveDownloadsConfig config;
        try (InputStream asset = context.getAssets().open(SaveDownloadsConfig.ASSET)) {
            config = SaveDownloadsConfig.parse(asset);
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot read " + SaveDownloadsConfig.ASSET, ex);
            return;
        }
        if (!PatchSwitches.isEnabled(context, PatchSwitches.SAVE_DOWNLOADS)) {
            Log.i(Logs.TAG, "save downloads switched off");
            return;
        }
        ((Application) context.getApplicationContext()).registerActivityLifecycleCallbacks(new SaveDownloads(config));
        Log.i(Logs.TAG, "save downloads activity callbacks registered");
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (this.listeners.containsKey(activity)) {
            return;
        }
        HeaderButton button = new HeaderButton(activity, this.config, this::openSheet);
        ViewTreeObserver.OnGlobalLayoutListener listener = button::place;
        ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
        observer.addOnGlobalLayoutListener(listener);
        this.listeners.put(activity, listener);
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        ViewTreeObserver.OnGlobalLayoutListener listener = this.listeners.remove(activity);
        if (listener != null) {
            activity.getWindow().getDecorView().getViewTreeObserver().removeOnGlobalLayoutListener(listener);
        }
    }

    private void openSheet(Activity activity) {
        new DownloadsSheet(activity, this.defaultKey).show();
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
