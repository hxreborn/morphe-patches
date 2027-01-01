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
package app.hxreborn.extension.shared.glass;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.RowLabels;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class NavigationBarRows extends SettingsRows {

    private static final float AVAILABLE_ROW_ALPHA = 1f;

    private final SettingsRows hostRows;

    NavigationBarRows(Context context, SettingsStyle style, SettingsRows hostRows) {
        super(context, style);
        this.hostRows = hostRows;
    }

    LinearLayout switchRow(LinearLayout group, String key, String iconName, String title, String description,
            boolean checked, SwitchChangeListener listener) {
        return createSwitchRow(group, key, iconName, title, description, checked, listener);
    }

    void showAvailability(LinearLayout row, String title, String description, boolean available) {
        View control = row.getChildAt(row.getChildCount() - 1);
        RowLabels.of(row).describe(description, description);
        row.setContentDescription(title + ". " + description);
        if (!available) {
            showUnsupported(row, control);
            return;
        }
        control.setEnabled(true);
        row.setEnabled(true);
        row.setAlpha(AVAILABLE_ROW_ALPHA);
    }

    void unsupportedSwitchRow(LinearLayout group, String key, String iconName, String title, String description) {
        LinearLayout row = createSwitchRow(group, key, iconName, title, description, false, (enabled) -> {
        });
        showUnsupported(row, row.getChildAt(row.getChildCount() - 1));
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        this.hostRows.addSwitch(row, checked, accent, listener, params);
        row.getChildAt(row.getChildCount() - 1).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

}
