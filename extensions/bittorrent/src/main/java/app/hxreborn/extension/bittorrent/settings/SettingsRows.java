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
package app.hxreborn.extension.bittorrent.settings;

import android.content.Context;
import android.widget.LinearLayout;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final int SWITCH_WIDTH_DP = 40;

    private static final int SWITCH_HEIGHT_DP = 21;

    private final Context context;

    private final SettingsStyle style;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.context = context;
        this.style = style;
    }

    @Override
    protected LinearLayout.LayoutParams switchLayoutParams() {
        return new LinearLayout.LayoutParams(this.style.dp(SWITCH_WIDTH_DP), this.style.dp(SWITCH_HEIGHT_DP));
    }

    @Override
    protected int resetIconResource() {
        return SettingsStyle.resetIconId();
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent,
            app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener listener, LinearLayout.LayoutParams params) {
        HostSwitch toggle = new HostSwitch(this.context, checked, accent, listener);
        row.addView(toggle.view(), params);
        toggle.attach(row);
    }

}
