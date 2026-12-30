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
package app.hxreborn.extension.shared.patchesmenu.motion;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class OpenRowShapes {

    private static final int OPEN_GAP_DP = 8;

    private final SettingsStyle style;

    private final LinearLayout group;

    private final float[] openness;

    public OpenRowShapes(SettingsStyle style, LinearLayout group) {
        this.style = style;
        this.group = group;
        this.openness = new float[group.getChildCount()];
    }

    public void setOpenness(int index, float openness) {
        this.openness[index] = openness;
        float top = cornerRadius(index == 0, openness);
        float bottom = cornerRadius(index == this.openness.length - 1, openness);
        SettingsRows.roundCorners(SettingsRows.surface(this.group.getChildAt(index)), top, bottom);
        separate(index);
        separate(index + 1);
    }

    private float cornerRadius(boolean groupEnd, float openness) {
        float closed = this.style.groupRadius(groupEnd);
        return closed + (this.style.groupRadius(true) - closed) * openness;
    }

    private void separate(int index) {
        if (index == 0 || index >= this.openness.length) {
            return;
        }
        float openness = Math.max(this.openness[index - 1], this.openness[index]);
        int closed = this.style.dp(SettingsStyle.ROW_GAP_DP);
        int gap = closed + Math.round((this.style.dp(OPEN_GAP_DP) - closed) * openness);
        View row = this.group.getChildAt(index);
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) row.getLayoutParams();
        if (params.topMargin != gap) {
            params.topMargin = gap;
            row.setLayoutParams(params);
        }
    }

}
