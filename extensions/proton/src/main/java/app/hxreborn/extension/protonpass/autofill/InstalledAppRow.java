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
package app.hxreborn.extension.protonpass.autofill;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.proton.settings.PatchesDialog;
import app.hxreborn.extension.proton.theme.PatchesTheme;

@SuppressLint("ViewConstructor")
final class InstalledAppRow extends LinearLayout {

    private static final int ICON_SIZE_DP = 40;

    private static final int ICON_GAP_DP = 16;

    private static final int ROW_PADDING_DP = 8;

    private static final int NAME_TEXT_SP = 16;

    private final ImageView icon;

    private final TextView name;

    private final CheckBox checkBox;

    InstalledAppRow(Activity activity, int accentColor) {
        super(activity);
        setGravity(Gravity.CENTER_VERTICAL);
        final int padding = PatchesTheme.dpToPx(activity, ROW_PADDING_DP);
        setPadding(0, padding, 0, padding);

        final int iconSize = PatchesTheme.dpToPx(activity, ICON_SIZE_DP);
        this.icon = new ImageView(activity);
        addView(this.icon, new LayoutParams(iconSize, iconSize));

        this.name = PatchesDialog.createTextView(activity, "", NAME_TEXT_SP, PatchesTheme.textNorm(activity));
        this.name.setSingleLine(true);
        this.name.setEllipsize(TextUtils.TruncateAt.END);
        final LayoutParams nameParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        nameParams.setMarginStart(PatchesTheme.dpToPx(activity, ICON_GAP_DP));
        addView(this.name, nameParams);

        this.checkBox = new CheckBox(activity);
        this.checkBox.setButtonTintList(new ColorStateList(new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { accentColor, PatchesTheme.textWeak(activity) }));
        this.checkBox.setClickable(false);
        this.checkBox.setFocusable(false);
        this.checkBox.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(this.checkBox, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
    }

    void bind(InstalledApp app, boolean chosen) {
        this.icon.setImageDrawable(app.icon);
        this.name.setText(app.label);
        this.checkBox.setChecked(chosen);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName(CheckBox.class.getName());
        info.setCheckable(true);
        info.setChecked(this.checkBox.isChecked());
    }

}
