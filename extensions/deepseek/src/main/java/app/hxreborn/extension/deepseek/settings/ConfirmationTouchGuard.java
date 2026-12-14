/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.deepseek.settings;

import android.app.AlertDialog;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

final class ConfirmationTouchGuard {

    private AlertDialog dialog;

    private long dialogGoneAt = -1;

    private boolean consumingGesture;

    void track(AlertDialog shown) {
        if (shown.getWindow() == null) {
            return;
        }
        this.dialog = shown;
        shown.getWindow().getDecorView().addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                ConfirmationTouchGuard.this.closed(shown);
            }
        });
    }

    void closed(AlertDialog closedDialog) {
        if (this.dialog == closedDialog) {
            this.dialog = null;
            this.dialogGoneAt = SystemClock.uptimeMillis();
        }
    }

    boolean consumes(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            this.consumingGesture = this.dialog != null || event.getEventTime() <= this.dialogGoneAt;
        }
        if (!this.consumingGesture) {
            return false;
        }
        if (action == MotionEvent.ACTION_UP && this.dialog != null) {
            this.dialog.cancel();
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            this.consumingGesture = false;
        }
        return true;
    }

}
