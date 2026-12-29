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
package app.hxreborn.extension.protonvpn.country.map;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

final class MapTouch extends GestureDetector.SimpleOnGestureListener
        implements View.OnTouchListener, ScaleGestureDetector.OnScaleGestureListener {

    private final MapAnimation animation;

    private final GestureDetector gestures;

    private final ScaleGestureDetector pinches;

    MapTouch(Context context, MapAnimation animation) {
        this.animation = animation;
        this.gestures = new GestureDetector(context, this);
        this.gestures.setIsLongpressEnabled(false);
        this.gestures.setOnDoubleTapListener(null);
        this.pinches = new ScaleGestureDetector(context, this);
    }

    @Override
    @SuppressLint("ClickableViewAccessibility")
    public boolean onTouch(View view, MotionEvent event) {
        final int action = event.getActionMasked();
        final boolean ending = action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL;
        if (!this.animation.isMovable()) {
            if (action != MotionEvent.ACTION_DOWN) {
                cancelGestures(event);
            }
            this.animation.release();
            return false;
        }
        this.pinches.onTouchEvent(event);
        this.gestures.onTouchEvent(event);
        if (ending) {
            this.animation.release();
        }
        return true;
    }

    private void cancelGestures(MotionEvent event) {
        final MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        this.gestures.onTouchEvent(cancel);
        this.pinches.onTouchEvent(cancel);
        cancel.recycle();
    }

    @Override
    public boolean onDown(MotionEvent event) {
        this.animation.hold();
        return true;
    }

    @Override
    public boolean onSingleTapUp(MotionEvent event) {
        this.animation.tap(event.getX(), event.getY());
        return true;
    }

    @Override
    public boolean onScroll(MotionEvent start, MotionEvent event, float leftPx, float upPx) {
        this.animation.drag(-leftPx, -upPx);
        return true;
    }

    @Override
    public boolean onFling(MotionEvent start, MotionEvent event, float rightPxPerS, float downPxPerS) {
        this.animation.fling(rightPxPerS, downPxPerS);
        return true;
    }

    @Override
    public boolean onScaleBegin(ScaleGestureDetector detector) {
        return true;
    }

    @Override
    public boolean onScale(ScaleGestureDetector detector) {
        this.animation.pinch(detector.getScaleFactor());
        return true;
    }

    @Override
    public void onScaleEnd(ScaleGestureDetector detector) {
    }

}
