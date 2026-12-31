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

    private final int panelId;

    private final PanelListener listener;

    private WeakReference<View> watched = new WeakReference<>(null);

    PanelFinder(Activity activity, int panelId, PanelListener listener) {
        this.activity = activity;
        this.panelId = panelId;
        this.listener = listener;
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        if (hasFocus) {
            return;
        }
        for (View root : WindowRoots.all()) {
            if (root != this.watched.get() && root.findViewById(this.panelId) != null) {
                this.watched = new WeakReference<>(root);
                this.listener.onOpened(this.activity, root);
            }
        }
    }

}
