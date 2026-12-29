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
package app.hxreborn.extension.shared.patchesmenu;

import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

final class RiskRowAccessibility extends View.AccessibilityDelegate {

    private final View.AccessibilityDelegate row;

    private final String longPressLabel;

    RiskRowAccessibility(View.AccessibilityDelegate row, String longPressLabel) {
        this.row = row;
        this.longPressLabel = longPressLabel;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo info) {
        this.row.onInitializeAccessibilityNodeInfo(view, info);
        info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_LONG_CLICK,
                this.longPressLabel));
    }

    @Override
    public void onInitializeAccessibilityEvent(View view, AccessibilityEvent event) {
        this.row.onInitializeAccessibilityEvent(view, event);
    }

}
