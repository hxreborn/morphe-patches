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

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.view.View;
import android.view.ViewTreeObserver;

final class PanelFinder implements ViewTreeObserver.OnWindowFocusChangeListener {

    private final Activity activity;

    private final SubtitleSyncConfig config;

    private WeakReference<View> watched = new WeakReference<>(null);

    PanelFinder(Activity activity, SubtitleSyncConfig config) {
        this.activity = activity;
        this.config = config;
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        if (hasFocus) {
            return;
        }
        for (View root : WindowRoots.all()) {
            if (root != this.watched.get() && root.findViewById(this.config.panelId) != null) {
                this.watched = new WeakReference<>(root);
                DelayPanel panel = new DelayPanel(this.activity, this.config, root);
                root.getViewTreeObserver().addOnGlobalLayoutListener(panel::place);
            }
        }
    }

}
