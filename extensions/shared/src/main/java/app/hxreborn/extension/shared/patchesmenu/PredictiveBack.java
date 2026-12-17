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
package app.hxreborn.extension.shared.patchesmenu;

import android.annotation.TargetApi;
import android.os.Build;
import android.window.BackEvent;
import android.window.OnBackAnimationCallback;
import android.window.OnBackInvokedDispatcher;

@TargetApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
final class PredictiveBack implements OnBackAnimationCallback {

    private final MenuPages pages;

    private final OnBackInvokedDispatcher dispatcher;

    private boolean registered;

    private boolean dragging;

    private PredictiveBack(MenuPages pages, OnBackInvokedDispatcher dispatcher) {
        this.pages = pages;
        this.dispatcher = dispatcher;
    }

    static void attach(MenuPages pages, OnBackInvokedDispatcher dispatcher) {
        PredictiveBack callback = new PredictiveBack(pages, dispatcher);
        pages.setDepthListener(callback::updateRegistration);
    }

    private void updateRegistration() {
        boolean open = this.pages.hasOpenPages();
        if (open && !this.registered) {
            this.dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, this);
            this.registered = true;
        } else if (!open && this.registered) {
            this.dispatcher.unregisterOnBackInvokedCallback(this);
            this.registered = false;
        }
    }

    @Override
    public void onBackStarted(BackEvent event) {
        this.dragging = this.pages.startDrag();
    }

    @Override
    public void onBackProgressed(BackEvent event) {
        if (this.dragging) {
            this.pages.drag(event.getProgress());
        }
    }

    @Override
    public void onBackCancelled() {
        if (this.dragging) {
            this.dragging = false;
            this.pages.cancelDrag();
        }
    }

    @Override
    public void onBackInvoked() {
        this.dragging = false;
        this.pages.close();
    }

}
