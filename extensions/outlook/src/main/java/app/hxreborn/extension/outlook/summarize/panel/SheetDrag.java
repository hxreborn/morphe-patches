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
package app.hxreborn.extension.outlook.summarize.panel;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import app.hxreborn.extension.shared.dimensions.Dimensions;

final class SheetDrag implements View.OnTouchListener {

    private static final int DISMISS_DISTANCE_DP = 96;

    private static final long SETTLE_DURATION_MS = 150;

    private static final long DISMISS_DURATION_MS = 150;

    private final View sheet;

    private final Runnable dismiss;

    private final int touchSlop;

    private final int dismissDistance;

    private float startY;

    private boolean dragging;

    SheetDrag(View sheet, Runnable dismiss) {
        this.sheet = sheet;
        this.dismiss = dismiss;
        this.touchSlop = ViewConfiguration.get(sheet.getContext()).getScaledTouchSlop();
        this.dismissDistance = Dimensions.dp(sheet.getContext(), DISMISS_DISTANCE_DP);
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                this.startY = event.getRawY();
                this.dragging = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!this.dragging && event.getRawY() - this.startY > this.touchSlop) {
                    this.dragging = true;
                    this.sheet.animate().cancel();
                    this.startY = event.getRawY() - this.sheet.getTranslationY();
                }
                if (this.dragging) {
                    this.sheet.setTranslationY(Math.max(0, event.getRawY() - this.startY));
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (!this.dragging) {
                    view.performClick();
                    return true;
                }
                release();
                return true;
            case MotionEvent.ACTION_CANCEL:
                if (this.dragging) {
                    settle();
                }
                return true;
            default:
                return false;
        }
    }

    private void release() {
        this.dragging = false;
        if (this.sheet.getTranslationY() < this.dismissDistance) {
            settle();
            return;
        }
        this.sheet.animate()
            .translationY(this.sheet.getHeight())
            .setDuration(DISMISS_DURATION_MS)
            .withEndAction(this.dismiss)
            .start();
    }

    private void settle() {
        this.dragging = false;
        this.sheet.animate().translationY(0).setDuration(SETTLE_DURATION_MS).start();
    }

}
