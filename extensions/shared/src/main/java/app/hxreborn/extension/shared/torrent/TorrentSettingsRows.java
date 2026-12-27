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
package app.hxreborn.extension.shared.torrent;

import android.content.Context;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class TorrentSettingsRows extends SettingsRows {

    private static final int SWITCH_WIDTH_DP = 40;

    private static final int SWITCH_HEIGHT_DP = 21;

    private final Context context;

    private final SettingsStyle style;

    private final int switchTrackColor;

    TorrentSettingsRows(Context context, SettingsStyle style, int switchTrackColor) {
        super(context, style);
        this.context = context;
        this.style = style;
        this.switchTrackColor = switchTrackColor;
    }

    @Override
    protected LinearLayout.LayoutParams switchLayoutParams() {
        return new LinearLayout.LayoutParams(this.style.dp(SWITCH_WIDTH_DP), this.style.dp(SWITCH_HEIGHT_DP));
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        HostSwitch toggle = new HostSwitch(this.context, checked, this.switchTrackColor, listener);
        row.addView(toggle.view(), params);
        toggle.attach(row);
    }

}
