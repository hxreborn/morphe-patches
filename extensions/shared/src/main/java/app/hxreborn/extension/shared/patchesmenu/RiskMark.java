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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

final class RiskMark {

    private static final String RISK_OF_FORMAT = "Risk of %1$s";

    private final Context context;

    private final SettingsStyle style;

    private final String risk;

    RiskMark(Context context, SettingsStyle style, String risk) {
        this.context = context;
        this.style = style;
        this.risk = risk;
    }

    void addTo(LinearLayout row) {
        ImageView icon = (ImageView) row.getChildAt(0);
        RiskIcon riskIcon = replaceIcon(row, icon);
        RowLabels labels = RowLabels.of(row);
        riskIcon.setContentDescription(description(labels.title()));
        riskIcon.setOnClickListener((view) -> showRisk(row, icon));
        View.OnLongClickListener hold = (view) -> {
            row.getParent().requestDisallowInterceptTouchEvent(true);
            showRisk(row, icon);
            return true;
        };
        riskIcon.setOnLongClickListener(hold);
        row.setOnLongClickListener(hold);
        row.setAccessibilityDelegate(new RiskRowAccessibility(accessibilityOf(row),
                MenuStrings.text(this.context, "hx_menu_show_risk", "Show risk")));
    }

    private RiskIcon replaceIcon(LinearLayout row, ImageView icon) {
        LinearLayout.LayoutParams iconParams = (LinearLayout.LayoutParams) icon.getLayoutParams();
        int iconStart = row.getPaddingStart();
        int width = Math.max(iconStart + iconParams.width + iconParams.getMarginEnd(),
                this.style.dp(RiskIcon.MIN_WIDTH_DP));
        row.removeView(icon);
        RiskIcon riskIcon = new RiskIcon(this.context, this.style, icon, iconStart);
        row.addView(riskIcon, 0, new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.MATCH_PARENT));
        RowLabels.of(row).setPadding(0, row.getPaddingTop(), 0, row.getPaddingBottom());
        row.setPaddingRelative(0, 0, row.getPaddingEnd(), 0);
        return riskIcon;
    }

    String description(CharSequence title) {
        return MenuStrings.text(this.context, "hx_menu_risk_of", RISK_OF_FORMAT, title);
    }

    void showRisk(View row, View icon) {
        new RiskBubble(this.context, this.style, this.risk).show(row, icon);
    }

    private static View.AccessibilityDelegate accessibilityOf(View row) {
        View.AccessibilityDelegate current = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                ? row.getAccessibilityDelegate() : null;
        return (current != null) ? current : new SwitchRowAccessibility();
    }

}
