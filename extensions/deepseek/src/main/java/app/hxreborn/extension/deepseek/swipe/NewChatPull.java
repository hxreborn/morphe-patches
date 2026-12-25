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
package app.hxreborn.extension.deepseek.swipe;

import android.os.Build;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

final class NewChatPull {

    private final View decor;

    private final Object list;

    private final PullTracker tracker;

    private final float centerX;

    private final float listEnd;

    private final Runnable updateWhileHeld = () -> update(SystemClock.uptimeMillis());

    private NewChatIndicator indicator;

    NewChatPull(View decor, Object list, PullTracker tracker, float centerX, float listEnd) {
        this.decor = decor;
        this.list = list;
        this.tracker = tracker;
        this.centerX = centerX;
        this.listEnd = listEnd;
    }

    boolean isReady() {
        return this.tracker.isReady();
    }

    void onListDragged(Object listState) {
        if (this.list == listState) {
            this.tracker.listDragged();
        }
    }

    boolean move(MotionEvent event) {
        if (!this.tracker.move(event.getX(), event.getY(), event.getEventTime(),
                !NewChatSwipeHost.canScrollForward(this.list))) {
            return false;
        }
        update(event.getEventTime());
        return true;
    }

    void end() {
        this.decor.removeCallbacks(this.updateWhileHeld);
        if (this.indicator != null) {
            this.indicator.dismiss();
        }
    }

    private void update(long timeMs) {
        if (this.tracker.updateReady(timeMs)) {
            this.decor.performHapticFeedback(readyFeedback());
        }
        this.decor.removeCallbacks(this.updateWhileHeld);
        if (!isReady() && this.tracker.progress() >= 1f) {
            this.decor.postDelayed(this.updateWhileHeld, PullTracker.SETTLE_MS);
        }
        if (this.indicator == null && this.tracker.progress() > 0f) {
            this.indicator = new NewChatIndicator(this.decor, this.centerX, this.listEnd);
        }
        if (this.indicator != null) {
            this.indicator.show(this.tracker.offsetPx(), this.tracker.progress(), isReady());
        }
    }

    private static int readyFeedback() {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                ? HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE : HapticFeedbackConstants.CONTEXT_CLICK;
    }

}
