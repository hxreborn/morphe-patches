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
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Checkable;
import android.widget.Switch;

public final class SwitchRowAccessibility extends View.AccessibilityDelegate {

    @Override
    @SuppressWarnings("deprecation")
    public void onInitializeAccessibilityNodeInfo(View row, AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(row, info);
        Checkable toggle = toggleOf(row);
        if (toggle != null) {
            info.setClassName(Switch.class.getName());
            info.setCheckable(true);
            info.setChecked(toggle.isChecked());
        }
    }

    @Override
    public void onInitializeAccessibilityEvent(View row, AccessibilityEvent event) {
        super.onInitializeAccessibilityEvent(row, event);
        Checkable toggle = toggleOf(row);
        if (toggle != null) {
            event.setClassName(Switch.class.getName());
            event.setChecked(toggle.isChecked());
        }
    }

    static Boolean checkedIn(View view) {
        Checkable toggle = toggleOf(view);
        return (toggle != null) ? toggle.isChecked() : null;
    }

    static Checkable toggleOf(View view) {
        if (view instanceof Checkable toggle) {
            return toggle;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                Checkable toggle = toggleOf(group.getChildAt(index));
                if (toggle != null) {
                    return toggle;
                }
            }
        }
        return null;
    }

}
