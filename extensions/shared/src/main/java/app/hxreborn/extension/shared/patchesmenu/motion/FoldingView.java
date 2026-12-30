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
package app.hxreborn.extension.shared.patchesmenu.motion;

import android.annotation.SuppressLint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.hxreborn.extension.shared.patchesmenu.MenuMotion;

@SuppressLint("ViewConstructor")
public final class FoldingView extends FrameLayout implements FoldListener {

    private final View content;

    private final FoldListener listener;

    private final FoldSpring spring = new FoldSpring(this);

    private boolean unfolded;

    private float size;

    public FoldingView(View content, FoldListener listener) {
        super(content.getContext());
        this.content = content;
        this.listener = listener;
        content.setVisibility(View.GONE);
        addView(content, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    public boolean isUnfolded() {
        return this.unfolded;
    }

    public void jumpTo(boolean unfolded) {
        this.unfolded = unfolded;
        this.spring.jumpTo(unfolded);
    }

    public void springTo(boolean unfolded, long delayMs) {
        if (!isLaidOut() || !MenuMotion.isEnabled(getContext())) {
            jumpTo(unfolded);
            return;
        }
        this.unfolded = unfolded;
        this.spring.springTo(unfolded, delayMs);
    }

    @Override
    public void onFold(float size, float opacity) {
        this.size = Math.max(0f, size);
        this.content.setAlpha(opacity);
        this.content.setVisibility((this.unfolded || this.size > 0f) ? View.VISIBLE : View.GONE);
        requestLayout();
        this.listener.onFold(this.size, opacity);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        setMeasuredDimension(getMeasuredWidth(), Math.round(getMeasuredHeight() * this.size));
    }

}
