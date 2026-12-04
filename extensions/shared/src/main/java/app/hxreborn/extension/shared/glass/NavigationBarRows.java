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
package app.hxreborn.extension.shared.glass;

import android.content.Context;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class NavigationBarRows extends SettingsRows {

    private static final String RESET_ICON_SUFFIX = "reset";

    private final SettingsStyle style;

    NavigationBarRows(Context context, SettingsStyle style) {
        super(context, style);
        this.style = style;
    }

    void switchRow(LinearLayout group, String iconName, String title, String description, boolean checked,
            SwitchChangeListener listener) {
        createSwitchRow(group, iconName, title, description, checked, listener);
    }

    void unsupportedSwitchRow(LinearLayout group, String iconName, String title, String description) {
        LinearLayout row = createSwitchRow(group, iconName, title, description, false, (enabled) -> {
        });
        showUnsupported(row, row.getChildAt(row.getChildCount() - 1));
    }

    @Override
    protected int resetIconResource() {
        return this.style.iconResource(FloatingBarSetting.iconPrefix() + RESET_ICON_SUFFIX);
    }

}
