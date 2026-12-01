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
package app.hxreborn.extension.outlook.settings;

import android.content.Context;
import android.widget.LinearLayout;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final float DISABLED_ROW_ALPHA = 0.38f;

    private final SettingsStyle style;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.style = style;
    }

    @Override
    protected int resetIconResource() {
        return this.style.iconResource(PatchIcons.RESET);
    }

    void setRowEnabled(LinearLayout row, boolean enabled) {
        row.setEnabled(enabled);
        row.setAlpha(enabled ? 1f : DISABLED_ROW_ALPHA);
        for (int index = 0; index < row.getChildCount(); index++) {
            row.getChildAt(index).setEnabled(enabled);
        }
    }

}
