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
package app.hxreborn.extension.shared.patchesmenu;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Checkable;
import android.widget.Switch;

@SuppressLint("ViewConstructor")
public final class MaterialSwitch extends View implements Checkable {

    private static final float TRACK_WIDTH_DP = 52f;

    private static final float TRACK_HEIGHT_DP = 32f;

    private static final float BORDER_DP = 2f;

    private static final float CHECKED_THUMB_DP = 24f;

    private static final float UNCHECKED_THUMB_DP = 16f;

    private static final long TOGGLE_DURATION_MS = 150L;

    private final ArgbEvaluator colors = new ArgbEvaluator();

    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint thumb = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF bounds = new RectF();

    private final int checkedColor;

    private final int checkedThumbColor;

    private final int uncheckedTrackColor;

    private final int outlineColor;

    private SwitchChangeListener listener;

    private ValueAnimator animator;

    private boolean checked;

    private float progress;

    public MaterialSwitch(Context context, SettingsStyle style) {
        super(context);
        this.checkedColor = style.accent;
        this.checkedThumbColor = style.cardSurface;
        this.uncheckedTrackColor = style.screenBackground;
        this.outlineColor = style.secondaryText;
        this.border.setStyle(Paint.Style.STROKE);
        this.border.setStrokeWidth(dp(BORDER_DP));
        setFocusable(true);
        setOnClickListener((view) -> toggle());
    }

    public void setListener(SwitchChangeListener listener) {
        this.listener = listener;
    }

    @Override
    public void setChecked(boolean checked) {
        if (this.checked == checked) {
            return;
        }
        this.checked = checked;
        animateThumb(checked ? 1f : 0f);
        sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
        if (this.listener != null) {
            this.listener.onChanged(checked);
        }
    }

    @Override
    public boolean isChecked() {
        return this.checked;
    }

    @Override
    public void toggle() {
        setChecked(!this.checked);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(Switch.class.getName());
        info.setCheckable(true);
        info.setChecked(this.checked);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(Math.round(dp(TRACK_WIDTH_DP)), Math.round(dp(TRACK_HEIGHT_DP)));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final float radius = getHeight() / 2f;
        this.bounds.set(0, 0, getWidth(), getHeight());
        this.track.setColor(blend(this.uncheckedTrackColor, this.checkedColor));
        canvas.drawRoundRect(this.bounds, radius, radius, this.track);
        final float inset = this.border.getStrokeWidth() / 2;
        this.bounds.inset(inset, inset);
        this.border.setColor(blend(this.outlineColor, this.checkedColor));
        canvas.drawRoundRect(this.bounds, radius - inset, radius - inset, this.border);
        this.thumb.setColor(blend(this.outlineColor, this.checkedThumbColor));
        final float thumbRadius = dp(UNCHECKED_THUMB_DP + (CHECKED_THUMB_DP - UNCHECKED_THUMB_DP) * this.progress) / 2;
        final float travel = (getWidth() - 2 * radius) * this.progress;
        final boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        final float centerX = rtl ? getWidth() - radius - travel : radius + travel;
        canvas.drawCircle(centerX, radius, thumbRadius, this.thumb);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (this.animator != null) {
            this.animator.end();
        }
        super.onDetachedFromWindow();
    }

    private void animateThumb(float target) {
        if (this.animator != null) {
            this.animator.cancel();
        }
        if (!isLaidOut()) {
            this.progress = target;
            invalidate();
            return;
        }
        this.animator = ValueAnimator.ofFloat(this.progress, target);
        this.animator.setDuration(TOGGLE_DURATION_MS);
        this.animator.addUpdateListener((animation) -> {
            this.progress = (float) animation.getAnimatedValue();
            invalidate();
        });
        this.animator.start();
    }

    private int blend(int unchecked, int checked) {
        return (int) this.colors.evaluate(this.progress, unchecked, checked);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

}
