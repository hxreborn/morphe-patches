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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.MenuMotion;

final class PressFeedback implements View.OnTouchListener {

    private static final float PRESSED_SCALE = 0.96f;

    private static final float RESTING_SCALE = 1f;

    private static final PressFeedback LISTENER = new PressFeedback();

    private PressFeedback() {
    }

    @SuppressLint("ClickableViewAccessibility")
    static void scaleOnPress(View view) {
        view.setOnTouchListener(LISTENER);
    }

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                scaleTo(view, PRESSED_SCALE);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                scaleTo(view, RESTING_SCALE);
                break;
            default:
                break;
        }
        return false;
    }

    private static void scaleTo(View view, float scale) {
        view.animate()
            .scaleX(scale)
            .scaleY(scale)
            .setDuration(MenuMotion.FAST_SPATIAL_SPRING.durationMs())
            .setInterpolator(MenuMotion.FAST_SPATIAL_SPRING)
            .start();
    }

}
