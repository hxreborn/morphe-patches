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
package app.hxreborn.extension.proton.settings;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.Switch;

import app.hxreborn.extension.proton.materialswitch.SwitchStyle;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

public final class PatchesSettingsRows extends SettingsRows {

    public PatchesSettingsRows(Context context, SettingsStyle style) {
        super(context, style);
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        final Switch toggle = new Switch(row.getContext());
        SwitchStyle.apply(toggle, accent);
        attachHostSwitch(row, toggle, checked, listener, params);
    }

    @Override
    protected LinearLayout createSwitchRow(LinearLayout card, String key, int iconId, String title, String description,
            boolean checked, SwitchChangeListener listener) {
        final LinearLayout row = super.createSwitchRow(card, key, iconId, title, description, checked, listener);
        row.getChildAt(row.getChildCount() - 1).setContentDescription(row.getContentDescription());
        return row;
    }

}
