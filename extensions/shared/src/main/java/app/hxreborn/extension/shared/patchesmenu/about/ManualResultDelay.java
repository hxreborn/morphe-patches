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

package app.hxreborn.extension.shared.patchesmenu.about;

import android.os.SystemClock;
import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.update.CheckListener;

final class ManualResultDelay<T> {

    static final long MIN_INDICATOR_MS = 600L;

    private static final long NOT_STARTED_MS = -1L;

    private final View view;

    private final CheckListener<T> display;

    private final Runnable showHeldResult = this::showHeldResult;

    private long startMs = NOT_STARTED_MS;

    private T heldResult;

    ManualResultDelay(View view, CheckListener<T> display) {
        this.view = view;
        this.display = display;
    }

    void start() {
        cancel();
        this.startMs = SystemClock.uptimeMillis();
    }

    boolean isWaiting() {
        return this.startMs != NOT_STARTED_MS;
    }

    void hold(T result) {
        this.heldResult = result;
        this.view.removeCallbacks(this.showHeldResult);
        long waitMs = this.startMs + MIN_INDICATOR_MS - SystemClock.uptimeMillis();
        this.view.postDelayed(this.showHeldResult, Math.max(0, waitMs));
    }

    void cancel() {
        this.view.removeCallbacks(this.showHeldResult);
        this.startMs = NOT_STARTED_MS;
        this.heldResult = null;
    }

    private void showHeldResult() {
        T result = this.heldResult;
        this.heldResult = null;
        this.startMs = NOT_STARTED_MS;
        if (result != null) {
            this.display.onCheckResult(result);
        }
    }

}
