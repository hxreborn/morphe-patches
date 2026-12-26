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
package app.hxreborn.extension.protonvpn.splittunneling;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.UiThread;

import app.hxreborn.extension.proton.theme.PatchesTheme;

final class SplitTunnelingAppRow extends LinearLayout {

    private static final int ICON_SIZE_DP = 40;

    private static final int ICON_GAP_DP = 16;

    private static final int ROW_PADDING_DP = 8;

    private static final int NAME_TEXT_SP = 16;

    private final ImageView icon;

    private final TextView name;

    SplitTunnelingAppRow(Activity activity) {
        super(activity);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        final int padding = PatchesTheme.dpToPx(activity, ROW_PADDING_DP);
        setPadding(0, padding, 0, padding);

        final int iconSize = PatchesTheme.dpToPx(activity, ICON_SIZE_DP);
        this.icon = new ImageView(activity);
        addView(this.icon, new LayoutParams(iconSize, iconSize));

        this.name = new TextView(activity);
        this.name.setTextSize(TypedValue.COMPLEX_UNIT_SP, NAME_TEXT_SP);
        this.name.setTextColor(PatchesTheme.textNorm(activity));
        final LayoutParams nameParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        nameParams.setMarginStart(PatchesTheme.dpToPx(activity, ICON_GAP_DP));
        addView(this.name, nameParams);
    }

    @UiThread
    void bind(SplitTunnelingApp app) {
        this.name.setText(app.label);
        this.icon.setTag(app.packageName);
        final Drawable cached = SplitTunnelingIconCache.cachedIcon(app.packageName);
        this.icon.setImageDrawable(cached);
        if (cached == null) {
            SplitTunnelingIconCache.loadIconAsync(getContext(), app.packageName, this.icon);
        }
    }

}
