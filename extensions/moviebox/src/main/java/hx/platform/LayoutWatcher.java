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
package hx.platform;

import java.util.HashMap;
import java.util.Map;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.ViewTreeObserver;

public final class LayoutWatcher implements Application.ActivityLifecycleCallbacks {

    private final LayoutListenerFactory factory;

    private final Map<Activity, ViewTreeObserver.OnGlobalLayoutListener> listeners = new HashMap<>();

    private LayoutWatcher(LayoutListenerFactory factory) {
        this.factory = factory;
    }

    public static void register(Context context, LayoutListenerFactory factory) {
        ((Application) context.getApplicationContext()).registerActivityLifecycleCallbacks(new LayoutWatcher(factory));
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (this.listeners.containsKey(activity)) {
            return;
        }
        ViewTreeObserver.OnGlobalLayoutListener listener = this.factory.create(activity);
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
