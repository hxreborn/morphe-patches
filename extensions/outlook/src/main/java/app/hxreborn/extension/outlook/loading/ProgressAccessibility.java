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
package app.hxreborn.extension.outlook.loading;

import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ProgressBar;

final class ProgressAccessibility extends View.AccessibilityDelegate {

    private static final String PROGRESS_BAR_CLASS = ProgressBar.class.getName();

    private static final float MIN_PROGRESS = 0f;

    private static final float MAX_PROGRESS = 1f;

    private static final ProgressAccessibility INDETERMINATE = new ProgressAccessibility(true, MIN_PROGRESS);

    private final boolean indeterminate;

    private final float progress;

    private ProgressAccessibility(boolean indeterminate, float progress) {
        this.indeterminate = indeterminate;
        this.progress = progress;
    }

    static ProgressAccessibility of(boolean indeterminate, float progress) {
        if (indeterminate) {
            return INDETERMINATE;
        }
        return new ProgressAccessibility(false, Math.max(MIN_PROGRESS, Math.min(MAX_PROGRESS, progress)));
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(host, info);
        info.setClassName(PROGRESS_BAR_CLASS);
        if (!this.indeterminate) {
            info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_FLOAT,
                    MIN_PROGRESS, MAX_PROGRESS, this.progress));
        }
    }

    @Override
    public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
        super.onInitializeAccessibilityEvent(host, event);
        event.setClassName(PROGRESS_BAR_CLASS);
    }

}
