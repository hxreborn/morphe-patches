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

import java.util.HashMap;
import java.util.Map;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

final class PanelWatcher implements Application.ActivityLifecycleCallbacks {

    private final int panelId;

    private final PanelListener listener;

    private final Map<Activity, PanelFinder> finders = new HashMap<>();

    private PanelWatcher(int panelId, PanelListener listener) {
        this.panelId = panelId;
        this.listener = listener;
    }

    static void register(Context context, int panelId, PanelListener listener) {
        ((Application) context.getApplicationContext())
            .registerActivityLifecycleCallbacks(new PanelWatcher(panelId, listener));
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (this.finders.containsKey(activity)) {
            return;
        }
        PanelFinder finder = new PanelFinder(activity, this.panelId, this.listener);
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
