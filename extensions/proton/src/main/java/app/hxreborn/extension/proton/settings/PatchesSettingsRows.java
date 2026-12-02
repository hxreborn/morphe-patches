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
package app.hxreborn.extension.proton.settings;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.Switch;

import app.hxreborn.extension.proton.materialswitch.SwitchStyle;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

public final class PatchesSettingsRows extends SettingsRows {

    private final SettingsStyle style;

    public PatchesSettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.style = style;
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        final Switch toggle = new Switch(row.getContext());
        toggle.setChecked(checked);
        SwitchStyle.apply(toggle, accent);
        toggle.setOnCheckedChangeListener((button, isChecked) -> listener.onChanged(isChecked));
        toggle.setImportantForAccessibility(LinearLayout.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(toggle, params);
        row.setOnClickListener((view) -> toggle.performClick());
    }

    @Override
    protected LinearLayout createSwitchRow(LinearLayout card, int iconId, String title, String description,
            boolean checked, SwitchChangeListener listener) {
        final LinearLayout row = super.createSwitchRow(card, iconId, title, description, checked, listener);
        row.getChildAt(row.getChildCount() - 1).setContentDescription(row.getContentDescription());
        return row;
    }

    @Override
    protected int resetIconResource() {
        return this.style.iconResource(PatchesIcons.RESTART_ALT);
    }

}
