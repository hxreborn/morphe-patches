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
package app.hxreborn.extension.tradingview.navigation;

import android.view.View;

final class BottomSpace implements View.OnAttachStateChangeListener, View.OnLayoutChangeListener {

    private final View content;

    private final int basePadding;

    private View overlay;

    BottomSpace(View content) {
        this.content = content;
        this.basePadding = content.getPaddingBottom();
    }

    void start() {
        this.content.addOnAttachStateChangeListener(this);
        if (this.content.isAttachedToWindow()) {
            onViewAttachedToWindow(this.content);
        }
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        this.overlay = view.getRootView().findViewById(FloatingNavigationBar.overlayId());
        if (this.overlay != null) {
            this.overlay.addOnLayoutChangeListener(this);
            reserve(this.overlay.getHeight());
        }
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        if (this.overlay != null) {
            this.overlay.removeOnLayoutChangeListener(this);
            this.overlay = null;
        }
    }

    @Override
    public void onLayoutChange(View view, int left, int top, int right, int bottom, int oldLeft, int oldTop,
            int oldRight, int oldBottom) {
        reserve(bottom - top);
    }

    private void reserve(int overlayHeight) {
        int bottom = this.basePadding + overlayHeight;
        if (this.content.getPaddingBottom() != bottom) {
            this.content.setPadding(this.content.getPaddingLeft(), this.content.getPaddingTop(),
                    this.content.getPaddingRight(), bottom);
        }
    }

}
