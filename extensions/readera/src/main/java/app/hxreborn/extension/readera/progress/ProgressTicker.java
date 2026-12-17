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
package app.hxreborn.extension.readera.progress;

import android.widget.TextView;

final class ProgressTicker implements Runnable {

    private final TextView view;

    private final int choice;

    ProgressTicker(TextView view, int choice) {
        this.view = view;
        this.choice = choice;
    }

    @Override
    public void run() {
        if (!this.view.isAttachedToWindow() || this.view.getVisibility() != TextView.VISIBLE) {
            ProgressText.forget(this.view);
            return;
        }
        long now = System.currentTimeMillis();
        this.view.setText(ProgressText.text(this.view.getContext(), this.choice, now));
        this.view.postDelayed(this, ProgressText.delayToNextMinute(now));
    }

}
