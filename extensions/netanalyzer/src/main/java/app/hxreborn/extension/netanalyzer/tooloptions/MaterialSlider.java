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
package app.hxreborn.extension.netanalyzer.tooloptions;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.SeekBar;

import app.hxreborn.extension.netanalyzer.ui.HostPalette;
import app.hxreborn.extension.shared.dimensions.Dimensions;

@SuppressLint("ViewConstructor")
final class MaterialSlider extends View {

    private static final float TRACK_HEIGHT_DP = 16f;

    private static final float THUMB_WIDTH_DP = 4f;

    private static final float THUMB_HEIGHT_DP = 44f;

    private static final float THUMB_GAP_DP = 6f;

    private static final float STOP_DP = 4f;

    private static final float MIN_WIDTH_DP = 48f;

    private final Paint active = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint inactive = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF rect = new RectF();

    private final int steps;

    private final int touchSlop;

    private int position;

    private SliderPositionListener listener;

    private float downX;

    private float downY;

    private boolean dragging;

    MaterialSlider(Context context, HostPalette palette, int steps) {
        super(context);
        this.steps = steps;
        this.active.setColor(palette.accent);
        this.inactive.setColor(palette.inactiveTrack);
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setFocusable(true);
    }

    void setPosition(int position) {
        this.position = Math.max(0, Math.min(this.steps, position));
        invalidate();
    }

    void setListener(SliderPositionListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(resolveSize(Math.round(dp(MIN_WIDTH_DP)), widthMeasureSpec),
                Math.round(dp(THUMB_HEIGHT_DP)));
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        final float movedX = Math.abs(event.getX() - this.downX);
        final float movedY = Math.abs(event.getY() - this.downY);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                this.downX = event.getX();
                this.downY = event.getY();
                this.dragging = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!this.dragging && movedX > this.touchSlop && movedX > movedY) {
                    this.dragging = true;
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (this.dragging) {
                    moveToTouch(event.getX());
                }
                break;
            case MotionEvent.ACTION_UP:
                if (this.dragging || (movedX <= this.touchSlop && movedY <= this.touchSlop)) {
                    moveToTouch(event.getX());
                }
                break;
            default:
                break;
        }
        return true;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            moveTo(this.position - 1);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
            moveTo(this.position + 1);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(SeekBar.class.getName());
        info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, 0,
                this.steps, this.position));
        if (this.position < this.steps) {
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        }
        if (this.position > 0) {
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
        }
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) {
            return moveTo(this.position + 1);
        }
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
            return moveTo(this.position - 1);
        }
        return super.performAccessibilityAction(action, arguments);
    }

    private void moveToTouch(float x) {
        final float usable = getWidth() - dp(THUMB_WIDTH_DP);
        moveTo(Math.round((x - dp(THUMB_WIDTH_DP) / 2) / usable * this.steps));
    }

    private boolean moveTo(int target) {
        final int previous = this.position;
        setPosition(target);
        if (this.position == previous) {
            return false;
        }
        if (this.listener != null) {
            this.listener.onPosition(this.position);
        }
        return true;
    }

    @Override
    @SuppressWarnings("NullableProblems")
    protected void onDraw(Canvas canvas) {
        final float thumbWidth = dp(THUMB_WIDTH_DP);
        final float gap = dp(THUMB_GAP_DP);
        final float trackRadius = dp(TRACK_HEIGHT_DP) / 2;
        final float centerY = getHeight() / 2f;
        final float top = centerY - trackRadius;
        final float bottom = centerY + trackRadius;
        final float thumbStart = (getWidth() - thumbWidth) * this.position / this.steps;
        if (thumbStart - gap > 0) {
            this.rect.set(0, top, thumbStart - gap, bottom);
            canvas.drawRoundRect(this.rect, trackRadius, trackRadius, this.active);
        }
        final float inactiveStart = thumbStart + thumbWidth + gap;
        if (inactiveStart < getWidth()) {
            this.rect.set(inactiveStart, top, getWidth(), bottom);
            canvas.drawRoundRect(this.rect, trackRadius, trackRadius, this.inactive);
            canvas.drawCircle(getWidth() - trackRadius, centerY, dp(STOP_DP) / 2, this.active);
        }
        this.rect.set(thumbStart, 0, thumbStart + thumbWidth, getHeight());
        canvas.drawRoundRect(this.rect, thumbWidth / 2, thumbWidth / 2, this.active);
    }

    private float dp(float value) {
        return Dimensions.dpExact(getContext(), value);
    }

}
